package com.ktbg.health.repository;

import com.ktbg.health.model.entity.AlertRule;
import com.ktbg.health.model.enums.AlertLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    List<AlertRule> findByEnabledTrue();
    boolean existsByMetricCodeAndLevel(String metricCode, AlertLevel level);
}

