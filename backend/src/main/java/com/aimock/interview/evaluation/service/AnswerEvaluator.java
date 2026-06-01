package com.aimock.interview.evaluation.service;

import com.aimock.interview.ai.AiClient;
import com.aimock.interview.ai.AiPrompt;
import com.aimock.interview.ai.AiProperties;
import com.aimock.interview.ai.AiTask;
import com.aimock.interview.ai.JsonExtractor;
import com.aimock.interview.common.exception.AiException;
import com.aimock.interview.evaluation.dto.AiAnswerEvaluation;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Asks the configured {@link AiClient} to score a candidate answer and parses the
 * JSON result. The prompt contract lives here so model/prompt changes stay local.
 */
@Component
@RequiredArgsConstructor
public class AnswerEvaluator {

    private static final String SYSTEM_INSTRUCTION = """
            You are a senior technical interviewer evaluating a candidate's answer.
            Score from 0 to 10 (one decimal place allowed). Respond with ONLY valid JSON:
            {
              "score": <overall 0-10>,
              "technicalScore": <0-10>,
              "communicationScore": <0-10>,
              "problemSolvingScore": <0-10>,
              "strengths": "<what was good>",
              "weaknesses": "<what was missing or wrong>",
              "suggestions": "<specific, actionable improvements>"
            }
            Be specific and constructive. Do not add markdown or commentary outside the JSON.
            """;

    private final AiClient aiClient;
    private final ObjectMapper objectMapper;
    private final AiProperties aiProperties;

    public AiAnswerEvaluation evaluate(String question, String referenceAnswer, String candidateAnswer) {
        String userPrompt = buildPrompt(question, referenceAnswer, candidateAnswer);
        String raw = aiClient.complete(AiPrompt.json(AiTask.ANSWER_EVALUATION, SYSTEM_INSTRUCTION, userPrompt));
        try {
            return objectMapper.readValue(JsonExtractor.stripCodeFences(raw), AiAnswerEvaluation.class);
        } catch (Exception e) {
            throw new AiException("Could not parse AI evaluation response", e);
        }
    }

    /** Label recorded on the evaluation row so reports can distinguish real vs mock scoring. */
    public String modelLabel() {
        return aiClient.mock() ? "mock" : aiProperties.getModel();
    }

    private String buildPrompt(String question, String referenceAnswer, String candidateAnswer) {
        StringBuilder sb = new StringBuilder();
        sb.append("QUESTION:\n").append(question == null ? "" : question).append("\n\n");
        if (referenceAnswer != null && !referenceAnswer.isBlank()) {
            sb.append("REFERENCE ANSWER (ideal):\n").append(referenceAnswer).append("\n\n");
        }
        sb.append("CANDIDATE ANSWER:\n").append(candidateAnswer == null ? "" : candidateAnswer);
        return sb.toString();
    }
}
