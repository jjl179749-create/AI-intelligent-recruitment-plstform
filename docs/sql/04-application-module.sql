-- =============================================
-- 投递模块数据库脚本
-- 创建日期: 2026-04-16
-- 说明: 创建投递记录表、状态流转日志表、面试安排表
-- =============================================

-- 使用数据库
USE recsystem;

-- =============================================
-- 1. 投递记录表（application）
-- =============================================
DROP TABLE IF EXISTS `application`;
CREATE TABLE `application` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '投递ID',
  `job_id` BIGINT NOT NULL COMMENT '岗位ID',
  `user_id` BIGINT NOT NULL COMMENT '求职者ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `company_id` BIGINT NOT NULL COMMENT '企业档案ID（关联enterprise_profile.id；冗余自job.company_id，用于快速查询和岗位删除后保留企业信息）',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-已投递，2-已查看，3-待面试，4-面试中，5-已通过，6-已拒绝，7-已撤回',
  `cover_letter` TEXT COMMENT '求职信',
  `hr_remark` TEXT COMMENT 'HR备注',
  `interview_time` DATETIME DEFAULT NULL COMMENT '最近一次面试时间（冗余字段，用于快速展示；详细安排见interview_schedule表）',
  `interview_location` VARCHAR(255) DEFAULT NULL COMMENT '最近一次面试地点（冗余字段）',
  `interview_form` VARCHAR(20) DEFAULT NULL COMMENT '最近一次面试形式：现场、视频、电话（冗余字段）',
  `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
  `match_score` DECIMAL(5,2) DEFAULT NULL COMMENT '匹配度分数（0-100）',
  `applied_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
  `viewed_at` DATETIME DEFAULT NULL COMMENT '查看时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_job` (`user_id`, `job_id`),
  KEY `idx_job_id` (`job_id`),
  KEY `idx_company_id` (`company_id`),
  KEY `idx_status` (`status`),
  KEY `idx_applied_at` (`applied_at`),
  CONSTRAINT `fk_application_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_application_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_application_resume` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_application_company` FOREIGN KEY (`company_id`) REFERENCES `enterprise_profile` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投递记录表';

-- =============================================
-- 2. 投递状态流转日志表（application_status_log）
-- =============================================
DROP TABLE IF EXISTS `application_status_log`;
CREATE TABLE `application_status_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` BIGINT NOT NULL COMMENT '投递ID',
  `old_status` TINYINT DEFAULT NULL COMMENT '原状态',
  `new_status` TINYINT NOT NULL COMMENT '新状态',
  `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `operator_type` TINYINT DEFAULT NULL COMMENT '操作人类型：1-求职者，2-HR',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_created_at` (`created_at`),
  CONSTRAINT `fk_status_log_application` FOREIGN KEY (`application_id`) REFERENCES `application` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='投递状态流转日志表';

-- =============================================
-- 3. 面试安排表（interview_schedule）- 二期功能
-- =============================================
DROP TABLE IF EXISTS `interview_schedule`;
CREATE TABLE `interview_schedule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` BIGINT NOT NULL COMMENT '投递ID',
  `interview_time` DATETIME NOT NULL COMMENT '面试时间',
  `duration` INT DEFAULT 60 COMMENT '预计时长（分钟）',
  `location` VARCHAR(255) DEFAULT NULL COMMENT '面试地点',
  `form` VARCHAR(20) NOT NULL COMMENT '面试形式：现场、视频、电话',
  `meeting_link` VARCHAR(500) DEFAULT NULL COMMENT '视频会议链接',
  `interviewer` VARCHAR(50) DEFAULT NULL COMMENT '面试官',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `remark` TEXT COMMENT '备注说明',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1-待确认，2-已确认，3-已完成，4-已取消',
  `created_by` BIGINT NOT NULL COMMENT '创建人ID',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_application_id` (`application_id`),
  KEY `idx_interview_time` (`interview_time`),
  CONSTRAINT `fk_interview_application` FOREIGN KEY (`application_id`) REFERENCES `application` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试安排表';

-- =============================================
-- 验证表创建
-- =============================================
SHOW TABLES LIKE 'application%';
SHOW TABLES LIKE 'interview%';

-- 查看表结构
DESC application;
DESC application_status_log;
DESC interview_schedule;
