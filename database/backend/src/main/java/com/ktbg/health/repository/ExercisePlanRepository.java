package com.ktbg.health.repository;

import com.ktbg.health.model.entity.ExercisePlan;
import com.ktbg.health.model.enums.PlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExercisePlanRepository extends JpaRepository<ExercisePlan, Long> {
    List<ExercisePlan> findByStatusOrderByStartDateDesc(PlanStatus status);
    long countByStatus(PlanStatus status);
}

