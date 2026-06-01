package com.aimock.interview.interview.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Raw shape the AI returns when generating questions (parsed from JSON). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AiGeneratedQuestions(List<Question> questions) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Question(
            String questionText,
            String topic,
            String difficulty,
            String referenceAnswer,
            String keywords
    ) {
    }
}
