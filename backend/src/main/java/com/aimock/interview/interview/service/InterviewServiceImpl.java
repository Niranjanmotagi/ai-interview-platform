package com.aimock.interview.interview.service;

import com.aimock.interview.common.audit.AuditService;
import com.aimock.interview.common.dto.PageResponse;
import com.aimock.interview.common.exception.AiException;
import com.aimock.interview.common.exception.BadRequestException;
import com.aimock.interview.common.exception.DuplicateResourceException;
import com.aimock.interview.common.exception.ResourceNotFoundException;
import com.aimock.interview.evaluation.domain.AnswerEvaluation;
import com.aimock.interview.evaluation.dto.AiAnswerEvaluation;
import com.aimock.interview.evaluation.repository.AnswerEvaluationRepository;
import com.aimock.interview.evaluation.service.AnswerEvaluator;
import com.aimock.interview.interview.domain.Answer;
import com.aimock.interview.interview.domain.Difficulty;
import com.aimock.interview.interview.domain.ExperienceLevel;
import com.aimock.interview.interview.domain.InterviewQuestion;
import com.aimock.interview.interview.domain.InterviewSession;
import com.aimock.interview.interview.domain.SessionStatus;
import com.aimock.interview.interview.dto.AiGeneratedQuestions;
import com.aimock.interview.interview.dto.AnswerResponse;
import com.aimock.interview.interview.dto.InterviewSessionResponse;
import com.aimock.interview.interview.dto.InterviewSessionSummary;
import com.aimock.interview.interview.dto.StartInterviewRequest;
import com.aimock.interview.interview.dto.SubmitAnswerRequest;
import com.aimock.interview.interview.mapper.InterviewMapper;
import com.aimock.interview.interview.repository.AnswerRepository;
import com.aimock.interview.interview.repository.InterviewQuestionRepository;
import com.aimock.interview.interview.repository.InterviewSessionRepository;
import com.aimock.interview.resume.domain.Resume;
import com.aimock.interview.resume.repository.ResumeRepository;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private static final int DEFAULT_QUESTIONS = 5;

    private final InterviewSessionRepository sessionRepository;
    private final InterviewQuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final AnswerEvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final InterviewQuestionGenerator questionGenerator;
    private final AnswerEvaluator answerEvaluator;
    private final InterviewMapper mapper;
    private final AuditService auditService;

    @Override
    @Transactional
    public InterviewSessionResponse start(String email, StartInterviewRequest request) {
        User user = getUser(email);
        Difficulty difficulty = parseEnum(Difficulty.class, request.difficulty(), Difficulty.MEDIUM);
        ExperienceLevel experienceLevel = parseEnum(ExperienceLevel.class, request.experienceLevel(), null);
        int count = request.numberOfQuestions() == null ? DEFAULT_QUESTIONS : request.numberOfQuestions();

        Resume resume = null;
        List<String> skills = new ArrayList<>();
        if (request.resumeId() != null) {
            resume = resumeRepository.findByIdAndUserId(request.resumeId(), user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", request.resumeId()));
            resume.getSkills().forEach(s -> skills.add(s.getSkillName()));
        }

        List<AiGeneratedQuestions.Question> generated = questionGenerator.generate(
                skills, request.targetRole(), experienceLevel, difficulty, count, request.topics());
        if (generated.isEmpty()) {
            throw new AiException("AI did not return any questions; please try again");
        }

        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setResume(resume);
        session.setTitle(deriveTitle(request));
        session.setTargetRole(request.targetRole());
        session.setExperienceLevel(experienceLevel);
        session.setDifficulty(difficulty);
        session.setStatus(SessionStatus.IN_PROGRESS);
        session.setStartedAt(Instant.now());

        int sequence = 1;
        for (AiGeneratedQuestions.Question gq : generated) {
            InterviewQuestion question = new InterviewQuestion();
            question.setSequenceNo(sequence++);
            question.setQuestionText(gq.questionText().trim());
            question.setTopic(gq.topic());
            question.setDifficulty(questionDifficulty(gq.difficulty(), difficulty));
            question.setReferenceAnswer(gq.referenceAnswer());
            question.setKeywords(gq.keywords());
            session.addQuestion(question);
        }
        session.setTotalQuestions(session.getQuestions().size());

        session = sessionRepository.save(session);
        auditService.record("INTERVIEW_STARTED", "InterviewSession", String.valueOf(session.getId()),
                "questions=" + session.getTotalQuestions());

        // No answers/evaluations yet.
        return mapper.toResponse(session, Map.of(), Map.of());
    }

    @Override
    @Transactional(readOnly = true)
    public InterviewSessionResponse get(String email, Long sessionId) {
        return buildDetail(getOwnedSession(email, sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InterviewSessionSummary> history(String email, Pageable pageable) {
        User user = getUser(email);
        Page<InterviewSession> page = sessionRepository.findByUserId(user.getId(), pageable);
        return PageResponse.from(page.map(mapper::toSummary));
    }

    @Override
    @Transactional
    public AnswerResponse submitAnswer(String email, Long questionId, SubmitAnswerRequest request) {
        InterviewQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", questionId));

        InterviewSession session = question.getSession();
        // Ownership: hide existence from non-owners by returning 404.
        if (!session.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new ResourceNotFoundException("Question", "id", questionId);
        }
        if (session.getStatus() == SessionStatus.COMPLETED || session.getStatus() == SessionStatus.ABANDONED) {
            throw new BadRequestException("This interview is already " + session.getStatus());
        }
        if (answerRepository.existsByQuestionId(questionId)) {
            throw new DuplicateResourceException("This question has already been answered");
        }

        Answer answer = new Answer();
        answer.setQuestion(question);
        answer.setUser(session.getUser());
        answer.setAnswerText(request.answer().trim());
        answer.setTimeTakenSeconds(request.timeTakenSeconds());
        answer = answerRepository.save(answer);

        AiAnswerEvaluation ai = answerEvaluator.evaluate(
                question.getQuestionText(), question.getReferenceAnswer(), answer.getAnswerText());

        AnswerEvaluation evaluation = new AnswerEvaluation();
        evaluation.setAnswer(answer);
        evaluation.setScore(score(ai.score(), 5.0));
        evaluation.setTechnicalScore(scoreOrNull(ai.technicalScore()));
        evaluation.setCommunicationScore(scoreOrNull(ai.communicationScore()));
        evaluation.setProblemSolvingScore(scoreOrNull(ai.problemSolvingScore()));
        evaluation.setStrengths(ai.strengths());
        evaluation.setWeaknesses(ai.weaknesses());
        evaluation.setSuggestions(ai.suggestions());
        evaluation.setModelUsed(answerEvaluator.modelLabel());
        evaluation = evaluationRepository.save(evaluation);

        auditService.record("ANSWER_SUBMITTED", "Answer", String.valueOf(answer.getId()),
                "question=" + questionId + ", score=" + evaluation.getScore());

        return mapper.toAnswerResponse(answer, evaluation);
    }

    @Override
    @Transactional
    public InterviewSessionResponse complete(String email, Long sessionId) {
        InterviewSession session = getOwnedSession(email, sessionId);

        List<Long> questionIds = session.getQuestions().stream().map(InterviewQuestion::getId).toList();
        List<Answer> answers = questionIds.isEmpty() ? List.of() : answerRepository.findByQuestionIdIn(questionIds);
        List<Long> answerIds = answers.stream().map(Answer::getId).toList();
        List<AnswerEvaluation> evaluations = answerIds.isEmpty()
                ? List.of() : evaluationRepository.findByAnswerIdIn(answerIds);

        if (!evaluations.isEmpty()) {
            BigDecimal sum = evaluations.stream()
                    .map(AnswerEvaluation::getScore)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            session.setOverallScore(sum.divide(BigDecimal.valueOf(evaluations.size()), 2, RoundingMode.HALF_UP));
        }
        session.setStatus(SessionStatus.COMPLETED);
        session.setCompletedAt(Instant.now());

        auditService.record("INTERVIEW_COMPLETED", "InterviewSession", String.valueOf(sessionId),
                "overallScore=" + session.getOverallScore());

        Map<Long, Answer> answersByQuestionId = answers.stream()
                .collect(Collectors.toMap(a -> a.getQuestion().getId(), a -> a));
        Map<Long, AnswerEvaluation> evalByAnswerId = evaluations.stream()
                .collect(Collectors.toMap(e -> e.getAnswer().getId(), e -> e));
        return mapper.toResponse(session, answersByQuestionId, evalByAnswerId);
    }

    @Override
    @Transactional
    public void abandon(String email, Long sessionId) {
        InterviewSession session = getOwnedSession(email, sessionId);
        if (session.getStatus() == SessionStatus.COMPLETED) {
            throw new BadRequestException("A completed interview cannot be abandoned");
        }
        session.setStatus(SessionStatus.ABANDONED);
        session.setCompletedAt(Instant.now());
        auditService.record("INTERVIEW_ABANDONED", "InterviewSession", String.valueOf(sessionId), null);
    }

    @Override
    @Transactional
    public void delete(String email, Long sessionId) {
        InterviewSession session = getOwnedSession(email, sessionId);
        List<Long> questionIds = session.getQuestions().stream().map(InterviewQuestion::getId).toList();
        List<Answer> answers = questionIds.isEmpty() ? List.of() : answerRepository.findByQuestionIdIn(questionIds);
        List<Long> answerIds = answers.stream().map(Answer::getId).toList();
        if (!answerIds.isEmpty()) {
            evaluationRepository.deleteAll(evaluationRepository.findByAnswerIdIn(answerIds));
            answerRepository.deleteAll(answers);
        }
        sessionRepository.delete(session); // cascades questions (orphanRemoval)
        auditService.record("INTERVIEW_DELETED", "InterviewSession", String.valueOf(sessionId), null);
    }

    // ----------------------------------------------------------------------

    private InterviewSessionResponse buildDetail(InterviewSession session) {
        List<Long> questionIds = session.getQuestions().stream().map(InterviewQuestion::getId).toList();
        List<Answer> answers = questionIds.isEmpty() ? List.of() : answerRepository.findByQuestionIdIn(questionIds);
        List<Long> answerIds = answers.stream().map(Answer::getId).toList();
        List<AnswerEvaluation> evaluations = answerIds.isEmpty()
                ? List.of() : evaluationRepository.findByAnswerIdIn(answerIds);

        Map<Long, Answer> answersByQuestionId = answers.stream()
                .collect(Collectors.toMap(a -> a.getQuestion().getId(), a -> a));
        Map<Long, AnswerEvaluation> evalByAnswerId = evaluations.stream()
                .collect(Collectors.toMap(e -> e.getAnswer().getId(), e -> e));
        return mapper.toResponse(session, answersByQuestionId, evalByAnswerId);
    }

    private String deriveTitle(StartInterviewRequest request) {
        if (request.title() != null && !request.title().isBlank()) {
            return request.title().trim();
        }
        String role = (request.targetRole() != null && !request.targetRole().isBlank())
                ? request.targetRole().trim() : "Mock";
        return role + " Interview";
    }

    /** Questions are only EASY/MEDIUM/HARD; resolve MIXED/blank to a concrete level. */
    private Difficulty questionDifficulty(String raw, Difficulty sessionDifficulty) {
        Difficulty parsed = parseEnum(Difficulty.class, raw, null);
        if (parsed == null || parsed == Difficulty.MIXED) {
            return (sessionDifficulty == null || sessionDifficulty == Difficulty.MIXED)
                    ? Difficulty.MEDIUM : sessionDifficulty;
        }
        return parsed;
    }

    private BigDecimal score(Double value, double fallback) {
        double d = value == null ? fallback : value;
        d = Math.max(0.0, Math.min(10.0, d));
        return BigDecimal.valueOf(d).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal scoreOrNull(Double value) {
        if (value == null) {
            return null;
        }
        double d = Math.max(0.0, Math.min(10.0, value));
        return BigDecimal.valueOf(d).setScale(2, RoundingMode.HALF_UP);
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

    private User getUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private InterviewSession getOwnedSession(String email, Long sessionId) {
        User user = getUser(email);
        return sessionRepository.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("InterviewSession", "id", sessionId));
    }
}
