package com.ktbg.health.repository;

import com.ktbg.health.model.entity.ExerciseRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExerciseRecordRepository extends JpaRepository<ExerciseRecord, Long> {
    List<ExerciseRecord> findByUserIdOrderByRecordDateDesc(Long userId);
    long countByUserId(Long userId);
    long countByUserIdAndRecordDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
}

