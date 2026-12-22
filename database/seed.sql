INSERT INTO alert_rule(metric_code, metric_name, min_value, max_value, level, message, enabled)
SELECT 'BMI', 'BMI', 18.5, 23.9, 'WARNING', 'BMI指标超出参考范围，请结合体检建议关注体重管理。', 1
WHERE NOT EXISTS (SELECT 1 FROM alert_rule WHERE metric_code = 'BMI' AND level = 'WARNING');

INSERT INTO alert_rule(metric_code, metric_name, min_value, max_value, level, message, enabled)
SELECT 'HEART_RATE', '心率', 60, 100, 'WARNING', '心率指标超出参考范围，请注意休息并持续观察。', 1
WHERE NOT EXISTS (SELECT 1 FROM alert_rule WHERE metric_code = 'HEART_RATE' AND level = 'WARNING');

INSERT INTO alert_rule(metric_code, metric_name, min_value, max_value, level, message, enabled)
SELECT 'SYSTOLIC_PRESSURE', '收缩压', 90, 140, 'WARNING', '收缩压指标超出参考范围，请关注血压变化。', 1
WHERE NOT EXISTS (SELECT 1 FROM alert_rule WHERE metric_code = 'SYSTOLIC_PRESSURE' AND level = 'WARNING');

INSERT INTO alert_rule(metric_code, metric_name, min_value, max_value, level, message, enabled)
SELECT 'DIASTOLIC_PRESSURE', '舒张压', 60, 90, 'WARNING', '舒张压指标超出参考范围，请关注血压变化。', 1
WHERE NOT EXISTS (SELECT 1 FROM alert_rule WHERE metric_code = 'DIASTOLIC_PRESSURE' AND level = 'WARNING');

INSERT INTO alert_rule(metric_code, metric_name, min_value, max_value, level, message, enabled)
SELECT 'BODY_FAT_RATE', '体脂率', 5, 30, 'WARNING', '体脂率指标超出参考范围，请关注身体成分变化。', 1
WHERE NOT EXISTS (SELECT 1 FROM alert_rule WHERE metric_code = 'BODY_FAT_RATE' AND level = 'WARNING');

