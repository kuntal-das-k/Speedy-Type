package com.speedytype.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ParagraphService {

    private static final List<String> COMMON_WORDS = Arrays.asList(
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "I", "it", "for", "not", "on", "with",
            "he", "as", "you", "do", "at", "this", "but", "his", "by", "from", "they", "we", "say", "her",
            "she", "or", "an", "will", "my", "one", "all", "would", "there", "their", "what", "so", "up",
            "out", "if", "about", "who", "get", "which", "go", "me", "when", "make", "can", "like", "time",
            "no", "just", "him", "know", "take", "people", "into", "year", "your", "good", "some", "could",
            "them", "see", "other", "than", "then", "now", "look", "only", "come", "its", "over", "think",
            "also", "back", "after", "use", "two", "how", "our", "work", "first", "well", "way", "even",
            "new", "want", "because", "any", "these", "give", "day", "most", "us", "speed", "accuracy",
            "keyboard", "type", "fast", "finger", "practice", "master", "code", "java", "developer", "focus"
    );

    private static final List<String> CODE_SNIPPETS = Arrays.asList(
            "public static void main(String[] args) { System.out.println(\"Hello Speed Typer!\"); }",
            "List<String> items = list.stream().filter(s -> s.startsWith(\"Java\")).collect(Collectors.toList());",
            "async function fetchData(url) { const res = await fetch(url); return await res.json(); }",
            "def calculate_wpm(typed_chars, elapsed_seconds): return (typed_chars / 5) / (elapsed_seconds / 60)",
            "Map<String, Integer> scoreBoard = new HashMap<>(); scoreBoard.put(\"JavaTyper\", 120);"
    );

    private static final List<String> QUOTES = Arrays.asList(
            "Success is not final, failure is not fatal: it is the courage to continue that counts. - Winston Churchill",
            "Code is like humor. When you have to explain it, it's bad. - Cory House",
            "Simplicity is prerequisite for reliability. - Edsger W. Dijkstra",
            "The only way to do great work is to love what you do. - Steve Jobs",
            "Talk is cheap. Show me the code. - Linus Torvalds"
    );

    private final Random random = new Random();

    public String getRandomParagraph(String category) {
        if (category == null) {
            category = "WORDS";
        }

        switch (category.toUpperCase()) {
            case "CODE":
                return CODE_SNIPPETS.get(random.nextInt(CODE_SNIPPETS.size()));
            case "QUOTES":
                return QUOTES.get(random.nextInt(QUOTES.size()));
            case "WORDS":
            default:
                return generateRandomWords(40);
        }
    }

    public String generateRandomWords(int wordCount) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wordCount; i++) {
            if (i > 0) sb.append(" ");
            sb.append(COMMON_WORDS.get(random.nextInt(COMMON_WORDS.size())));
        }
        return sb.toString();
    }
}
