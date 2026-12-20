package com.ktbg.health.model.entity;

import com.ktbg.health.model.enums.AlertLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "alert_record")
public class AlertRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false, length = 64)
    private String metricCode;
    @Column(nullable = false, length = 64)
    private String metricName;
    private BigDecimal metricValue;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertLevel level = AlertLevel.WARNING;
    @Column(nullable = false, length = 300)
    private String message;
    private Long sourceMetricId;
    @Column(nullable = false)
    private Boolean readStatus = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

