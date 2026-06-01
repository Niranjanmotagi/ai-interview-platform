package com.aimock.interview.interview.repository;

import com.aimock.interview.interview.domain.InterviewSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    Page<InterviewSession> findByUserId(Long userId, Pageable pageable);

    /** Ownership-aware detail fetch; eagerly loads the question list. */
    @EntityGraph(attributePaths = "questions")
    Optional<InterviewSession> findByIdAndUserId(Long id, Long userId);
}
