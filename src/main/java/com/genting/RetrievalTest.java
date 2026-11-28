package com.genting;

import java.io.File;
import java.util.List;
import java.util.Locale;

/** Standalone regression checks for dataset retrieval; no API key required. */
public class RetrievalTest {
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) throws Exception {
        String path = args.length == 0 ? "data/genting-highlands-dataset.csv" : args[0];
        Chatbot bot = new Chatbot(new File(path), "", "");
        check(bot.getPairCount() >= 30, "Minimum dataset size");
        List<Chatbot.Hit> hits = bot.search("Where is Genting Highlands located?", 3);
        check(!hits.isEmpty() && hits.get(0).answer.contains("Pahang"), "English location retrieval");
        check(hits.get(0).score >= Chatbot.THRESHOLD, "Relevant match meets threshold");
        check(hits.size() <= 3, "Top-K limit");
        for (int i = 1; i < hits.size(); i++) {
            check(hits.get(i-1).score >= hits.get(i).score, "Descending relevance order " + i);
        }
        List<Chatbot.Hit> malay = bot.search("cuaca", 3);
        check(!malay.isEmpty() && malay.get(0).question.toLowerCase(Locale.ROOT).contains("weather"), "Malay weather keyword retrieval");
        check(bot.search("   ", 3).isEmpty(), "Blank query returns no hits");
        System.out.println("All retrieval checks passed.");
    }
}
