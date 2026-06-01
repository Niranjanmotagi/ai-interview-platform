package com.aimock.interview.interview.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

/**
 * One generated question inside a session. {@code referenceAnswer} and
 * {@code keywords} are kept server-side for evaluation and are never exposed to
 * the candidate via the question DTO.
 */
@Entity
@Table(
        name = "interview_questions",
        uniqueConstraints = @UniqueConstraint(name = "uq_question_seq", columnNames = {"session_id", "sequence_no"})
)
@Getter
@Setter
@NoArgsConstructor
public class InterviewQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private InterviewSession session;

    @Column(name = "sequence_no", nullable = false)
    private int sequenceNo;

    @Column(name = "question_text", nullable = false, columnDefinition = "text")
    private String questionText;

    @Column(length = 120)
    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty = Difficulty.MEDIUM;

    @Column(name = "reference_answer", columnDefinition = "text")
    private String referenceAnswer;

    @Column(columnDefinition = "text")
    private String keywords;
}
