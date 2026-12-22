package com.ktbg.health.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.ktbg.health.model.enums.DataSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "body_metric")
public class BodyMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private LocalDateTime measureTime;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DataSource source = DataSource.USER;
    private BigDecimal weightKg;
    private BigDecimal bmi;
    private Integer heartRate;
    private Integer systolicPressure;
    private Integer diastolicPressure;
    private BigDecimal bodyFatRate;
    @Column(length = 300)
    private String remark;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}

