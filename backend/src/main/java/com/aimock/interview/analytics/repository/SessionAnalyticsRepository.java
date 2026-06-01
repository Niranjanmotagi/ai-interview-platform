package com.aimock.interview.analytics.repository;

import com.aimock.interview.analytics.dto.AnalyticsViews;
import com.aimock.interview.interview.domain.InterviewSession;
import com.aimock.interview.interview.domain.SessionStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Read-only aggregate/count queries over {@link InterviewSession} for analytics. */
public interface SessionAnalyticsRepository extends Repository<InterviewSession, Long> {

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, SessionStatus status);

    @Query("""
            SELECT s.id AS sessionId,
                   s.title AS title,
                   s.overallScore AS score,
                   s.completedAt AS completedAt
            FROM InterviewSession s
            WHERE s.user.id = :userId AND s.status = :status AND s.overallScore IS NOT NULL
            ORDER BY s.completedAt ASC
            """)
    List<AnalyticsViews.TrendPoint> findTrend(@Param("userId") Long userId, @Param("status") SessionStatus status);
}
