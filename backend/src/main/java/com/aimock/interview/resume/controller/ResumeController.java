package com.aimock.interview.resume.controller;

import com.aimock.interview.common.dto.ApiResponse;
import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.resume.dto.ResumeResponse;
import com.aimock.interview.resume.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
@Tag(name = "Resumes", description = "Resume upload, parsing and AI skill analysis")
@SecurityRequirement(name = "bearerAuth")
public class ResumeController {

    private final ResumeService resumeService;

    @Operation(summary = "Upload a PDF resume; text is extracted and skills analysed by AI")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ResumeResponse> upload(Authentication authentication,
                                              @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(resumeService.upload(authentication.getName(), file),
                "Resume uploaded and analysed");
    }

    @Operation(summary = "List my resumes (paginated)")
    @GetMapping
    public ApiResponse<PageResponse<ResumeResponse>> list(
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20, sort = "uploadedAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ApiResponse.ok(resumeService.list(authentication.getName(), pageable));
    }

    @Operation(summary = "Get one of my resumes with its extracted skills")
    @GetMapping("/{id}")
    public ApiResponse<ResumeResponse> get(Authentication authentication, @PathVariable Long id) {
        return ApiResponse.ok(resumeService.get(authentication.getName(), id));
    }

    @Operation(summary = "Re-run AI skill analysis on an existing resume")
    @PostMapping("/{id}/analyze")
    public ApiResponse<ResumeResponse> analyze(Authentication authentication, @PathVariable Long id) {
        return ApiResponse.ok(resumeService.analyze(authentication.getName(), id), "Resume re-analysed");
    }

    @Operation(summary = "Delete a resume and its stored file")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(Authentication authentication, @PathVariable Long id) {
        resumeService.delete(authentication.getName(), id);
        return ApiResponse.message("Resume deleted");
    }
}
