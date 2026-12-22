package com.ktbg.health.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.ktbg.health.model.enums.DataSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "exercise_record")
public class ExerciseRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private LocalDate recordDate;
    @Column(nullable = false, length = 64)
    private String exerciseType;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DataSource source = DataSource.USER;
    private Integer steps = 0;
    private Integer durationMinutes = 0;
    private BigDecimal calories = BigDecimal.ZERO;
    @Column(length = 300)
    private String remark;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}

