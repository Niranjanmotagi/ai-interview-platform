package com.aimock.interview.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SubmitAnswerRequest(

        @NotBlank(message = "Answer is required")
        @Size(max = 10_000, message = "Answer is too long")
        String answer,

        @PositiveOrZero(message = "timeTakenSeconds cannot be negative")
        Integer timeTakenSeconds
) {
}
