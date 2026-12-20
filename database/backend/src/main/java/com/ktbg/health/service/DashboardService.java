package com.ktbg.health.service;

import com.ktbg.health.model.dto.DashboardSummary;
import com.ktbg.health.model.entity.BodyMetric;
import com.ktbg.health.repository.AlertRecordRepository;
import com.ktbg.health.repository.BodyMetricRepository;
import com.ktbg.health.repository.ExerciseRecordRepository;
import com.ktbg.health.repository.PlanExecutionRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final ExerciseRecordRepository exerciseRecordRepository;
    private final BodyMetricRepository bodyMetricRepository;
    private final AlertRecordRepository alertRecordRepository;
    private final PlanExecutionRepository planExecutionRepository;

    public DashboardService(ExerciseRecordRepository exerciseRecordRepository, BodyMetricRepository bodyMetricRepository,
                            AlertRecordRepository alertRecordRepository, PlanExecutionRepository planExecutionRepository) {
        this.exerciseRecordRepository = exerciseRecordRepository;
        this.bodyMetricRepository = bodyMetricRepository;
        this.alertRecordRepository = alertRecordRepository;
        this.planExecutionRepository = planExecutionRepository;
    }

    public DashboardSummary summary(Long userId) {
        BodyMetric latestMetric = bodyMetricRepository.findFirstByUserIdOrderByMeasureTimeDesc(userId).orElse(null);
        return new DashboardSummary(
                exerciseRecordRepository.countByUserId(userId),
                bodyMetricRepository.countByUserId(userId),
                alertRecordRepository.countByUserIdAndReadStatusFalse(userId),
                planExecutionRepository.countByUserIdAndCompleted(userId, true),
                latestMetric
        );
    }
}

