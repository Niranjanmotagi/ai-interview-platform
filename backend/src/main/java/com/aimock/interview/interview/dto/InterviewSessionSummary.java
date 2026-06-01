package com.aimock.interview.interview.dto;

import java.math.BigDecimal;
import java.time.Instant;

/** Lightweight session view for history/list endpoints (no questions). */
public record InterviewSessionSummary(
        Long id,
        String title,
        String targetRole,
        String difficulty,
        String status,
        int totalQuestions,
        BigDecimal overallScore,
        Instant createdAt,
        Instant completedAt
) {
}
