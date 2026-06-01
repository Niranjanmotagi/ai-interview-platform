package com.aimock.interview.analytics.repository;

import com.aimock.interview.analytics.dto.AnalyticsViews;
import com.aimock.interview.evaluation.domain.AnswerEvaluation;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Read-only aggregate queries over {@link AnswerEvaluation} for analytics.
 * Lives in the analytics module so the evaluation module stays unaware of it.
 */
public interface EvaluationAnalyticsRepository extends Repository<AnswerEvaluation, Long> {

    @Query("""
            SELECT AVG(e.score) AS overall,
                   AVG(e.technicalScore) AS technical,
                   AVG(e.communicationScore) AS communication,
                   AVG(e.problemSolvingScore) AS problemSolving,
                   COUNT(e) AS answered
            FROM AnswerEvaluation e
            WHERE e.answer.user.id = :userId
            """)
    AnalyticsViews.OverallStats overallStats(@Param("userId") Long userId);

    @Query("""
            SELECT q.topic AS topic,
                   AVG(e.score) AS averageScore,
                   MAX(e.score) AS bestScore,
                   COUNT(e) AS attempts
            FROM AnswerEvaluation e
            JOIN e.answer a
            JOIN a.question q
            WHERE a.user.id = :userId AND q.topic IS NOT NULL
            GROUP BY q.topic
            """)
    List<AnalyticsViews.TopicStat> topicStats(@Param("userId") Long userId);
}
