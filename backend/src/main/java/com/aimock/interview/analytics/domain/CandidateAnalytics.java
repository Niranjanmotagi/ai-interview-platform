package com.aimock.interview.analytics.domain;

import com.aimock.interview.user.domain.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** Materialized per-user analytics snapshot (refreshed when an interview completes). */
@Entity
@Table(
        name = "candidate_analytics",
        uniqueConstraints = @UniqueConstraint(name = "uq_analytics_user", columnNames = "user_id")
)
@Getter
@Setter
@NoArgsConstructor
public class CandidateAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "overall_score", nullable = false, precision = 4, scale = 2)
    private BigDecimal overallScore = BigDecimal.ZERO;

    @Column(name = "technical_score", nullable = false, precision = 4, scale = 2)
    private BigDecimal technicalScore = BigDecimal.ZERO;

    @Column(name = "communication_score", nullable = false, precision = 4, scale = 2)
    private BigDecimal communicationScore = BigDecimal.ZERO;

    @Column(name = "problem_solving_score", nullable = false, precision = 4, scale = 2)
    private BigDecimal problemSolvingScore = BigDecimal.ZERO;

    @Column(name = "total_sessions", nullable = false)
    private int totalSessions = 0;

    @Column(name = "total_questions_answered", nullable = false)
    private int totalQuestionsAnswered = 0;

    @Column(name = "last_calculated_at", nullable = false)
    private Instant lastCalculatedAt = Instant.now();
}
