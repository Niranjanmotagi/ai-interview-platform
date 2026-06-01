package com.aimock.interview.analytics.repository;

import com.aimock.interview.analytics.domain.TopicPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicPerformanceRepository extends JpaRepository<TopicPerformance, Long> {

    List<TopicPerformance> findByUserId(Long userId);

    void deleteByUserId(Long userId);
}
