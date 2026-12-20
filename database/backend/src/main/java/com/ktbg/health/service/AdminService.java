package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.enums.PlanStatus;
import com.ktbg.health.model.enums.UserRole;
import com.ktbg.health.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final AppUserRepository userRepository;
    private final ExerciseRecordRepository exerciseRecordRepository;
    private final BodyMetricRepository bodyMetricRepository;
    private final ExercisePlanRepository planRepository;
    private final AlertRecordRepository alertRecordRepository;

    public AdminService(AppUserRepository userRepository, ExerciseRecordRepository exerciseRecordRepository,
                        BodyMetricRepository bodyMetricRepository, ExercisePlanRepository planRepository,
                        AlertRecordRepository alertRecordRepository) {
        this.userRepository = userRepository;
        this.exerciseRecordRepository = exerciseRecordRepository;
        this.bodyMetricRepository = bodyMetricRepository;
        this.planRepository = planRepository;
        this.alertRecordRepository = alertRecordRepository;
    }

    public List<AppUser> users(AppUser currentUser) {
        requireAdmin(currentUser);
        return userRepository.findAll();
    }

    public Map<String, Object> statistics(AppUser currentUser) {
        requireAdmin(currentUser);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userCount", userRepository.count());
        stats.put("exerciseRecordCount", exerciseRecordRepository.count());
        stats.put("bodyMetricCount", bodyMetricRepository.count());
        stats.put("activePlanCount", planRepository.countByStatus(PlanStatus.ACTIVE));
        stats.put("alertCount", alertRecordRepository.count());
        return stats;
    }

    private void requireAdmin(AppUser user) {
        if (user.getRole() != UserRole.ADMIN) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
    }
}

