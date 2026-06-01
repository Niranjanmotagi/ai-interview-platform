package com.aimock.interview.interview;

import com.aimock.interview.ai.MockAiClient;
import com.aimock.interview.interview.domain.Difficulty;
import com.aimock.interview.interview.domain.ExperienceLevel;
import com.aimock.interview.interview.dto.AiGeneratedQuestions;
import com.aimock.interview.interview.service.InterviewQuestionGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InterviewQuestionGeneratorTest {

    private final InterviewQuestionGenerator generator =
            new InterviewQuestionGenerator(new MockAiClient(), new ObjectMapper());

    @Test
    @DisplayName("generates exactly the requested number of non-blank questions")
    void generatesRequestedCount() {
        List<AiGeneratedQuestions.Question> questions = generator.generate(
                List.of("Java", "Spring Boot"), "Backend Engineer",
                ExperienceLevel.MID, Difficulty.MEDIUM, 5, List.of());

        assertThat(questions).hasSize(5);
        assertThat(questions).allSatisfy(q -> assertThat(q.questionText()).isNotBlank());
    }

    @Test
    @DisplayName("MIXED difficulty varies question difficulty")
    void mixedDifficultyVaries() {
        List<AiGeneratedQuestions.Question> questions = generator.generate(
                List.of("Java"), null, null, Difficulty.MIXED, 3, List.of());

        assertThat(questions)
                .extracting(AiGeneratedQuestions.Question::difficulty)
                .contains("EASY", "MEDIUM", "HARD");
    }
}
