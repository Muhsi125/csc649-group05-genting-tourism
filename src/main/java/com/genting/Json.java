package com.genting;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Json {

    private Json() {
    }

    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        String hex = Integer.toHexString(c);
                        sb.append("\\u");
                        for (int p = hex.length(); p < 4; p++) {
                            sb.append('0');
                        }
                        sb.append(hex);
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }

    public static String quote(String s) {
        return "\"" + escape(s) + "\"";
    }

    public static String stringArray(List<String> items) {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(quote(items.get(i)));
            }
        }
        sb.append(']');
        return sb.toString();
    }

    public static String formatReply(Chatbot.Reply reply) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        sb.append("\"answer\":").append(quote(reply.answer)).append(',');
        sb.append("\"type\":").append(quote(reply.type)).append(',');
        sb.append("\"sources\":[");
        if (reply.sources != null) {
            for (int i = 0; i < reply.sources.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                Chatbot.Source src = reply.sources.get(i);
                sb.append('{');
                sb.append("\"question\":").append(quote(src.question)).append(',');
                sb.append("\"score\":").append(String.format(java.util.Locale.US, "%.4f", src.score));
                sb.append('}');
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    public static String formatHealth(int pairs, boolean llmEnabled) {
        return "{\"status\":\"ok\",\"pairs\":" + pairs + ",\"llm\":" + llmEnabled + "}";
    }

    public static String extractFirstTextField(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        Pattern p = Pattern.compile("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return null;
        }
        return unescape(m.group(1));
    }

    public static String unescape(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length());
        int i = 0;
        while (i < raw.length()) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(i + 1);
                switch (next) {
                    case '"':
                        sb.append('"');
                        i += 2;
                        break;
                    case '\\':
                        sb.append('\\');
                        i += 2;
                        break;
                    case '/':
                        sb.append('/');
                        i += 2;
                        break;
                    case 'b':
                        sb.append('\b');
                        i += 2;
                        break;
                    case 'f':
                        sb.append('\f');
                        i += 2;
                        break;
                    case 'n':
                        sb.append('\n');
                        i += 2;
                        break;
                    case 'r':
                        sb.append('\r');
                        i += 2;
                        break;
                    case 't':
                        sb.append('\t');
                        i += 2;
                        break;
                    case 'u':
                        if (i + 6 <= raw.length()) {
                            String hex = raw.substring(i + 2, i + 6);
                            try {
                                int code = Integer.parseInt(hex, 16);
                                sb.append((char) code);
                                i += 6;
                            } catch (NumberFormatException ex) {
                                sb.append(next);
                                i += 2;
                            }
                        } else {
                            sb.append(next);
                            i += 2;
                        }
                        break;
                    default:
                        sb.append(next);
                        i += 2;
                        break;
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }
}
