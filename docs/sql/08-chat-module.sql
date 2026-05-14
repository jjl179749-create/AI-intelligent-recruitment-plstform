-- =============================================
-- 实时聊天模块 - 数据库初始化脚本
-- 创建日期: 2026-04-17
-- 说明: 创建聊天会话表和聊天消息表
-- =============================================

-- 1. 聊天会话表（chat_session）
CREATE TABLE IF NOT EXISTS `chat_session` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` VARCHAR(64) NOT NULL COMMENT '会话标识（UUID）',
  `job_seeker_id` BIGINT NOT NULL COMMENT '求职者ID',
  `hr_id` BIGINT NOT NULL COMMENT 'HR ID',
  `job_id` BIGINT DEFAULT NULL COMMENT '关联岗位ID',
  `application_id` BIGINT DEFAULT NULL COMMENT '关联投递ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-进行中，2-已结束',
  `last_message` VARCHAR(500) DEFAULT NULL COMMENT '最后一条消息内容',
  `last_message_time` DATETIME DEFAULT NULL COMMENT '最后消息时间',
  `seeker_unread_count` INT NOT NULL DEFAULT 0 COMMENT '求职者未读数',
  `hr_unread_count` INT NOT NULL DEFAULT 0 COMMENT 'HR未读数',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_id` (`session_id`),
  UNIQUE KEY `uk_user_job` (`job_seeker_id`, `hr_id`, `job_id`),
  KEY `idx_hr_id` (`hr_id`),
  KEY `idx_job_seeker_id` (`job_seeker_id`),
  KEY `idx_last_message_time` (`last_message_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天会话表';

-- 2. 聊天消息表（chat_message）
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` VARCHAR(64) NOT NULL COMMENT '会话ID',
  `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
  `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
  `message_type` VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT '消息类型：TEXT-文本，IMAGE-图片，FILE-文件，SYSTEM-系统消息',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件URL（图片/文件消息）',
  `file_name` VARCHAR(255) DEFAULT NULL COMMENT '文件名',
  `file_size` BIGINT DEFAULT NULL COMMENT '文件大小（字节）',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-已发送，2-已送达，3-已读',
  `is_recalled` TINYINT NOT NULL DEFAULT 0 COMMENT '是否撤回：0-否，1-是',
  `recalled_at` DATETIME DEFAULT NULL COMMENT '撤回时间',
  `sent_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `delivered_at` DATETIME DEFAULT NULL COMMENT '送达时间',
  `read_at` DATETIME DEFAULT NULL COMMENT '阅读时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_session_id` (`session_id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_receiver_id` (`receiver_id`),
  KEY `idx_sent_at` (`sent_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';

-- 验证表创建
SHOW TABLES LIKE 'chat_%';
