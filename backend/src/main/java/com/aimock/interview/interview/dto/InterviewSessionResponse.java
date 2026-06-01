package com.aimock.interview.interview.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Full interview detail including questions (and answers/evaluations when present). */
public record InterviewSessionResponse(
        Long id,
        String title,
        String targetRole,
        String experienceLevel,
        String difficulty,
        String status,
        int totalQuestions,
        BigDecimal overallScore,
        Instant startedAt,
        Instant completedAt,
        Instant createdAt,
        Long resumeId,
        List<QuestionResponse> questions
) {
}
