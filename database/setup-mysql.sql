-- 在 MySQL Workbench 中以管理员账户执行本文件，完成本项目数据库及应用账户初始化。
CREATE DATABASE IF NOT EXISTS health_detection
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'health_user'@'localhost' IDENTIFIED BY 'health_pass';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, DROP
  ON health_detection.* TO 'health_user'@'localhost';
FLUSH PRIVILEGES;

-- 继续运行 database/schema.sql 和 database/seed.sql 以创建表及默认提醒规则。
