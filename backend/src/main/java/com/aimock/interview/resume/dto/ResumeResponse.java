package com.aimock.interview.resume.dto;

import java.time.Instant;
import java.util.List;

public record ResumeResponse(
        Long id,
        String fileName,
        String contentType,
        long sizeBytes,
        String status,
        Short yearsExperience,
        Instant uploadedAt,
        List<ResumeSkillResponse> skills
) {
}
