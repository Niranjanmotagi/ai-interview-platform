package com.aimock.interview.evaluation.domain;

import com.aimock.interview.interview.domain.Answer;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/** AI evaluation of a single answer (score 0–10 plus qualitative feedback). */
@Entity
@Table(
        name = "answer_evaluations",
        uniqueConstraints = @UniqueConstraint(name = "uq_eval_answer", columnNames = "answer_id")
)
@Getter
@Setter
@NoArgsConstructor
public class AnswerEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_id", nullable = false, unique = true)
    private Answer answer;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal score;

    @Column(name = "technical_score", precision = 4, scale = 2)
    private BigDecimal technicalScore;

    @Column(name = "communication_score", precision = 4, scale = 2)
    private BigDecimal communicationScore;

    @Column(name = "problem_solving_score", precision = 4, scale = 2)
    private BigDecimal problemSolvingScore;

    @Column(columnDefinition = "text")
    private String strengths;

    @Column(columnDefinition = "text")
    private String weaknesses;

    @Column(columnDefinition = "text")
    private String suggestions;

    @Column(name = "model_used", length = 80)
    private String modelUsed;

    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private Instant evaluatedAt;

    @PrePersist
    void onCreate() {
        if (evaluatedAt == null) {
            evaluatedAt = Instant.now();
        }
    }
}
