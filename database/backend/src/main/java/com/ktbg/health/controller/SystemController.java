package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 为前端登录页和部署排查提供无需登录的服务状态检查。
 */
@RestController
@RequestMapping("/system")
public class SystemController {

    private final DataSource dataSource;

    public SystemController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, String>>> status() {
        Map<String, String> details = new LinkedHashMap<>();
        details.put("service", "health-detection-backend");
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1")) {
            statement.execute();
            details.put("status", "UP");
            details.put("database", "UP");
            return ResponseEntity.ok(ApiResponse.ok(details));
        } catch (Exception exception) {
            details.put("status", "DEGRADED");
            details.put("database", "DOWN");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(ApiResponse.fail("后端已启动，但无法连接 MySQL。请检查数据库地址、账号和密码。"));
        }
    }
}
