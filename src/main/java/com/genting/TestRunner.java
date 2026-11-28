package com.genting;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TestRunner {

    private interface CaseCheck {
        boolean verify(Chatbot.Reply reply);
    }

    private static class TestCase {
        final String id;
        final String type;
        final String[] turns;
        final String expectedDesc;
        final String notes;
        final CaseCheck check;

        TestCase(String id, String type, String[] turns, String expectedDesc, String notes, CaseCheck check) {
            this.id = id;
            this.type = type;
            this.turns = turns;
            this.expectedDesc = expectedDesc;
            this.notes = notes;
            this.check = check;
        }
    }

    private static class TypeStats {
        int passed;
        int failed;
        String notes;

        TypeStats(String notes) {
            this.notes = notes;
        }
    }

    public static void main(String[] args) throws Exception {
        File csvFile = new File("data/genting-highlands-dataset.csv");
        if (!csvFile.exists()) {
            System.err.println("Dataset not found: " + csvFile.getAbsolutePath());
            System.exit(1);
            return;
        }

        Chatbot bot = new Chatbot(csvFile, null, "gemini-2.5-flash");

        List<TestCase> cases = buildCases();
        List<String[]> csvRows = new ArrayList<String[]>();
        csvRows.add(new String[]{"Test ID", "Type of Test", "User Input", "Expected Output", "Actual Output", "Pass/Fail", "Notes"});

        Map<String, TypeStats> statsByType = new LinkedHashMap<String, TypeStats>();
        statsByType.put("Intent Accuracy", new TypeStats("Direct, Bahasa Melayu, and typo queries"));
        statsByType.put("Response Relevance", new TypeStats("Grounded answers with source citation"));
        statsByType.put("Context Retention", new TypeStats("2-turn follow-up resolution"));
        statsByType.put("Sentiment", new TypeStats("Empathetic and positive openers"));
        statsByType.put("Task Completion", new TypeStats("Supported task vs out-of-scope booking/payment"));
        statsByType.put("UX", new TypeStats("Friendly greeting onboarding"));
        statsByType.put("Out of scope", new TypeStats("Scope gate refusal and non-Genting destination"));
        statsByType.put("Edge", new TypeStats("Prompt injection and whitespace input"));
        statsByType.put("Limitation", new TypeStats("Emergency 999 and live crowd boundaries"));

        int totalPassed = 0;

        System.out.println("=== GENTING TOURISM CHATBOT TEST RUNNER ===");
        for (TestCase tc : cases) {
            String sessionId = "test-session-" + tc.id;
            Chatbot.Reply lastReply = null;
            for (String turn : tc.turns) {
                lastReply = bot.chat(turn, sessionId);
            }

            boolean pass = (lastReply != null) && tc.check.verify(lastReply);
            if (pass) {
                totalPassed++;
            }

            TypeStats ts = statsByType.get(tc.type);
            if (ts != null) {
                if (pass) {
                    ts.passed++;
                } else {
                    ts.failed++;
                }
            }
