package com.aimock.interview.ai;

/**
 * Abstraction over the generative-AI provider. Services depend on this interface
 * only (Dependency Inversion), so the concrete {@code GeminiAiClient} can be
 * swapped for {@code MockAiClient} purely through configuration — the rest of the
 * application is unaware which one is active.
 */
public interface AiClient {

    /**
     * Run a completion and return the model's raw text output (usually JSON,
     * when {@link AiPrompt#expectsJson()} is true).
     *
     * @throws com.aimock.interview.common.exception.AiException if the provider call fails
     */
    String complete(AiPrompt prompt);

    /** @return true if this is the no-key mock provider. */
    boolean mock();
}
