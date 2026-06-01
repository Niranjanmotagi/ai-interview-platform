package com.aimock.interview.analytics.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Candidate analytics dashboard: scores, counts, topic performance and progress trend. */
public record DashboardResponse(
        ScoreSummary scores,
        long totalSessions,
        long completedSessions,
        long questionsAnswered,
        List<TopicPerformanceDto> strongTopics,
        List<TopicPerformanceDto> weakTopics,
        List<TopicPerformanceDto> topics,
        List<TrendPointDto> progressTrend
) {

    public record ScoreSummary(
            BigDecimal overall,
            BigDecimal technical,
            BigDecimal communication,
            BigDecimal problemSolving
    ) {
    }

    public record TopicPerformanceDto(
            String topic,
            BigDecimal averageScore,
            BigDecimal bestScore,
            long attempts
    ) {
    }

    public record TrendPointDto(
            Long sessionId,
            String title,
            BigDecimal score,
            Instant completedAt
    ) {
    }
}
