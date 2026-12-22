package com.ktbg.health.service;

import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.model.entity.AlertRule;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.BodyMetric;
import com.ktbg.health.model.entity.HealthProfile;
import com.ktbg.health.model.enums.DataSource;
import com.ktbg.health.model.dto.MetricImportIssue;
import com.ktbg.health.model.dto.MetricImportResult;
import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.repository.AlertRecordRepository;
import com.ktbg.health.repository.AlertRuleRepository;
import com.ktbg.health.repository.BodyMetricRepository;
import com.ktbg.health.repository.HealthProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BodyMetricService {

    private final BodyMetricRepository metricRepository;
    private final AlertRuleRepository ruleRepository;
    private final AlertRecordRepository alertRecordRepository;
    private final HealthProfileRepository profileRepository;
    private final TransactionTemplate transactionTemplate;

    public BodyMetricService(BodyMetricRepository metricRepository, AlertRuleRepository ruleRepository,
                             AlertRecordRepository alertRecordRepository, HealthProfileRepository profileRepository) {
        this(metricRepository, ruleRepository, alertRecordRepository, profileRepository, null);
    }

    @Autowired
    public BodyMetricService(BodyMetricRepository metricRepository, AlertRuleRepository ruleRepository,
                             AlertRecordRepository alertRecordRepository, HealthProfileRepository profileRepository,
                             PlatformTransactionManager transactionManager) {
        this.metricRepository = metricRepository;
        this.ruleRepository = ruleRepository;
        this.alertRecordRepository = alertRecordRepository;
        this.profileRepository = profileRepository;
        this.transactionTemplate = transactionManager == null ? null : new TransactionTemplate(transactionManager);
    }

    public List<BodyMetric> list(AppUser user) {
        return metricRepository.findByUserIdOrderByMeasureTimeDesc(user.getId());
    }

    /**
     * 导入当前登录用户的体检指标。每一行独立校验，错误行不会写入数据库。
     */
    public MetricImportResult importCsv(AppUser user, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择包含体检数据的 CSV 文件");
        }
        if (file.getSize() > 1024 * 1024) {
            throw new BusinessException("CSV 文件不能超过 1 MB");
        }

        int totalRows = 0;
        int successCount = 0;
        List<MetricImportIssue> issues = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new BusinessException("CSV 首行必须包含字段标题");
            }
            List<String> headers = splitCsvLine(headerLine).stream().map(this::normalizeHeader).toList();
            if (findHeader(headers, "measuretime", "测量时间", "检测时间", "日期") < 0) {
                throw new BusinessException("CSV 缺少“测量时间”列");
            }

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }
                totalRows++;
                if (totalRows > 200) {
                    throw new BusinessException("一次最多导入 200 条体检数据");
                }
                try {
                    BodyMetric metric = toMetric(headers, splitCsvLine(line));
                    createInTransaction(user, metric);
                    successCount++;
                } catch (BusinessException | IllegalArgumentException exception) {
                    addIssue(issues, rowNumber, exception.getMessage());
                }
            }
        } catch (IOException exception) {
            throw new BusinessException("读取 CSV 文件失败，请使用 UTF-8 编码后重试");
        }
        return new MetricImportResult(totalRows, successCount, totalRows - successCount, issues);
    }

    @Transactional
    public BodyMetric create(AppUser user, BodyMetric input) {
        input.setId(null);
        input.setUserId(user.getId());
        if (input.getMeasureTime() == null) {
            input.setMeasureTime(LocalDateTime.now());
        }
        if (input.getSource() == null) {
            input.setSource(DataSource.USER);
        }
        validate(input);
        if (input.getWeightKg() != null) {
            profileRepository.findByUserId(user.getId())
                    .map(HealthProfile::getHeightCm)
                    .filter(height -> height.compareTo(BigDecimal.valueOf(50)) >= 0
                            && height.compareTo(BigDecimal.valueOf(250)) <= 0)
                    .ifPresent(height -> input.setBmi(input.getWeightKg()
                            .divide(height.movePointLeft(2).pow(2), 4, java.math.RoundingMode.HALF_UP)
                            .setScale(1, java.math.RoundingMode.HALF_UP)));
        }
        validate(input);
        BodyMetric saved = metricRepository.save(input);
        evaluateAlerts(saved);
        return saved;
    }

    /**
     * 在独立事务中执行单行写入，确保指标与告警同成同败。
     * importCsv 通过本方法调用 create，避免同类内部调用导致 @Transactional 失效。
     * 测试环境下未注入事务管理器时直接调用 create。
     */
    private void createInTransaction(AppUser user, BodyMetric metric) {
        if (transactionTemplate == null) {
            create(user, metric);
            return;
        }
        transactionTemplate.executeWithoutResult(status -> create(user, metric));
    }

    private void validate(BodyMetric metric) {
        if (metric.getWeightKg() != null && (metric.getWeightKg().signum() <= 0 || metric.getWeightKg().compareTo(BigDecimal.valueOf(400)) > 0)) {
            throw new BusinessException("体重请填写大于0且不超过400kg的数值");
        }
        if (metric.getBmi() != null && (metric.getBmi().signum() <= 0 || metric.getBmi().compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new BusinessException("BMI请填写大于0且不超过100的数值");
        }
        if (metric.getHeartRate() != null && (metric.getHeartRate() < 20 || metric.getHeartRate() > 250)) {
            throw new BusinessException("心率请填写20至250次/分钟之间的数值");
        }
        if (metric.getSystolicPressure() != null && (metric.getSystolicPressure() < 50 || metric.getSystolicPressure() > 300)) {
            throw new BusinessException("收缩压请填写50至300mmHg之间的数值");
        }
        if (metric.getDiastolicPressure() != null && (metric.getDiastolicPressure() < 30 || metric.getDiastolicPressure() > 200)) {
            throw new BusinessException("舒张压请填写30至200mmHg之间的数值");
        }
        if (metric.getBodyFatRate() != null && (metric.getBodyFatRate().signum() < 0 || metric.getBodyFatRate().compareTo(BigDecimal.valueOf(70)) > 0)) {
            throw new BusinessException("体脂率请填写0至70%之间的数值");
        }
    }

    private void evaluateAlerts(BodyMetric metric) {
        Map<String, BigDecimal> values = new HashMap<>();
        values.put("BMI", metric.getBmi());
        values.put("HEART_RATE", metric.getHeartRate() == null ? null : BigDecimal.valueOf(metric.getHeartRate()));
        values.put("SYSTOLIC_PRESSURE", metric.getSystolicPressure() == null ? null : BigDecimal.valueOf(metric.getSystolicPressure()));
        values.put("DIASTOLIC_PRESSURE", metric.getDiastolicPressure() == null ? null : BigDecimal.valueOf(metric.getDiastolicPressure()));
        values.put("BODY_FAT_RATE", metric.getBodyFatRate());

        for (AlertRule rule : ruleRepository.findByEnabledTrue()) {
            BigDecimal value = values.get(rule.getMetricCode());
            if (value == null) {
                continue;
            }
            boolean lower = rule.getMinValue() != null && value.compareTo(rule.getMinValue()) < 0;
            boolean upper = rule.getMaxValue() != null && value.compareTo(rule.getMaxValue()) > 0;
            if (lower || upper) {
                if (alertRecordRepository.existsByUserIdAndMetricCodeAndLevelAndSourceMetricId(
                        metric.getUserId(), rule.getMetricCode(), rule.getLevel(), metric.getId())) {
                    continue;
                }
                AlertRecord record = new AlertRecord();
                record.setUserId(metric.getUserId());
                record.setMetricCode(rule.getMetricCode());
                record.setMetricName(rule.getMetricName());
                record.setMetricValue(value);
                record.setLevel(rule.getLevel());
                record.setMessage(rule.getMessage());
                record.setSourceMetricId(metric.getId());
                alertRecordRepository.save(record);
            }
        }
    }

    private BodyMetric toMetric(List<String> headers, List<String> values) {
        BodyMetric metric = new BodyMetric();
        metric.setSource(DataSource.CHECKUP);
        metric.setMeasureTime(parseMeasureTime(valueOf(headers, values, "measuretime", "测量时间", "检测时间", "日期")));
        metric.setWeightKg(parseDecimal(valueOf(headers, values, "weightkg", "体重", "体重kg"), "体重"));
        metric.setHeartRate(parseInteger(valueOf(headers, values, "heartrate", "心率"), "心率"));
        metric.setSystolicPressure(parseInteger(valueOf(headers, values, "systolicpressure", "收缩压"), "收缩压"));
        metric.setDiastolicPressure(parseInteger(valueOf(headers, values, "diastolicpressure", "舒张压"), "舒张压"));
        metric.setBodyFatRate(parseDecimal(valueOf(headers, values, "bodyfatrate", "体脂率"), "体脂率"));
        metric.setRemark(valueOf(headers, values, "remark", "备注"));
        return metric;
    }

    private LocalDateTime parseMeasureTime(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("测量时间不能为空");
        }
        String text = value.trim();
        for (DateTimeFormatter formatter : List.of(DateTimeFormatter.ISO_LOCAL_DATE_TIME,
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))) {
            try {
                return LocalDateTime.parse(text, formatter);
            } catch (DateTimeParseException ignored) {
                // 尝试下一个格式。
            }
        }
        try {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("测量时间格式应为 yyyy-MM-dd HH:mm 或 yyyy-MM-dd");
        }
    }

    private BigDecimal parseDecimal(String value, String fieldName) {
        if (value == null || value.isBlank()) return null;
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + "必须是数字");
        }
    }

    private Integer parseInteger(String value, String fieldName) {
        if (value == null || value.isBlank()) return null;
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + "必须是整数");
        }
    }

    private String valueOf(List<String> headers, List<String> values, String... candidates) {
        int index = findHeader(headers, candidates);
        return index >= 0 && index < values.size() ? values.get(index).trim() : null;
    }

    private int findHeader(List<String> headers, String... candidates) {
        return Arrays.stream(candidates).map(this::normalizeHeader).mapToInt(headers::indexOf).filter(index -> index >= 0).findFirst().orElse(-1);
    }

    private String normalizeHeader(String value) {
        return value == null ? "" : value.replace("\uFEFF", "").replaceAll("[\\s_\\-]", "").toLowerCase();
    }

    private List<String> splitCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (character == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (character == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        if (quoted) throw new IllegalArgumentException("CSV 引号未正确闭合");
        values.add(current.toString());
        return values;
    }

    private void addIssue(List<MetricImportIssue> issues, int rowNumber, String message) {
        if (issues.size() < 10) {
            issues.add(new MetricImportIssue(rowNumber, message == null ? "数据格式错误" : message));
        }
    }
}

