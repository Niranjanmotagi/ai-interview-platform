package com.aimock.interview.resume.service;

import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.resume.dto.ResumeResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {

    ResumeResponse upload(String email, MultipartFile file);

    ResumeResponse analyze(String email, Long resumeId);

    ResumeResponse get(String email, Long resumeId);

    PageResponse<ResumeResponse> list(String email, Pageable pageable);

    void delete(String email, Long resumeId);
}
