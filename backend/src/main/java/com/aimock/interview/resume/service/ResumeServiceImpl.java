package com.aimock.interview.resume.service;

import com.aimock.interview.common.audit.AuditService;
import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.common.exception.BadRequestException;
import com.aimock.interview.common.exception.ResourceNotFoundException;
import com.aimock.interview.resume.domain.Proficiency;
import com.aimock.interview.resume.domain.Resume;
import com.aimock.interview.resume.domain.ResumeSkill;
import com.aimock.interview.resume.domain.ResumeStatus;
import com.aimock.interview.resume.domain.SkillCategory;
import com.aimock.interview.resume.dto.AiSkillAnalysis;
import com.aimock.interview.resume.dto.ResumeResponse;
import com.aimock.interview.resume.mapper.ResumeMapper;
import com.aimock.interview.resume.repository.ResumeRepository;
import com.aimock.interview.resume.storage.ResumeStorageService;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final ResumeStorageService storageService;
    private final ResumeTextExtractor textExtractor;
    private final ResumeAiAnalyzer analyzer;
    private final ResumeMapper resumeMapper;
    private final AuditService auditService;

    @Override
    @Transactional
    public ResumeResponse upload(String email, MultipartFile file) {
        validatePdf(file);
        User user = getUser(email);

        byte[] content = readBytes(file);
        String text = textExtractor.extract(content);
        String storageKey = storageService.store(user.getId(), content);

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setFileName(StringUtils.cleanPath(
                Objects.requireNonNullElse(file.getOriginalFilename(), "resume.pdf")));
        resume.setStorageKey(storageKey);
        resume.setContentType(Objects.requireNonNullElse(file.getContentType(), "application/pdf"));
        resume.setSizeBytes(file.getSize());
        resume.setExtractedText(text);
        resume.setStatus(ResumeStatus.PARSED);
        resume = resumeRepository.save(resume);

        applyAnalysis(resume, text);

        auditService.record("RESUME_UPLOADED", "Resume", String.valueOf(resume.getId()),
                "file=" + resume.getFileName());
        return resumeMapper.toResponse(resume);
    }

    @Override
    @Transactional
    public ResumeResponse analyze(String email, Long resumeId) {
        Resume resume = getOwned(email, resumeId);
        String text = resume.getExtractedText();
        if (text == null || text.isBlank()) {
            text = textExtractor.extract(storageService.read(resume.getStorageKey()));
            resume.setExtractedText(text);
        }
        applyAnalysis(resume, text);
        auditService.record("RESUME_ANALYZED", "Resume", String.valueOf(resumeId), null);
        return resumeMapper.toResponse(resume);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse get(String email, Long resumeId) {
        return resumeMapper.toResponse(getOwned(email, resumeId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ResumeResponse> list(String email, Pageable pageable) {
        User user = getUser(email);
        Page<Resume> page = resumeRepository.findByUserId(user.getId(), pageable);
        return PageResponse.from(page.map(resumeMapper::toResponse));
    }

    @Override
    @Transactional
    public void delete(String email, Long resumeId) {
        Resume resume = getOwned(email, resumeId);
        String storageKey = resume.getStorageKey();
        resumeRepository.delete(resume);
        storageService.delete(storageKey);
        auditService.record("RESUME_DELETED", "Resume", String.valueOf(resumeId), null);
    }

    // ----------------------------------------------------------------------

    /** Runs AI analysis and maps results onto the resume. Never fails the caller: marks FAILED instead. */
    private void applyAnalysis(Resume resume, String text) {
        try {
            AiSkillAnalysis analysis = analyzer.analyze(text);
            resume.clearSkills();
            if (analysis.skills() != null) {
                analysis.skills().stream()
                        .filter(s -> s.name() != null && !s.name().isBlank())
                        .limit(50)
                        .forEach(s -> resume.addSkill(toSkill(s)));
            }
            if (analysis.yearsExperience() != null) {
                resume.setYearsExperience((short) Math.max(0, Math.min(99, analysis.yearsExperience())));
            }
            resume.setStatus(ResumeStatus.ANALYZED);
        } catch (Exception e) {
            log.warn("AI analysis failed for resume {}: {}", resume.getId(), e.getMessage());
            resume.setStatus(ResumeStatus.FAILED);
        }
    }

    private ResumeSkill toSkill(AiSkillAnalysis.Skill source) {
        ResumeSkill skill = new ResumeSkill();
        skill.setSkillName(source.name().trim());
        skill.setCategory(parseEnum(SkillCategory.class, source.category(), SkillCategory.TOOL));
        skill.setProficiency(parseEnum(Proficiency.class, source.proficiency(), null));
        if (source.confidence() != null) {
            double clamped = Math.max(0.0, Math.min(1.0, source.confidence()));
            skill.setConfidenceScore(BigDecimal.valueOf(clamped).setScale(3, RoundingMode.HALF_UP));
        }
        return skill;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, E fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    private void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Resume file is required");
        }
        String contentType = file.getContentType();
        String name = file.getOriginalFilename();
        boolean pdfType = contentType != null
                && (contentType.equalsIgnoreCase("application/pdf")
                || contentType.equalsIgnoreCase("application/octet-stream"));
        boolean pdfName = name != null && name.toLowerCase().endsWith(".pdf");
        if (!pdfType && !pdfName) {
            throw new BadRequestException("Only PDF resumes are supported");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Could not read the uploaded file");
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private Resume getOwned(String email, Long resumeId) {
        User user = getUser(email);
        return resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));
    }
}
