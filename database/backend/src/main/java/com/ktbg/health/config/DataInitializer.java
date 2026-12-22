package com.ktbg.health.config;

import com.ktbg.health.model.entity.AlertRule;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.enums.AlertLevel;
import com.ktbg.health.model.enums.UserRole;
import com.ktbg.health.repository.AlertRuleRepository;
import com.ktbg.health.repository.AppUserRepository;
import com.ktbg.health.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final AuthService authService;

    @Value("${app.admin.password:admin123456}")
    private String adminPassword;

    public DataInitializer(AppUserRepository userRepository, AlertRuleRepository alertRuleRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.alertRuleRepository = alertRuleRepository;
        this.authService = authService;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPasswordHash(authService.encodePassword(adminPassword));
            admin.setRealName("系统管理员");
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
        }
        // alert_rule 以 (metric_code, level) 联合唯一，同一指标可按等级配置多条规则。
        // 当前初始化五项 WARNING 规则；DANGER/INFO 分级规则预留由后续配置补充，服务层已按等级分别评估与去重。
        createRule("BMI", "BMI", BigDecimal.valueOf(18.5), new BigDecimal("23.9"),
                AlertLevel.WARNING, "BMI指标超出参考范围，请结合体检建议关注体重管理。");
        createRule("HEART_RATE", "心率", BigDecimal.valueOf(60), BigDecimal.valueOf(100),
                AlertLevel.WARNING, "心率指标超出参考范围，请注意休息并持续观察。");
        createRule("SYSTOLIC_PRESSURE", "收缩压", BigDecimal.valueOf(90), BigDecimal.valueOf(140),
                AlertLevel.WARNING, "收缩压指标超出参考范围，请关注血压变化。");
        createRule("DIASTOLIC_PRESSURE", "舒张压", BigDecimal.valueOf(60), BigDecimal.valueOf(90),
                AlertLevel.WARNING, "舒张压指标超出参考范围，请关注血压变化。");
        createRule("BODY_FAT_RATE", "体脂率", BigDecimal.valueOf(5), BigDecimal.valueOf(30),
                AlertLevel.WARNING, "体脂率指标超出参考范围，请关注身体成分变化。");
    }

    private void createRule(String code, String name, BigDecimal min, BigDecimal max,
                            AlertLevel level, String message) {
        if (alertRuleRepository.existsByMetricCodeAndLevel(code, level)) {
            return;
        }
        AlertRule rule = new AlertRule();
        rule.setMetricCode(code);
        rule.setMetricName(name);
        rule.setMinValue(min);
        rule.setMaxValue(max);
        rule.setLevel(level);
        rule.setMessage(message);
        rule.setEnabled(true);
        alertRuleRepository.save(rule);
    }
}

