package com.ktbg.health.repository;

import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.model.enums.AlertLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {
    List<AlertRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserIdAndReadStatusFalse(Long userId);
    boolean existsByUserIdAndMetricCodeAndLevelAndSourceMetricId(
            Long userId, String metricCode, AlertLevel level, Long sourceMetricId);
    Optional<AlertRecord> findByIdAndUserId(Long id, Long userId);
}

