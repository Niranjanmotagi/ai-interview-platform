package com.aimock.interview.analytics.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Spring Data projection interfaces for analytics aggregate queries. Numeric
 * aggregate getters are typed as {@link Number} to stay robust to whether the
 * JPA provider returns Double or BigDecimal for {@code avg()}/{@code max()}.
 */
public final class AnalyticsViews {

    private AnalyticsViews() {
    }

    public interface OverallStats {
        Number getOverall();

        Number getTechnical();

        Number getCommunication();

        Number getProblemSolving();

        Long getAnswered();
    }

    public interface TopicStat {
        String getTopic();

        Number getAverageScore();

        Number getBestScore();

        Long getAttempts();
    }

    public interface TrendPoint {
        Long getSessionId();

        String getTitle();

        BigDecimal getScore();

        Instant getCompletedAt();
    }
}
