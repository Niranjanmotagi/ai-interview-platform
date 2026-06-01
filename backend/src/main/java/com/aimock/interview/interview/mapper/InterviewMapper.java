package com.aimock.interview.interview.mapper;

import com.aimock.interview.evaluation.domain.AnswerEvaluation;
import com.aimock.interview.evaluation.dto.EvaluationResponse;
import com.aimock.interview.interview.domain.Answer;
import com.aimock.interview.interview.domain.InterviewQuestion;
import com.aimock.interview.interview.domain.InterviewSession;
import com.aimock.interview.interview.dto.AnswerResponse;
import com.aimock.interview.interview.dto.InterviewSessionResponse;
import com.aimock.interview.interview.dto.InterviewSessionSummary;
import com.aimock.interview.interview.dto.QuestionResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Maps interview entities to DTOs. Answers/evaluations are supplied as pre-loaded maps to avoid N+1. */
@Component
public class InterviewMapper {

    public InterviewSessionSummary toSummary(InterviewSession session) {
        return new InterviewSessionSummary(
                session.getId(),
                session.getTitle(),
                session.getTargetRole(),
                session.getDifficulty().name(),
                session.getStatus().name(),
                session.getTotalQuestions(),
                session.getOverallScore(),
                session.getCreatedAt(),
                session.getCompletedAt()
        );
    }

    public InterviewSessionResponse toResponse(InterviewSession session,
                                               Map<Long, Answer> answersByQuestionId,
                                               Map<Long, AnswerEvaluation> evaluationsByAnswerId) {
        List<QuestionResponse> questions = session.getQuestions().stream()
                .map(q -> toQuestionResponse(q, answersByQuestionId, evaluationsByAnswerId))
                .toList();

        return new InterviewSessionResponse(
                session.getId(),
                session.getTitle(),
                session.getTargetRole(),
                session.getExperienceLevel() == null ? null : session.getExperienceLevel().name(),
                session.getDifficulty().name(),
                session.getStatus().name(),
                session.getTotalQuestions(),
                session.getOverallScore(),
                session.getStartedAt(),
                session.getCompletedAt(),
                session.getCreatedAt(),
                session.getResume() == null ? null : session.getResume().getId(),
                questions
        );
    }

    public AnswerResponse toAnswerResponse(Answer answer, AnswerEvaluation evaluation) {
        return new AnswerResponse(
                answer.getId(),
                answer.getQuestion().getId(),
                answer.getAnswerText(),
                answer.getTimeTakenSeconds(),
                answer.getSubmittedAt(),
                evaluation == null ? null : toEvaluationResponse(evaluation)
        );
    }

    public EvaluationResponse toEvaluationResponse(AnswerEvaluation e) {
        return new EvaluationResponse(
                e.getScore(),
                e.getTechnicalScore(),
                e.getCommunicationScore(),
                e.getProblemSolvingScore(),
                e.getStrengths(),
                e.getWeaknesses(),
                e.getSuggestions(),
                e.getModelUsed(),
                e.getEvaluatedAt()
        );
    }

    private QuestionResponse toQuestionResponse(InterviewQuestion question,
                                                Map<Long, Answer> answersByQuestionId,
                                                Map<Long, AnswerEvaluation> evaluationsByAnswerId) {
        Answer answer = answersByQuestionId.get(question.getId());
        AnswerResponse answerResponse = (answer == null)
                ? null
                : toAnswerResponse(answer, evaluationsByAnswerId.get(answer.getId()));

        return new QuestionResponse(
                question.getId(),
                question.getSequenceNo(),
                question.getQuestionText(),
                question.getTopic(),
                question.getDifficulty().name(),
                answer != null,
                answerResponse
        );
    }
}
