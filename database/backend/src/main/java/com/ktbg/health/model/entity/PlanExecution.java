package com.ktbg.health.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "plan_execution")
public class PlanExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long planId;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private LocalDate executionDate;
    @Column(nullable = false)
    private Boolean completed = false;
    @Column(length = 500)
    private String feedback;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

