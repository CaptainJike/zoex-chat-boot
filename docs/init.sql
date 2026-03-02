-- ========================================
-- AI Chat Mini Program - Init SQL (MySQL 8+)
-- Charset: utf8mb4
-- ========================================

CREATE DATABASE IF NOT EXISTS ai_chat_app DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_chat_app;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(64) UNIQUE,
  `mobile` VARCHAR(20) UNIQUE,
  `email` VARCHAR(128) UNIQUE,
  `nickname` VARCHAR(64),
  `avatar` VARCHAR(255),
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 用户认证信息
CREATE TABLE IF NOT EXISTS `user_auth` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `auth_type` VARCHAR(32) NOT NULL COMMENT 'PASSWORD/WECHAT/SMS',
  `identifier` VARCHAR(128) NOT NULL COMMENT '账号/手机号/openid',
  `credential` VARCHAR(255) NULL COMMENT '密码hash或token',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_auth_type_identifier` (`auth_type`, `identifier`),
  KEY `idx_user_id` (`user_id`)
);

-- 会话表
CREATE TABLE IF NOT EXISTS `chat_session` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `title` VARCHAR(255),
  `model_code` VARCHAR(64) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0删除',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY `idx_user_id` (`user_id`)
);

-- 消息表
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `session_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `role` VARCHAR(16) NOT NULL COMMENT 'user/assistant/system',
  `content` LONGTEXT NOT NULL,
  `prompt_tokens` INT NOT NULL DEFAULT 0,
  `completion_tokens` INT NOT NULL DEFAULT 0,
  `total_tokens` INT NOT NULL DEFAULT 0,
  `latency_ms` INT NOT NULL DEFAULT 0,
  `model_code` VARCHAR(64),
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY `idx_session_id` (`session_id`),
  KEY `idx_user_id` (`user_id`)
);

-- 模型配置
CREATE TABLE IF NOT EXISTS `model_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `model_code` VARCHAR(64) NOT NULL UNIQUE,
  `provider` VARCHAR(32) NOT NULL COMMENT 'DEEPSEEK/OPENAI',
  `model_name` VARCHAR(128) NOT NULL,
  `enabled` TINYINT NOT NULL DEFAULT 1,
  `price_per_1k` DECIMAL(10,4) NOT NULL DEFAULT 0 COMMENT '每1k token成本',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 用户token账户（按天）
CREATE TABLE IF NOT EXISTS `token_account` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `biz_date` DATE NOT NULL,
  `level_code` VARCHAR(32) NOT NULL COMMENT 'FREE/VIP_MONTH/VIP_QUARTER/VIP_YEAR',
  `daily_limit` INT NOT NULL DEFAULT 0,
  `used_tokens` INT NOT NULL DEFAULT 0,
  `remain_tokens` INT NOT NULL DEFAULT 0,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_user_date` (`user_id`, `biz_date`)
);

-- token消耗流水
CREATE TABLE IF NOT EXISTS `token_consumption_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `session_id` BIGINT,
  `message_id` BIGINT,
  `model_code` VARCHAR(64),
  `tokens` INT NOT NULL,
  `cost_amount` DECIMAL(10,4) NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
);

-- 订阅套餐
CREATE TABLE IF NOT EXISTS `subscription_plan` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `plan_code` VARCHAR(32) NOT NULL UNIQUE COMMENT 'VIP_MONTH/VIP_QUARTER/VIP_YEAR',
  `plan_name` VARCHAR(64) NOT NULL,
  `price_fen` INT NOT NULL,
  `token_limit` INT NOT NULL DEFAULT 0,
  `valid_days` INT NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 1,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 订阅订单
CREATE TABLE IF NOT EXISTS `subscription_order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL UNIQUE,
  `user_id` BIGINT NOT NULL,
  `plan_code` VARCHAR(32) NOT NULL,
  `amount_fen` INT NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'INIT' COMMENT 'INIT/PAID/CLOSED/REFUNDED',
  `paid_at` DATETIME NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY `idx_user_id` (`user_id`)
);

-- 支付订单
CREATE TABLE IF NOT EXISTS `payment_order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL UNIQUE,
  `biz_order_no` VARCHAR(64) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `channel` VARCHAR(32) NOT NULL DEFAULT 'WECHAT',
  `amount_fen` INT NOT NULL,
  `status` VARCHAR(16) NOT NULL DEFAULT 'INIT' COMMENT 'INIT/SUCCESS/FAIL/CLOSED',
  `transaction_id` VARCHAR(128),
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 支付回调日志
CREATE TABLE IF NOT EXISTS `payment_callback_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_no` VARCHAR(64) NOT NULL,
  `raw_body` JSON,
  `verify_result` TINYINT NOT NULL DEFAULT 0,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY `idx_order_no` (`order_no`)
);

-- 短信验证码日志
CREATE TABLE IF NOT EXISTS `sms_code_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `mobile` VARCHAR(20) NOT NULL,
  `scene` VARCHAR(32) NOT NULL,
  `code` VARCHAR(10) NOT NULL,
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2失效',
  `expired_at` DATETIME NOT NULL,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY `idx_mobile_scene` (`mobile`, `scene`)
);

-- 审计日志
CREATE TABLE IF NOT EXISTS `operation_audit_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT,
  `op_type` VARCHAR(64),
  `op_desc` VARCHAR(255),
  `ip` VARCHAR(64),
  `user_agent` VARCHAR(255),
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY `idx_user_id` (`user_id`)
);

-- 初始化套餐数据
INSERT INTO `subscription_plan` (`plan_code`,`plan_name`,`price_fen`,`token_limit`,`valid_days`,`status`) VALUES
('VIP_MONTH','VIP月卡',1990,2000000,30,1),
('VIP_QUARTER','VIP季卡',4990,7000000,90,1),
('VIP_YEAR','VIP年卡',15990,30000000,365,1)
ON DUPLICATE KEY UPDATE
`plan_name`=VALUES(`plan_name`),
`price_fen`=VALUES(`price_fen`),
`token_limit`=VALUES(`token_limit`),
`valid_days`=VALUES(`valid_days`),
`status`=VALUES(`status`);