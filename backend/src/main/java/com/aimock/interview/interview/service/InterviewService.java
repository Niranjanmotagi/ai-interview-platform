package com.aimock.interview.interview.service;

import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.interview.dto.AnswerResponse;
import com.aimock.interview.interview.dto.InterviewSessionResponse;
import com.aimock.interview.interview.dto.InterviewSessionSummary;
import com.aimock.interview.interview.dto.StartInterviewRequest;
import com.aimock.interview.interview.dto.SubmitAnswerRequest;
import org.springframework.data.domain.Pageable;

public interface InterviewService {

    InterviewSessionResponse start(String email, StartInterviewRequest request);

    InterviewSessionResponse get(String email, Long sessionId);

    PageResponse<InterviewSessionSummary> history(String email, Pageable pageable);

    AnswerResponse submitAnswer(String email, Long questionId, SubmitAnswerRequest request);

    InterviewSessionResponse complete(String email, Long sessionId);

    void abandon(String email, Long sessionId);

    void delete(String email, Long sessionId);
}
