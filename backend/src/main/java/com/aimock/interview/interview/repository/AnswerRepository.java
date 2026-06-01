package com.aimock.interview.interview.repository;

import com.aimock.interview.interview.domain.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {

    boolean existsByQuestionId(Long questionId);

    List<Answer> findByQuestionIdIn(Collection<Long> questionIds);
}
