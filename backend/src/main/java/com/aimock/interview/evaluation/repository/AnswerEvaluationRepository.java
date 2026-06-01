package com.aimock.interview.evaluation.repository;

import com.aimock.interview.evaluation.domain.AnswerEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnswerEvaluationRepository extends JpaRepository<AnswerEvaluation, Long> {

    Optional<AnswerEvaluation> findByAnswerId(Long answerId);

    List<AnswerEvaluation> findByAnswerIdIn(Collection<Long> answerIds);
}
