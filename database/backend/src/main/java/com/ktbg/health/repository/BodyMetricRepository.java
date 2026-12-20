package com.ktbg.health.repository;

import com.ktbg.health.model.entity.BodyMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BodyMetricRepository extends JpaRepository<BodyMetric, Long> {
    List<BodyMetric> findByUserIdOrderByMeasureTimeDesc(Long userId);
    Optional<BodyMetric> findFirstByUserIdOrderByMeasureTimeDesc(Long userId);
    long countByUserId(Long userId);
}

