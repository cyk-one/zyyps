package com.ktbg.health.model.dto;

import com.ktbg.health.model.entity.BodyMetric;

public record DashboardSummary(
        long exerciseRecordCount,
        long bodyMetricCount,
        long unreadAlertCount,
        long completedPlanCount,
        BodyMetric latestMetric
) {
}

