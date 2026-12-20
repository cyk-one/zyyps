package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.ExercisePlan;
import com.ktbg.health.model.entity.PlanExecution;
import com.ktbg.health.model.enums.PlanStatus;
import com.ktbg.health.model.enums.UserRole;
import com.ktbg.health.repository.ExercisePlanRepository;
import com.ktbg.health.repository.PlanExecutionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PlanService {

    private final ExercisePlanRepository planRepository;
    private final PlanExecutionRepository executionRepository;

    public PlanService(ExercisePlanRepository planRepository, PlanExecutionRepository executionRepository) {
        this.planRepository = planRepository;
        this.executionRepository = executionRepository;
    }

    public List<ExercisePlan> listActive() {
        return planRepository.findByStatusOrderByStartDateDesc(PlanStatus.ACTIVE);
    }

    public ExercisePlan create(AppUser user, ExercisePlan input) {
        requireAdmin(user);
        input.setId(null);
        input.setCreatedByUserId(user.getId());
        if (input.getStatus() == null) {
            input.setStatus(PlanStatus.ACTIVE);
        }
        return planRepository.save(input);
    }

    public PlanExecution submitExecution(AppUser user, Long planId, PlanExecution input) {
        if (!planRepository.existsById(planId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "运动计划不存在");
        }
        PlanExecution execution = new PlanExecution();
        execution.setPlanId(planId);
        execution.setUserId(user.getId());
        execution.setExecutionDate(input.getExecutionDate() == null ? LocalDate.now() : input.getExecutionDate());
        execution.setCompleted(Boolean.TRUE.equals(input.getCompleted()));
        execution.setFeedback(input.getFeedback());
        return executionRepository.save(execution);
    }

    private void requireAdmin(AppUser user) {
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
    }
}
