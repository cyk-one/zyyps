package com.ktbg.health.controller;

import com.ktbg.health.common.ApiResponse;
import com.ktbg.health.config.CurrentUser;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.ExerciseRecord;
import com.ktbg.health.service.ExerciseRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exercise-records")
public class ExerciseRecordController {

    private final ExerciseRecordService recordService;
    public ExerciseRecordController(ExerciseRecordService recordService) {
        this.recordService = recordService;
    }

    @GetMapping
    public ApiResponse<List<ExerciseRecord>> list(@CurrentUser AppUser currentUser) {
        return ApiResponse.ok(recordService.list(currentUser));
    }

    @PostMapping
    public ApiResponse<ExerciseRecord> create(@CurrentUser AppUser currentUser, @RequestBody ExerciseRecord input) {
        return ApiResponse.ok("运动记录已保存", recordService.create(currentUser, input));
    }

    @PutMapping("/{id}")
    public ApiResponse<ExerciseRecord> update(@CurrentUser AppUser currentUser, @PathVariable Long id,
                                              @RequestBody ExerciseRecord input) {
        return ApiResponse.ok("运动记录已更新", recordService.update(currentUser, id, input));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@CurrentUser AppUser currentUser, @PathVariable Long id) {
        recordService.delete(currentUser, id);
        return ApiResponse.ok("运动记录已删除", null);
    }
}

