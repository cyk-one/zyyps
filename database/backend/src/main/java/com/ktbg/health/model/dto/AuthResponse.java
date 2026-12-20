package com.ktbg.health.model.dto;

import com.ktbg.health.model.enums.UserRole;

public record AuthResponse(String token, Long userId, String username, String realName, UserRole role) {
}

