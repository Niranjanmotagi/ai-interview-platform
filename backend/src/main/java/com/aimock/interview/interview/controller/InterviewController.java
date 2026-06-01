package com.aimock.interview.interview.controller;

import com.aimock.interview.common.dto.ApiResponse;
import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.interview.dto.AnswerResponse;
import com.aimock.interview.interview.dto.InterviewSessionResponse;
import com.aimock.interview.interview.dto.InterviewSessionSummary;
import com.aimock.interview.interview.dto.StartInterviewRequest;
import com.aimock.interview.interview.dto.SubmitAnswerRequest;
import com.aimock.interview.interview.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
@Tag(name = "Interviews", description = "AI mock interviews: generate questions, submit answers, get AI feedback")
@SecurityRequirement(name = "bearerAuth")
public class InterviewController {

    private final InterviewService interviewService;

    @Operation(summary = "Start a mock interview (AI generates questions from skills/role/difficulty)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<InterviewSessionResponse> start(Authentication authentication,
                                                       @Valid @RequestBody StartInterviewRequest request) {
        return ApiResponse.ok(interviewService.start(authentication.getName(), request), "Interview started");
    }

    @Operation(summary = "My interview history (paginated)")
    @GetMapping
    public ApiResponse<PageResponse<InterviewSessionSummary>> history(
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ApiResponse.ok(interviewService.history(authentication.getName(), pageable));
    }

    @Operation(summary = "Get a full interview with questions, answers and evaluations")
    @GetMapping("/{id}")
    public ApiResponse<InterviewSessionResponse> get(Authentication authentication, @PathVariable Long id) {
        return ApiResponse.ok(interviewService.get(authentication.getName(), id));
    }

    @Operation(summary = "Submit an answer to a question; returns the AI evaluation")
    @PostMapping("/questions/{questionId}/answers")
    public ApiResponse<AnswerResponse> submitAnswer(Authentication authentication,
                                                    @PathVariable Long questionId,
                                                    @Valid @RequestBody SubmitAnswerRequest request) {
        return ApiResponse.ok(interviewService.submitAnswer(authentication.getName(), questionId, request),
                "Answer evaluated");
    }

    @Operation(summary = "Complete an interview; computes the overall score")
    @PostMapping("/{id}/complete")
    public ApiResponse<InterviewSessionResponse> complete(Authentication authentication, @PathVariable Long id) {
        return ApiResponse.ok(interviewService.complete(authentication.getName(), id), "Interview completed");
    }

    @Operation(summary = "Abandon an in-progress interview")
    @PostMapping("/{id}/abandon")
    public ApiResponse<Void> abandon(Authentication authentication, @PathVariable Long id) {
        interviewService.abandon(authentication.getName(), id);
        return ApiResponse.message("Interview abandoned");
    }

    @Operation(summary = "Delete an interview and its answers/evaluations")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(Authentication authentication, @PathVariable Long id) {
        interviewService.delete(authentication.getName(), id);
        return ApiResponse.message("Interview deleted");
    }
}
