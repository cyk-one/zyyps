package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.HealthProfile;
import com.ktbg.health.service.HealthProfileService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    private final HealthProfileService profileService;

    public ProfileController(HealthProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ApiResponse<HealthProfile> currentProfile(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(profileService.getOrCreate(currentUser.getId()));
    }

    @PutMapping
    public ApiResponse<HealthProfile> saveProfile(@CurrentUser AppUser currentUser, @RequestBody HealthProfile input) {
        return ApiResponse.ok("健康档案已保存", profileService.save(currentUser.getId(), input));
    }
}

