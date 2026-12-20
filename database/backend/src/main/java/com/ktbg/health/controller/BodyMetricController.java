package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.BodyMetric;
import com.ktbg.health.model.dto.MetricImportResult;
import com.ktbg.health.service.BodyMetricService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/body-metrics")
public class BodyMetricController {

    private final BodyMetricService metricService;
    public BodyMetricController(BodyMetricService metricService) {
        this.metricService = metricService;
    }

    @GetMapping
    public ApiResponse<List<BodyMetric>> list(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(metricService.list(currentUser));
    }

    @PostMapping
    public ApiResponse<BodyMetric> create(@CurrentUser AppUser currentUser, @RequestBody BodyMetric input) {
        return ApiResponse.ok("身体指标已保存", metricService.create(currentUser, input));
    }

    @PostMapping("/import-csv")
    public ApiResponse<MetricImportResult> importCsv(@CurrentUser AppUser currentUser,
                                                      @RequestParam("file") MultipartFile file) {
        MetricImportResult result = metricService.importCsv(currentUser, file);
        return ApiResponse.ok("体检数据导入完成", result);
    }
}

