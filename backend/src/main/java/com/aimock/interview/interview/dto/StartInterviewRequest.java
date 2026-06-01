package com.aimock.interview.interview.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Request to start a mock interview. Most fields are optional; sensible defaults apply. */
public record StartInterviewRequest(

        @Schema(description = "Optional resume to tailor questions to its analysed skills", example = "1")
        Long resumeId,

        @Size(max = 200)
        String title,

        @Schema(example = "Backend Engineer")
        @Size(max = 150)
        String targetRole,

        @Schema(description = "JUNIOR | MID | SENIOR", example = "MID")
        String experienceLevel,

        @Schema(description = "EASY | MEDIUM | HARD | MIXED", example = "MEDIUM")
        String difficulty,

        @Schema(example = "5")
        @Min(value = 1, message = "At least 1 question")
        @Max(value = 20, message = "At most 20 questions")
        Integer numberOfQuestions,

        @Schema(description = "Optional topics to focus on")
        List<@NotBlank String> topics
) {
}
