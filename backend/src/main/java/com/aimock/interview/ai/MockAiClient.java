package com.aimock.interview.ai;

import java.util.List;

/**
 * Deterministic, offline AI provider used when no Gemini API key is configured.
 * It returns realistically-shaped JSON for each {@link AiTask} so the whole
 * platform runs and is testable without external calls or a key.
 */
public class MockAiClient implements AiClient {

    @Override
    public boolean mock() {
        return true;
    }

    @Override
    public String complete(AiPrompt prompt) {
        return switch (prompt.task()) {
            case SKILL_ANALYSIS -> mockSkillAnalysis(prompt.userPrompt());
            case QUESTION_GENERATION -> mockQuestions();
            case ANSWER_EVALUATION -> mockEvaluation();
            case ROADMAP_GENERATION -> mockRoadmap();
        };
    }

    private record Known(String name, String category) {
    }

    /** Detects common technologies mentioned in the resume text to feel data-driven. */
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

        StringBuilder sb = new StringBuilder("{\"yearsExperience\":3,\"skills\":[");
        for (int i = 0; i < detected.size(); i++) {
            Known k = detected.get(i);
            sb.append("{\"name\":\"").append(k.name())
                    .append("\",\"category\":\"").append(k.category())
                    .append("\",\"proficiency\":\"INTERMEDIATE\",\"confidence\":0.78}");
            if (i < detected.size() - 1) {
                sb.append(',');
            }
        }
        return sb.append("]}").toString();
    }

    private String mockQuestions() {
        // Placeholder shape for Phase 3 (interview question generation).
        return "{\"questions\":[]}";
    }

    private String mockEvaluation() {
        // Placeholder shape for Phase 4 (answer evaluation).
        return "{\"score\":7.0,\"technicalScore\":7.0,\"communicationScore\":7.0,"
                + "\"problemSolvingScore\":7.0,\"strengths\":\"Clear structure.\","
                + "\"weaknesses\":\"Lacks depth.\",\"suggestions\":\"Add concrete examples.\"}";
    }

    private String mockRoadmap() {
        // Placeholder shape for Phase 6 (learning roadmap).
        return "{\"items\":[]}";
    }
}
