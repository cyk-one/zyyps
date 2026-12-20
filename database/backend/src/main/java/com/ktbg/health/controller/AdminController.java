package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.service.AdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ApiResponse<List<AppUser>> users(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(adminService.users(currentUser));
    }

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> statistics(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(adminService.statistics(currentUser));
    }
}

