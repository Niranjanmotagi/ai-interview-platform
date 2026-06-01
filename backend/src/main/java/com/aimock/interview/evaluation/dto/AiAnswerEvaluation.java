package com.aimock.interview.evaluation.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Raw shape the AI returns when evaluating an answer (parsed from JSON). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AiAnswerEvaluation(
        Double score,
        Double technicalScore,
        Double communicationScore,
        Double problemSolvingScore,
        String strengths,
        String weaknesses,
        String suggestions
) {
}
