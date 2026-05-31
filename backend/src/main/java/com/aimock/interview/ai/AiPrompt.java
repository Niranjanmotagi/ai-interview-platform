package com.aimock.interview.ai;

/**
 * A single AI request: the task type, an optional system instruction, the user
 * prompt, and whether a JSON response is expected (providers can then request a
 * JSON response MIME type).
 */
public record AiPrompt(
        AiTask task,
        String systemInstruction,
        String userPrompt,
        boolean expectsJson
) {

    public static AiPrompt json(AiTask task, String systemInstruction, String userPrompt) {
        return new AiPrompt(task, systemInstruction, userPrompt, true);
    }

    public static AiPrompt text(AiTask task, String systemInstruction, String userPrompt) {
        return new AiPrompt(task, systemInstruction, userPrompt, false);
    }
}
