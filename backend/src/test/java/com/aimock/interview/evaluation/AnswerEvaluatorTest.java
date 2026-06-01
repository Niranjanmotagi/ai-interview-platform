package com.aimock.interview.evaluation;

import com.aimock.interview.ai.AiProperties;
import com.aimock.interview.ai.MockAiClient;
import com.aimock.interview.evaluation.dto.AiAnswerEvaluation;
import com.aimock.interview.evaluation.service.AnswerEvaluator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnswerEvaluatorTest {

    private final AnswerEvaluator evaluator =
            new AnswerEvaluator(new MockAiClient(), new ObjectMapper(), new AiProperties());

    @Test
    @DisplayName("a fuller answer scores higher than a one-word answer")
    void longerAnswerScoresHigher() {
        AiAnswerEvaluation brief = evaluator.evaluate("Explain indexing", "ref", "short");
        AiAnswerEvaluation detailed = evaluator.evaluate("Explain indexing", "ref", "word ".repeat(120));

        assertThat(detailed.score()).isGreaterThan(brief.score());
        assertThat(detailed.score()).isBetween(0.0, 10.0);
        assertThat(detailed.suggestions()).isNotBlank();
    }

    @Test
    @DisplayName("model label reflects the mock provider")
    void modelLabelIsMock() {
        assertThat(evaluator.modelLabel()).isEqualTo("mock");
    }
}
