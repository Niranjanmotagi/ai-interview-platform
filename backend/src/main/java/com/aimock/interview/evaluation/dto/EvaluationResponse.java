package com.aimock.interview.evaluation.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** API view of an answer evaluation. */
public record EvaluationResponse(
        BigDecimal score,
        BigDecimal technicalScore,
        BigDecimal communicationScore,
        BigDecimal problemSolvingScore,
        String strengths,
        String weaknesses,
        String suggestions,
        String modelUsed,
        Instant evaluatedAt
) {
}
