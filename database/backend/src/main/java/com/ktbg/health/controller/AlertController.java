package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.service.AlertService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/alerts")
public class AlertController {

    private final AlertService alertService;
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ApiResponse<List<AlertRecord>> list(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(alertService.listByUser(currentUser.getId()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<AlertRecord> markRead(@CurrentUser AppUser currentUser, @PathVariable Long id) {
        return ApiResponse.ok("已标记为已读", alertService.markRead(currentUser.getId(), id));
    }

    @PostMapping("/read-all")
    public ApiResponse<Integer> markAllRead(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok("已全部标记为已读", alertService.markAllRead(currentUser.getId()));
    }
}

