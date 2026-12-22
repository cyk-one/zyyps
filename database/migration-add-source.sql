-- 已有数据库增加数据来源字段的迁移脚本。
-- 新建数据库直接执行 schema.sql 即可，无需执行本文件。
-- 已有历史记录无法回溯来源，统一按默认值 USER（用户录入）标注。
USE health_detection;

ALTER TABLE body_metric
  ADD COLUMN source VARCHAR(20) NOT NULL DEFAULT 'USER',
  ADD CONSTRAINT chk_body_metric_source CHECK (source IN ('USER', 'DEVICE', 'CHECKUP'));

ALTER TABLE exercise_record
  ADD COLUMN source VARCHAR(20) NOT NULL DEFAULT 'USER',
  ADD CONSTRAINT chk_exercise_record_source CHECK (source IN ('USER', 'DEVICE', 'CHECKUP'));
