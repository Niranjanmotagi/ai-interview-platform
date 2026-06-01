package com.aimock.interview.interview.dto;

/**
 * Candidate-facing question view. Deliberately omits {@code referenceAnswer}/{@code keywords}
 * so ideal answers are never leaked to the candidate.
 */
public record QuestionResponse(
        Long id,
        int sequenceNo,
        String questionText,
        String topic,
        String difficulty,
        boolean answered,
        AnswerResponse answer
) {
}
