package com.aimock.interview.analytics.repository;

import com.aimock.interview.analytics.domain.CandidateAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateAnalyticsRepository extends JpaRepository<CandidateAnalytics, Long> {

    Optional<CandidateAnalytics> findByUserId(Long userId);
}
