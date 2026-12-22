-- 已有数据库从「逻辑关联」升级到「物理外键」的迁移脚本。
-- 新建数据库直接执行 schema.sql 即可，无需执行本文件。
-- 执行前先确认没有孤立记录（见文末检查语句），否则 ADD CONSTRAINT 会失败。
USE health_detection;

ALTER TABLE health_profile
  ADD CONSTRAINT fk_health_profile_user
  FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT;

ALTER TABLE exercise_record
  ADD CONSTRAINT fk_exercise_record_user
  FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT;

ALTER TABLE body_metric
  ADD CONSTRAINT fk_body_metric_user
  FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT;

ALTER TABLE exercise_plan
  ADD KEY idx_exercise_plan_creator (created_by_user_id),
  ADD CONSTRAINT fk_exercise_plan_creator
  FOREIGN KEY (created_by_user_id) REFERENCES app_user (id) ON DELETE SET NULL;

ALTER TABLE plan_execution
  ADD KEY idx_plan_execution_plan (plan_id),
  ADD CONSTRAINT fk_plan_execution_plan
  FOREIGN KEY (plan_id) REFERENCES exercise_plan (id) ON DELETE RESTRICT,
  ADD CONSTRAINT fk_plan_execution_user
  FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT;

ALTER TABLE alert_record
  ADD KEY idx_alert_record_metric (source_metric_id),
  ADD CONSTRAINT fk_alert_record_user
  FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT,
  ADD CONSTRAINT fk_alert_record_metric
  FOREIGN KEY (source_metric_id) REFERENCES body_metric (id) ON DELETE SET NULL;

-- 迁移前的数据自检：以下五条查询均应返回 0 行。
-- SELECT * FROM health_profile p LEFT JOIN app_user u ON p.user_id = u.id WHERE u.id IS NULL;
-- SELECT * FROM exercise_record r LEFT JOIN app_user u ON r.user_id = u.id WHERE u.id IS NULL;
-- SELECT * FROM body_metric m LEFT JOIN app_user u ON m.user_id = u.id WHERE u.id IS NULL;
-- SELECT * FROM plan_execution e LEFT JOIN exercise_plan p ON e.plan_id = p.id WHERE p.id IS NULL;
-- SELECT * FROM alert_record a LEFT JOIN body_metric m ON a.source_metric_id = m.id WHERE a.source_metric_id IS NOT NULL AND m.id IS NULL;
