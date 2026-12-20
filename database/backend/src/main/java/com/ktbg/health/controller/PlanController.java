package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.ExercisePlan;
import com.ktbg.health.model.entity.PlanExecution;
import com.ktbg.health.service.PlanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plans")
public class PlanController {

    private final PlanService planService;
    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public ApiResponse<List<ExercisePlan>> list() {
        return ApiResponse.ok(planService.listActive());
    }

    @PostMapping
    public ApiResponse<ExercisePlan> create(@CurrentUser AppUser currentUser, @RequestBody ExercisePlan input) {
        return ApiResponse.ok("运动计划已创建", planService.create(currentUser, input));
    }

    @PostMapping("/{planId}/executions")
    public ApiResponse<PlanExecution> submitExecution(@CurrentUser AppUser currentUser, @PathVariable Long planId,
                                                      @RequestBody PlanExecution input) {
        return ApiResponse.ok("执行反馈已提交", planService.submitExecution(currentUser, planId, input));
    }
}

