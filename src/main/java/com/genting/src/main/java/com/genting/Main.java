package com.genting;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {
        Map<String, String> env = loadEnv(new File(".env"));

        String dataPath = getConfig("DATA_PATH", env, "data/genting-highlands-dataset.csv");
        String apiKey = getConfig("GEMINI_API_KEY", env, "");
        String model = getConfig("GEMINI_MODEL", env, "gemini-3.1-flash-lite");
        String portStr = getConfig("PORT", env, "8080");

        int port = 8080;
        try {
            port = Integer.parseInt(portStr.trim());
        } catch (NumberFormatException ex) {
            port = 8080;
        }

        File datasetFile = new File(dataPath);
        if (!datasetFile.exists() || !datasetFile.isFile()) {
            System.err.println("ERROR: Dataset file not found at: " + datasetFile.getAbsolutePath());
            System.err.println("Please ensure data/genting-highlands-dataset.csv exists before starting the server.");
            System.exit(1);
            return;
        }

        final Chatbot chatbot;
        try {
            chatbot = new Chatbot(datasetFile, apiKey, model);
        } catch (Exception ex) {
            System.err.println("ERROR: Failed to initialize Genting Tourism chatbot: " + ex.getMessage());
            System.exit(1);
            return;
        }

        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.setExecutor(Executors.newFixedThreadPool(8));

            server.createContext("/api/chat", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                        sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                        return;
                    }
                    String body = readBody(exchange.getRequestBody());
                    Map<String, String> params = parseFormBody(body);
                    String message = params.get("message");
                    String sessionId = params.get("session_id");
                    Chatbot.Reply reply = chatbot.chat(message, sessionId);
                    sendJson(exchange, 200, Json.formatReply(reply));
                }
            });

            server.createContext("/api/suggestions", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                        sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                        return;
                    }
                    sendJson(exchange, 200, Json.stringArray(chatbot.getSuggestions()));
                }
            });

            server.createContext("/api/health", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                        sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                        return;
                    }
                    sendJson(exchange, 200, Json.formatHealth(chatbot.getPairCount(), chatbot.isLlmEnabled()));
                }
            });

            server.createContext("/", new StaticFileHandler());

            server.start();
            String url = "http://localhost:" + port;
            System.out.println("Genting Tourism running at " + url);
            openBrowserIfPossible(url);
        } catch (IOException ex) {
            System.err.println("ERROR: Could not bind server on port " + port + ": " + ex.getMessage());
            System.exit(1);
        }
    }

    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if (!"GET".equalsIgnoreCase(method) && !"HEAD".equalsIgnoreCase(method)) {
                sendText(exchange, 405, "Method Not Allowed");
                return;
            }

            String rawPath = exchange.getRequestURI().getPath();
            if (rawPath == null || rawPath.isEmpty() || "/".equals(rawPath)) {
                rawPath = "/index.html";
            }

            if (rawPath.contains("..")) {
                sendText(exchange, 403, "Forbidden");
                return;
            }

            String resourcePath = "/static" + (rawPath.startsWith("/") ? rawPath : "/" + rawPath);
            InputStream is = Main.class.getResourceAsStream(resourcePath);
            if (is == null) {
                sendText(exchange, 404, "Not Found");
                return;
            }

            byte[] data = readAllBytes(is);
            String contentType = getContentType(rawPath);

            Headers headers = exchange.getResponseHeaders();
            headers.set("Content-Type", contentType);
            if (isImagePath(rawPath)) {
                headers.set("Cache-Control", "public, max-age=86400");
            } else {
                headers.set("Cache-Control", "no-cache");
            }

            if ("HEAD".equalsIgnoreCase(method)) {
                exchange.sendResponseHeaders(200, -1);
                exchange.close();
                return;
            }

            exchange.sendResponseHeaders(200, data.length);
            OutputStream os = exchange.getResponseBody();
            try {
                os.write(data);
            } finally {
                os.close();
            }
        }
    }

    private static Map<String, String> loadEnv(File envFile) {
        Map<String, String> map = new HashMap<String, String>();
        if (envFile == null || !envFile.exists() || !envFile.isFile()) {
            return map;
        }
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(envFile), StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eq = trimmed.indexOf('=');
                if (eq > 0) {
                    String key = trimmed.substring(0, eq).trim();
                    String val = trimmed.substring(eq + 1).trim();
                    if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                        if (val.length() >= 2) {
                            val = val.substring(1, val.length() - 1);
                        }
                    }
                    map.put(key, val);
                }
            }
        } catch (IOException ignored) {
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (IOException ignored) {
                }
            }
        }
        return map;
    }

    private static String getConfig(String key, Map<String, String> envFileMap, String defaultValue) {
        String sysEnv = System.getenv(key);
        if (sysEnv != null && !sysEnv.trim().isEmpty()) {
            return sysEnv.trim();
        }
        String fileVal = envFileMap.get(key);
        if (fileVal != null && !fileVal.trim().isEmpty()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    private static Map<String, String> parseFormBody(String body) {
        Map<String, String> params = new HashMap<String, String>();
        if (body == null || body.isEmpty()) {
            return params;
        }
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            try {
                if (idx >= 0) {
                    String key = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                    String value = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                    params.put(key, value);
                } else {
                    params.put(URLDecoder.decode(pair, "UTF-8"), "");
                }
            } catch (Exception ignored) {
            }
        }
        return params;
    }

    private static String readBody(InputStream is) throws IOException {
        byte[] bytes = readAllBytes(is);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        try {
            while ((n = is.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
        } finally {
            try {
                is.close();
            } catch (IOException ignored) {
            }
        }
        return baos.toByteArray();
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        try {
            os.write(bytes);
        } finally {
            os.close();
        }
    }

    private static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        try {
            os.write(bytes);
        } finally {
            os.close();
        }
    }

    private static String getContentType(String path) {
        String lower = path.toLowerCase(java.util.Locale.ENGLISH);
        if (lower.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }
        if (lower.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        if (lower.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }
        if (lower.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".ico")) {
            return "image/x-icon";
        }
        if (lower.endsWith(".woff2")) {
            return "font/woff2";
        }
        return "application/octet-stream";
    }

    private static boolean isImagePath(String path) {
        String lower = path.toLowerCase(java.util.Locale.ENGLISH);
        return lower.endsWith(".jpg")
                || lower.endsWith(".jpeg")
                || lower.endsWith(".png")
                || lower.endsWith(".webp")
                || lower.endsWith(".svg")
                || lower.endsWith(".ico");
    }

    private static void openBrowserIfPossible(String url) {
        try {
            if (!GraphicsEnvironment.isHeadless() && Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(new URI(url));
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
