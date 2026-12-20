package com.ktbg.health.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER_ATTRIBUTE = "currentUser";

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        AppUser user = authService.resolveUser(request.getHeader("Authorization"));
        if (user == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json;charset=UTF-8");
            try {
                objectMapper.writeValue(response.getWriter(), ApiResponse.fail("登录状态已失效，请重新登录"));
            } catch (java.io.IOException exception) {
                throw new IllegalStateException("无法写入认证失败响应", exception);
            }
            return false;
        }
        request.setAttribute(CURRENT_USER_ATTRIBUTE, user);
        return true;
    }
}

