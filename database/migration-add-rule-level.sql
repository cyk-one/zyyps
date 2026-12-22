-- 已有数据库将 alert_rule 的单列唯一约束升级为 (metric_code, level) 联合唯一，
-- 并把 BMI 的 WARNING 规则上限从 24.00 调整为 23.90。
-- 新建数据库直接执行 schema.sql 与 seed.sql 即可，无需执行本文件。
USE health_detection;

ALTER TABLE alert_rule
  DROP INDEX uk_alert_rule_metric_code,
  ADD CONSTRAINT uk_alert_rule_metric_level UNIQUE KEY (metric_code, level);

UPDATE alert_rule
SET max_value = 23.90
WHERE metric_code = 'BMI' AND level = 'WARNING' AND max_value = 24.00;

-- 迁移后自检：第一条应返回 1 行（uk_alert_rule_metric_level 含 metric_code、level 两列），
-- 第二条应返回空集（联合唯一无重复），第三条应返回 max_value = 23.90。
-- SELECT INDEX_NAME, COLUMN_NAME, SEQ_IN_INDEX FROM information_schema.STATISTICS
--   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'alert_rule' AND INDEX_NAME = 'uk_alert_rule_metric_level';
-- SELECT metric_code, level, COUNT(*) FROM alert_rule GROUP BY metric_code, level HAVING COUNT(*) > 1;
-- SELECT metric_code, level, min_value, max_value FROM alert_rule WHERE metric_code = 'BMI';
