package com.aimock.interview.resume;

import com.aimock.interview.ai.MockAiClient;
import com.aimock.interview.resume.dto.AiSkillAnalysis;
import com.aimock.interview.resume.service.ResumeAiAnalyzer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the real prompt-build + JSON-parse path using the deterministic
 * {@link MockAiClient} — no network or API key required.
 */
class ResumeAiAnalyzerTest {

    private final ResumeAiAnalyzer analyzer = new ResumeAiAnalyzer(new MockAiClient(), new ObjectMapper());

    @Test
    @DisplayName("parses skills the mock provider detects in the resume text")
    void parsesDetectedSkills() {
        AiSkillAnalysis result = analyzer.analyze(
                "Senior engineer experienced in Java, Spring Boot and PostgreSQL.");

        assertThat(result.yearsExperience()).isEqualTo(3);
        assertThat(result.skills()).isNotEmpty();
        assertThat(result.skills())
                .extracting(AiSkillAnalysis.Skill::name)
                .contains("Java", "Spring Boot", "PostgreSQL");
    }

    @Test
    @DisplayName("returns a sensible default skill set when nothing is detected")
    void fallsBackWhenNoSkillsDetected() {
        AiSkillAnalysis result = analyzer.analyze("Generic resume text with no known technologies.");

        assertThat(result.skills())
                .extracting(AiSkillAnalysis.Skill::name)
                .contains("Java");
    }
}
