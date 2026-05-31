package com.aimock.interview.ai;

/** Small helper to clean up LLM JSON output (models often wrap JSON in ``` fences). */
public final class JsonExtractor {

    private JsonExtractor() {
    }

    public static String stripCodeFences(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```[a-zA-Z]*\\s*", "").replaceAll("```\\s*$", "").trim();
        }
        return trimmed;
    }
}
