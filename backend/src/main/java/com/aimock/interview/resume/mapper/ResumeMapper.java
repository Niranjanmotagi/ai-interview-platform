package com.aimock.interview.resume.mapper;

import com.aimock.interview.resume.domain.Resume;
import com.aimock.interview.resume.domain.ResumeSkill;
import com.aimock.interview.resume.dto.ResumeResponse;
import com.aimock.interview.resume.dto.ResumeSkillResponse;
import org.springframework.stereotype.Component;

import java.util.List;

/** Maps {@link Resume} entities to API DTOs. Call inside a transaction (touches lazy skills). */
@Component
public class ResumeMapper {

    public ResumeResponse toResponse(Resume resume) {
        List<ResumeSkillResponse> skills = resume.getSkills().stream()
                .map(this::toSkillResponse)
                .toList();

        return new ResumeResponse(
                resume.getId(),
                resume.getFileName(),
                resume.getContentType(),
                resume.getSizeBytes(),
                resume.getStatus().name(),
                resume.getYearsExperience(),
                resume.getUploadedAt(),
                skills
        );
    }

    private ResumeSkillResponse toSkillResponse(ResumeSkill skill) {
        return new ResumeSkillResponse(
                skill.getSkillName(),
                skill.getCategory() == null ? null : skill.getCategory().name(),
                skill.getProficiency() == null ? null : skill.getProficiency().name(),
                skill.getConfidenceScore()
        );
    }
}
