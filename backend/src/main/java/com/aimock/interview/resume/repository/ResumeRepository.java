package com.aimock.interview.resume.repository;

import com.aimock.interview.resume.domain.Resume;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Page<Resume> findByUserId(Long userId, Pageable pageable);

    /** Ownership-aware fetch; eagerly loads skills to avoid lazy access after the tx. */
    @EntityGraph(attributePaths = "skills")
    Optional<Resume> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}
