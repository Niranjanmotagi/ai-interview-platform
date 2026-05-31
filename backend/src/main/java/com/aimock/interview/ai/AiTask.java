package com.aimock.interview.ai;

/**
 * The kind of work an {@link AiClient} call performs. Real providers may ignore
 * it; the mock provider uses it to return appropriately-shaped sample data.
 */
public enum AiTask {
    SKILL_ANALYSIS,
    QUESTION_GENERATION,
    ANSWER_EVALUATION,
    ROADMAP_GENERATION
}
