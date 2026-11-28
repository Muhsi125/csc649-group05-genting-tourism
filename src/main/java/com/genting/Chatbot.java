package com.genting;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class Chatbot {

    public static final double THRESHOLD = 0.4;
    private static final int MAX_TURNS = 6;
    private static final int MAX_INPUT_LENGTH = 500;

    
    public static class Source {
        public final String question;
        public final double score;

        public Source(String question, double score) {
            this.question = question;
            this.score = score;
        }
    }

    public static class Reply {
        public final String answer;
        public final String type;
        public final List<Source> sources;

        public Reply(String answer, String type, List<Source> sources) {
            this.answer = answer;
            this.type = type;
            this.sources = sources == null ? Collections.<Source>emptyList() : sources;
        }
    }

    private static class Pair {
        final String question;
        final String answer;

        Pair(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }
    }

    private static final Pattern PHONE_PATTERN = Pattern.compile("\\+?\\d[\\d\\s-]{8,}\\d");
    private static final Pattern IC_PATTERN = Pattern.compile("\\b\\d{6}-?\\d{2}-?\\d{4}\\b");

    private final List<Pair> pairs;
    private final String apiKey;
    private final String model;

    public Chatbot(File csvFile, String apiKey, String model) throws IOException {
        this.apiKey = (apiKey != null && !apiKey.trim().isEmpty()) ? apiKey.trim() : null;
        this.model = (model != null && !model.trim().isEmpty()) ? model.trim() : "gemini-3.1-flash-lite";
        this.pairs = loadAndCleanCsv(csvFile);
        if (this.pairs.size() < 30) {
            System.err.println("WARNING: Expected at least 30 Q&A pairs, loaded " + this.pairs.size());
        }
    }

    public int getPairCount() {
        return pairs.size();
    }

    public boolean isLlmEnabled() {
        return apiKey != null;
    }

    public List<String> getSuggestions() {
        int[] indices = new int[]{0, 2, 6, 11, 14, 19};
        List<String> list = new ArrayList<String>();
        for (int idx : indices) {
            if (idx >= 0 && idx < pairs.size()) {
