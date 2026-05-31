package com.aimock.interview.resume.dto;

import java.math.BigDecimal;

public record ResumeSkillResponse(
        String name,
        String category,
        String proficiency,
        BigDecimal confidence
) {
}
