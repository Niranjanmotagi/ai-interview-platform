package com.aimock.interview.resume.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Internal shape the AI provider returns for skill analysis. Parsed from the
 * model's JSON output; unknown fields are ignored so prompt drift doesn't break us.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AiSkillAnalysis(
        Integer yearsExperience,
        List<Skill> skills
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Skill(
            String name,
            String category,
            String proficiency,
            Double confidence
    ) {
    }
}
