package com.ktbg.health.repository;

import com.ktbg.health.model.entity.PlanExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanExecutionRepository extends JpaRepository<PlanExecution, Long> {
    List<PlanExecution> findByUserIdOrderByExecutionDateDesc(Long userId);
    long countByUserIdAndCompleted(Long userId, Boolean completed);
}

