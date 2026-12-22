package com.ktbg.health.model.entity;

import com.ktbg.health.model.enums.AlertLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "alert_rule", uniqueConstraints = @UniqueConstraint(
        name = "uk_alert_rule_metric_level", columnNames = {"metric_code", "level"}))
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 64)
    private String metricCode;
    @Column(nullable = false, length = 64)
    private String metricName;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertLevel level = AlertLevel.WARNING;
    @Column(nullable = false, length = 300)
    private String message;
    @Column(nullable = false)
    private Boolean enabled = true;
}

