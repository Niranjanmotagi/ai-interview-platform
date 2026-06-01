package com.aimock.interview.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic, offline AI provider used when no Gemini API key is configured.
 * It returns realistically-shaped JSON for each {@link AiTask} so the entire
 * platform (skill analysis, question generation, answer evaluation) runs and is
 * testable without external calls or a key. Responses are built with Jackson so
 * they are always valid JSON.
 */
public class MockAiClient implements AiClient {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean mock() {
        return true;
    }

    @Override
    public String complete(AiPrompt prompt) {
        return switch (prompt.task()) {
            case SKILL_ANALYSIS -> mockSkillAnalysis(prompt.userPrompt());
            case QUESTION_GENERATION -> mockQuestions(prompt.userPrompt());
            case ANSWER_EVALUATION -> mockEvaluation(prompt.userPrompt());
            case ROADMAP_GENERATION -> writeJson(Map.of("items", List.of()));
        };
    }

    // ---------- SKILL ANALYSIS ----------

    private record Known(String name, String category) {
    }

    private String mockSkillAnalysis(String input) {
        String lower = input == null ? "" : input.toLowerCase();
        List<Known> catalogue = List.of(
                new Known("Java", "LANGUAGE"), new Known("Python", "LANGUAGE"),
                new Known("JavaScript", "LANGUAGE"), new Known("TypeScript", "LANGUAGE"),
                new Known("SQL", "LANGUAGE"), new Known("Spring Boot", "FRAMEWORK"),
                new Known("React", "FRAMEWORK"), new Known("Hibernate", "FRAMEWORK"),
                new Known("PostgreSQL", "TOOL"), new Known("Redis", "TOOL"),
                new Known("Docker", "TOOL"), new Known("Kubernetes", "TOOL"),
                new Known("AWS", "TOOL"), new Known("Kafka", "TOOL"));

        List<Known> detected = catalogue.stream()
                .filter(k -> lower.contains(k.name().toLowerCase()))
                .toList();
        if (detected.isEmpty()) {
            detected = List.of(new Known("Java", "LANGUAGE"),
                    new Known("Spring Boot", "FRAMEWORK"), new Known("SQL", "LANGUAGE"));
        }

        List<Map<String, Object>> skills = new ArrayList<>();
        for (Known k : detected) {
            Map<String, Object> skill = new LinkedHashMap<>();
            skill.put("name", k.name());
            skill.put("category", k.category());
            skill.put("proficiency", "INTERMEDIATE");
            skill.put("confidence", 0.78);
            skills.add(skill);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("yearsExperience", 3);
        root.put("skills", skills);
        return writeJson(root);
    }

    // ---------- QUESTION GENERATION ----------

    private String mockQuestions(String prompt) {
        int count = extractInt(prompt, "NUMBER_OF_QUESTIONS", 5);
        List<String> skills = extractCsv(prompt, "SKILLS");
        if (skills.isEmpty()) {
            skills = List.of("Data Structures", "System Design", "Databases", "Concurrency", "Testing");
        }
        String difficulty = extractToken(prompt, "DIFFICULTY", "MEDIUM");
        String[] cycle = {"EASY", "MEDIUM", "HARD"};

        List<Map<String, Object>> questions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String skill = skills.get(i % skills.size());
            String diff = "MIXED".equalsIgnoreCase(difficulty) ? cycle[i % 3] : difficulty.toUpperCase();
            if (!diff.equals("EASY") && !diff.equals("MEDIUM") && !diff.equals("HARD")) {
                diff = "MEDIUM";
            }
            Map<String, Object> q = new LinkedHashMap<>();
            q.put("questionText", "Explain how you would use " + skill
                    + " to solve a real-world problem, and describe one trade-off you weighed.");
            q.put("topic", skill);
            q.put("difficulty", diff);
            q.put("referenceAnswer", "A strong answer covers the core concepts of " + skill
                    + ", gives a concrete example, and discusses trade-offs.");
            q.put("keywords", skill + ", trade-offs, example");
            questions.add(q);
        }
        return writeJson(Map.of("questions", questions));
    }

    // ---------- ANSWER EVALUATION ----------

    private String mockEvaluation(String prompt) {
        String answer = afterMarker(prompt, "CANDIDATE ANSWER:");
        int words = answer.isBlank() ? 0 : answer.trim().split("\\s+").length;
        double base = Math.max(1.0, Math.min(9.5, 3.0 + words / 12.0));

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("score", round1(base));
        m.put("technicalScore", round1(Math.min(10.0, base + 0.3)));
        m.put("communicationScore", round1(Math.max(1.0, base - 0.4)));
        m.put("problemSolvingScore", round1(base));
        m.put("strengths", words > 40
                ? "Clear structure with relevant detail and an example."
                : "Addresses the question directly.");
        m.put("weaknesses", words < 25
                ? "The answer is brief and lacks concrete examples."
                : "Could go deeper on trade-offs and edge cases.");
        m.put("suggestions", "Add a concrete example, mention complexity/trade-offs, "
                + "and structure the answer as situation → approach → result.");
        return writeJson(m);
    }

    // ---------- helpers ----------

    private String writeJson(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private int extractInt(String text, String key, int fallback) {
        Matcher m = Pattern.compile(Pattern.quote(key) + "\\s*=\\s*(\\d+)").matcher(text == null ? "" : text);
        return m.find() ? Integer.parseInt(m.group(1)) : fallback;
    }

    private String extractToken(String text, String key, String fallback) {
        Matcher m = Pattern.compile(Pattern.quote(key) + "\\s*=\\s*([A-Za-z_]+)").matcher(text == null ? "" : text);
        return m.find() ? m.group(1) : fallback;
    }

    private List<String> extractCsv(String text, String key) {
        Matcher m = Pattern.compile(Pattern.quote(key) + "\\s*=\\s*(.*)").matcher(text == null ? "" : text);
        if (!m.find()) {
            return List.of();
        }
        String line = m.group(1).trim();
        if (line.isEmpty() || line.equalsIgnoreCase("general software engineering")) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (String part : line.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
        return out;
    }

    private String afterMarker(String text, String marker) {
        if (text == null) {
            return "";
        }
        int idx = text.indexOf(marker);
        return idx < 0 ? "" : text.substring(idx + marker.length()).trim();
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
