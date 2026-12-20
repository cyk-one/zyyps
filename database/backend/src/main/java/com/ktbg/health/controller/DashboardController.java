package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.dto.DashboardSummary;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ApiResponse<DashboardSummary> summary(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(dashboardService.summary(currentUser.getId()));
    }
}

