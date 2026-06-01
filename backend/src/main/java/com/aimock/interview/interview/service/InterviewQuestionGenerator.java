package com.aimock.interview.interview.service;

import com.aimock.interview.ai.AiClient;
import com.aimock.interview.ai.AiPrompt;
import com.aimock.interview.ai.AiTask;
import com.aimock.interview.ai.JsonExtractor;
import com.aimock.interview.common.exception.AiException;
import com.aimock.interview.interview.domain.Difficulty;
import com.aimock.interview.interview.domain.ExperienceLevel;
import com.aimock.interview.interview.dto.AiGeneratedQuestions;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/** Builds the question-generation prompt, calls the AI provider and parses the result. */
@Component
@RequiredArgsConstructor
public class InterviewQuestionGenerator {

    private static final String SYSTEM_INSTRUCTION = """
            You are an expert technical interviewer. Generate interview questions tailored to the
            candidate's skills, target role and experience. Respond with ONLY valid JSON:
            {
              "questions": [
                {
                  "questionText": "<the question>",
                  "topic": "<short topic/skill>",
                  "difficulty": "EASY | MEDIUM | HARD",
                  "referenceAnswer": "<concise ideal answer for grading>",
                  "keywords": "<comma-separated key points>"
                }
              ]
            }
            Produce exactly NUMBER_OF_QUESTIONS questions. If DIFFICULTY=MIXED, vary difficulty across
            questions; otherwise use the requested difficulty. No markdown, no commentary.
            """;

    private final AiClient aiClient;
    private final ObjectMapper objectMapper;

    public List<AiGeneratedQuestions.Question> generate(List<String> skills,
                                                        String targetRole,
                                                        ExperienceLevel experienceLevel,
                                                        Difficulty difficulty,
                                                        int count,
                                                        List<String> topics) {
        String userPrompt = buildUserPrompt(skills, targetRole, experienceLevel, difficulty, count, topics);
        String raw = aiClient.complete(AiPrompt.json(AiTask.QUESTION_GENERATION, SYSTEM_INSTRUCTION, userPrompt));

        AiGeneratedQuestions parsed;
        try {
            parsed = objectMapper.readValue(JsonExtractor.stripCodeFences(raw), AiGeneratedQuestions.class);
        } catch (Exception e) {
            throw new AiException("Could not parse AI question-generation response", e);
        }

        List<AiGeneratedQuestions.Question> questions = parsed.questions() == null ? List.of() : parsed.questions();
        return questions.stream()
                .filter(q -> q.questionText() != null && !q.questionText().isBlank())
                .limit(count)
                .toList();
    }

    private String buildUserPrompt(List<String> skills, String targetRole, ExperienceLevel experienceLevel,
                                   Difficulty difficulty, int count, List<String> topics) {
        String skillsCsv = (skills == null || skills.isEmpty())
                ? "general software engineering"
                : String.join(", ", skills);
        String topicsCsv = (topics == null || topics.isEmpty()) ? "" : String.join(", ", topics);

        return """
                Generate interview questions for the following context.
                NUMBER_OF_QUESTIONS=%d
                ROLE=%s
                EXPERIENCE=%s
                DIFFICULTY=%s
                SKILLS=%s
                TOPICS=%s
                """.formatted(
                count,
                blankToDefault(targetRole, "unspecified"),
                experienceLevel == null ? "unspecified" : experienceLevel.name(),
                difficulty.name(),
                skillsCsv,
                topicsCsv);
    }

    private String blankToDefault(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
