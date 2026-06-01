package com.aimock.interview.analytics.domain;

import com.aimock.interview.user.domain.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** Per-user, per-topic performance snapshot. */
@Entity
@Table(
        name = "topic_performance",
        uniqueConstraints = @UniqueConstraint(name = "uq_topic_user", columnNames = {"user_id", "topic"})
)
@Getter
@Setter
@NoArgsConstructor
public class TopicPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 120)
    private String topic;

    @Column(nullable = false)
    private int attempts = 0;

    @Column(name = "avg_score", nullable = false, precision = 4, scale = 2)
    private BigDecimal avgScore = BigDecimal.ZERO;

    @Column(name = "best_score", nullable = false, precision = 4, scale = 2)
    private BigDecimal bestScore = BigDecimal.ZERO;

    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;
}
