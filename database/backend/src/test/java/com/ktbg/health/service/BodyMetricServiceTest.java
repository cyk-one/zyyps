package com.ktbg.health.service;

import com.ktbg.health.exception.BusinessException;
import com.ktbg.health.model.entity.AlertRecord;
import com.ktbg.health.model.entity.AlertRule;
import com.ktbg.health.model.entity.AppUser;
import com.ktbg.health.model.entity.BodyMetric;
import com.ktbg.health.model.entity.HealthProfile;
import com.ktbg.health.model.enums.AlertLevel;
import com.ktbg.health.model.enums.DataSource;
import com.ktbg.health.repository.AlertRecordRepository;
import com.ktbg.health.repository.AlertRuleRepository;
import com.ktbg.health.repository.BodyMetricRepository;
import com.ktbg.health.repository.HealthProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BodyMetricServiceTest {

    private BodyMetricRepository metricRepository;
    private AlertRuleRepository ruleRepository;
    private AlertRecordRepository alertRecordRepository;
    private HealthProfileRepository profileRepository;
    private BodyMetricService service;

    @BeforeEach
    void setUp() {
        metricRepository = mock(BodyMetricRepository.class);
        ruleRepository = mock(AlertRuleRepository.class);
        alertRecordRepository = mock(AlertRecordRepository.class);
        profileRepository = mock(HealthProfileRepository.class);
        service = new BodyMetricService(metricRepository, ruleRepository, alertRecordRepository, profileRepository);
        when(metricRepository.save(any(BodyMetric.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(ruleRepository.findByEnabledTrue()).thenReturn(java.util.List.of());
    }

    @Test
    void calculatesBmiFromProfileHeightAndWeight() {
        AppUser user = new AppUser();
        user.setId(1L);
        HealthProfile profile = new HealthProfile();
        profile.setHeightCm(new BigDecimal("170"));
        when(profileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));

        BodyMetric input = new BodyMetric();
        input.setWeightKg(new BigDecimal("70"));

        BodyMetric saved = service.create(user, input);

        assertEquals(new BigDecimal("24.2"), saved.getBmi());
        verify(metricRepository).save(input);
    }

    @Test
    void rejectsImplausibleHeartRateBeforeSaving() {
        AppUser user = new AppUser();
        user.setId(1L);
        BodyMetric input = new BodyMetric();
        input.setHeartRate(5);

        assertThrows(BusinessException.class, () -> service.create(user, input));
        verify(metricRepository, never()).save(any(BodyMetric.class));
    }

    @Test
    void importsCsvRowsForCurrentUserAndCalculatesBmi() {
        AppUser user = new AppUser();
        user.setId(1L);
        HealthProfile profile = new HealthProfile();
        profile.setHeightCm(new BigDecimal("170"));
        when(profileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));
        MockMultipartFile file = new MockMultipartFile("file", "checkup.csv", "text/csv",
                "测量时间,体重,心率,收缩压,舒张压\n2026-12-18 09:30,70,76,120,80".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        var result = service.importCsv(user, file);

        assertEquals(1, result.totalRows());
        assertEquals(1, result.successCount());
        assertEquals(0, result.failedCount());
        verify(metricRepository).save(any(BodyMetric.class));
    }

    @Test
    void skipsInvalidCsvRowButKeepsValidRows() {
        AppUser user = new AppUser();
        user.setId(1L);
        MockMultipartFile file = new MockMultipartFile("file", "checkup.csv", "text/csv",
                ("测量时间,心率\n2026-12-18 09:30,76\n2026-12-18 10:30,abc")
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8));

        var result = service.importCsv(user, file);

        assertEquals(2, result.totalRows());
        assertEquals(1, result.successCount());
        assertEquals(1, result.failedCount());
        verify(metricRepository, org.mockito.Mockito.times(1)).save(any(BodyMetric.class));
    }

    @Test
    void defaultsSourceToUserWhenCreatingMetric() {
        AppUser user = new AppUser();
        user.setId(1L);
        BodyMetric input = new BodyMetric();

        BodyMetric saved = service.create(user, input);

        assertEquals(DataSource.USER, saved.getSource());
    }

    @Test
    void marksCsvImportAsCheckupSource() {
        AppUser user = new AppUser();
        user.setId(1L);
        MockMultipartFile file = new MockMultipartFile("file", "checkup.csv", "text/csv",
                "测量时间,体重\n2026-12-18 09:30,70".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        service.importCsv(user, file);

        ArgumentCaptor<BodyMetric> captor = ArgumentCaptor.forClass(BodyMetric.class);
        verify(metricRepository).save(captor.capture());
        assertEquals(DataSource.CHECKUP, captor.getValue().getSource());
    }

    @Test
    void doesNotCreateDuplicateAlertForSameMetricAndRule() {
        AppUser user = new AppUser();
        user.setId(1L);
        AlertRule rule = new AlertRule();
        rule.setMetricCode("HEART_RATE");
        rule.setMetricName("心率");
        rule.setMinValue(BigDecimal.valueOf(60));
        rule.setMaxValue(BigDecimal.valueOf(100));
        rule.setLevel(AlertLevel.WARNING);
        when(ruleRepository.findByEnabledTrue()).thenReturn(java.util.List.of(rule));
        when(alertRecordRepository.existsByUserIdAndMetricCodeAndLevelAndSourceMetricId(
                1L, "HEART_RATE", AlertLevel.WARNING, null)).thenReturn(true);

        BodyMetric input = new BodyMetric();
        input.setHeartRate(120);
        service.create(user, input);

        verify(alertRecordRepository, never()).save(any(AlertRecord.class));
    }

    @Test
    void createsAlertsForEachLevelOfSameMetric() {
        AppUser user = new AppUser();
        user.setId(1L);
        AlertRule warning = rule("HEART_RATE", BigDecimal.valueOf(60), BigDecimal.valueOf(100), AlertLevel.WARNING);
        AlertRule danger = rule("HEART_RATE", BigDecimal.valueOf(50), BigDecimal.valueOf(120), AlertLevel.DANGER);
        when(ruleRepository.findByEnabledTrue()).thenReturn(java.util.List.of(warning, danger));

        BodyMetric input = new BodyMetric();
        input.setHeartRate(125);
        service.create(user, input);

        ArgumentCaptor<AlertRecord> captor = ArgumentCaptor.forClass(AlertRecord.class);
        verify(alertRecordRepository, org.mockito.Mockito.times(2)).save(captor.capture());
        java.util.Set<AlertLevel> levels = captor.getAllValues().stream()
                .map(AlertRecord::getLevel).collect(java.util.stream.Collectors.toSet());
        assertEquals(java.util.Set.of(AlertLevel.WARNING, AlertLevel.DANGER), levels);
    }

    @Test
    void bmiUpperBound239TriggersAt240Only() {
        AppUser user = new AppUser();
        user.setId(1L);
        HealthProfile profile = new HealthProfile();
        profile.setHeightCm(new BigDecimal("175"));
        when(profileRepository.findByUserId(1L)).thenReturn(Optional.of(profile));
        when(ruleRepository.findByEnabledTrue()).thenReturn(
                java.util.List.of(rule("BMI", new BigDecimal("18.5"), new BigDecimal("23.9"), AlertLevel.WARNING)));

        BodyMetric normal = new BodyMetric();
        normal.setWeightKg(new BigDecimal("73.2"));
        service.create(user, normal);
        verify(alertRecordRepository, never()).save(any(AlertRecord.class));

        BodyMetric high = new BodyMetric();
        high.setWeightKg(new BigDecimal("73.5"));
        service.create(user, high);

        ArgumentCaptor<AlertRecord> captor = ArgumentCaptor.forClass(AlertRecord.class);
        verify(alertRecordRepository).save(captor.capture());
        assertEquals(new BigDecimal("24.0"), captor.getValue().getMetricValue());
        assertEquals(AlertLevel.WARNING, captor.getValue().getLevel());
    }

    private AlertRule rule(String code, BigDecimal min, BigDecimal max, AlertLevel level) {
        AlertRule rule = new AlertRule();
        rule.setMetricCode(code);
        rule.setMetricName(code);
        rule.setMinValue(min);
        rule.setMaxValue(max);
        rule.setLevel(level);
        return rule;
    }
}
