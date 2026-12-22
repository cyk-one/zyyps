CREATE DATABASE IF NOT EXISTS health_detection
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE health_detection;

CREATE TABLE IF NOT EXISTS app_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(120) NOT NULL,
  real_name VARCHAR(64),
  phone VARCHAR(32),
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS health_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  gender VARCHAR(16),
  birth_date DATE,
  height_cm DECIMAL(6,2),
  initial_weight_kg DECIMAL(6,2),
  medical_note VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_health_profile_user (user_id),
  CONSTRAINT fk_health_profile_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exercise_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  record_date DATE NOT NULL,
  exercise_type VARCHAR(64) NOT NULL,
  source VARCHAR(20) NOT NULL DEFAULT 'USER',
  steps INT DEFAULT 0,
  duration_minutes INT DEFAULT 0,
  calories DECIMAL(8,2) DEFAULT 0,
  remark VARCHAR(300),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_exercise_user_date (user_id, record_date),
  CONSTRAINT fk_exercise_record_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT,
  CONSTRAINT chk_exercise_record_source CHECK (source IN ('USER', 'DEVICE', 'CHECKUP'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS body_metric (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  measure_time DATETIME NOT NULL,
  source VARCHAR(20) NOT NULL DEFAULT 'USER',
  weight_kg DECIMAL(6,2),
  bmi DECIMAL(5,2),
  heart_rate INT,
  systolic_pressure INT,
  diastolic_pressure INT,
  body_fat_rate DECIMAL(5,2),
  remark VARCHAR(300),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_metric_user_time (user_id, measure_time),
  CONSTRAINT fk_body_metric_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT,
  CONSTRAINT chk_body_metric_source CHECK (source IN ('USER', 'DEVICE', 'CHECKUP'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS exercise_plan (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(1000),
  target_type VARCHAR(64),
  target_value DECIMAL(10,2),
  start_date DATE,
  end_date DATE,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_by_user_id BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_exercise_plan_status_start (status, start_date),
  KEY idx_exercise_plan_creator (created_by_user_id),
  CONSTRAINT fk_exercise_plan_creator FOREIGN KEY (created_by_user_id) REFERENCES app_user (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS plan_execution (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  plan_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  execution_date DATE NOT NULL,
  completed TINYINT(1) NOT NULL DEFAULT 0,
  feedback VARCHAR(500),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_plan_execution_user_date (user_id, execution_date),
  KEY idx_plan_execution_user_completed_date (user_id, completed, execution_date),
  KEY idx_plan_execution_plan (plan_id),
  CONSTRAINT fk_plan_execution_plan FOREIGN KEY (plan_id) REFERENCES exercise_plan (id) ON DELETE RESTRICT,
  CONSTRAINT fk_plan_execution_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS alert_rule (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  metric_code VARCHAR(64) NOT NULL,
  metric_name VARCHAR(64) NOT NULL,
  min_value DECIMAL(10,2),
  max_value DECIMAL(10,2),
  level VARCHAR(20) NOT NULL DEFAULT 'WARNING',
  message VARCHAR(300) NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  UNIQUE KEY uk_alert_rule_metric_level (metric_code, level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS alert_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  metric_code VARCHAR(64) NOT NULL,
  metric_name VARCHAR(64) NOT NULL,
  metric_value DECIMAL(10,2),
  level VARCHAR(20) NOT NULL,
  message VARCHAR(300) NOT NULL,
  source_metric_id BIGINT,
  read_status TINYINT(1) NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_alert_user_created (user_id, created_at),
  KEY idx_alert_user_read_created (user_id, read_status, created_at),
  KEY idx_alert_record_metric (source_metric_id),
  CONSTRAINT fk_alert_record_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE RESTRICT,
  CONSTRAINT fk_alert_record_metric FOREIGN KEY (source_metric_id) REFERENCES body_metric (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

