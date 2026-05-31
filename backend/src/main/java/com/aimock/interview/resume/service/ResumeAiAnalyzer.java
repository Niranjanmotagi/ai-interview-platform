package com.aimock.interview.resume.service;

import com.aimock.interview.ai.AiClient;
import com.aimock.interview.ai.AiPrompt;
import com.aimock.interview.ai.AiTask;
import com.aimock.interview.ai.JsonExtractor;
import com.aimock.interview.common.exception.AiException;
import com.aimock.interview.resume.dto.AiSkillAnalysis;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Builds the skill-analysis prompt, calls the configured {@link AiClient}, and
 * parses the JSON response into {@link AiSkillAnalysis}. This is the only place
 * that knows the prompt contract, so swapping models/prompts stays localized.
 */
@Component
@RequiredArgsConstructor
public class ResumeAiAnalyzer {

    /** Cap how much resume text we send to keep token usage and latency bounded. */
    private static final int MAX_CHARS = 12_000;

    private static final String SYSTEM_INSTRUCTION = """
            You are a senior technical recruiter. Extract the candidate's skills from the resume text.
            Respond with ONLY valid JSON in exactly this shape:
            {
              "yearsExperience": <integer total years of professional experience>,
              "skills": [
                {
                  "name": "<skill name>",
                  "category": "LANGUAGE | FRAMEWORK | TOOL | SOFT | DOMAIN",
                  "proficiency": "BEGINNER | INTERMEDIATE | ADVANCED",
                  "confidence": <number between 0 and 1>
                }
              ]
            }
            Include at most 25 of the most relevant skills. Do not add commentary or markdown.
            """;

    private final AiClient aiClient;
    private final ObjectMapper objectMapper;

    public AiSkillAnalysis analyze(String resumeText) {
        String input = resumeText == null ? "" : resumeText;
        if (input.length() > MAX_CHARS) {
            input = input.substring(0, MAX_CHARS);
        }

        AiPrompt prompt = AiPrompt.json(AiTask.SKILL_ANALYSIS, SYSTEM_INSTRUCTION,
                "RESUME TEXT:\n" + input);
        String raw = aiClient.complete(prompt);

        try {
            return objectMapper.readValue(JsonExtractor.stripCodeFences(raw), AiSkillAnalysis.class);
        } catch (Exception e) {
            throw new AiException("Could not parse AI skill-analysis response", e);
        }
    }
}
