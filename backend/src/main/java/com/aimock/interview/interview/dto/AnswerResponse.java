package com.aimock.interview.interview.dto;

import com.aimock.interview.evaluation.dto.EvaluationResponse;

import java.time.Instant;

public record AnswerResponse(
        Long id,
        Long questionId,
        String answerText,
        Integer timeTakenSeconds,
        Instant submittedAt,
        EvaluationResponse evaluation
) {
}
