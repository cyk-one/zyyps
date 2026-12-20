package com.ktbg.health.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank @Size(min = 6, message = "长度不能小于6位") String password,
        String realName,
        String phone
) {
}

