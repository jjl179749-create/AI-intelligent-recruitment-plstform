-- =============================================
-- 简历模块数据库脚本
-- 创建日期: 2026-04-16
-- 说明: 包含简历表、教育经历表、工作经历表、项目经历表、技能表、证书表
-- =============================================

-- 使用数据库
USE recsystem;

-- =============================================
-- 1. 简历表（resume）
-- =============================================
DROP TABLE IF EXISTS `resume`;
CREATE TABLE `resume` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '简历ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `name` VARCHAR(50) NOT NULL COMMENT '简历名称',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `gender` TINYINT DEFAULT NULL COMMENT '性别：0-未知，1-男，2-女',
  `age` INT DEFAULT NULL COMMENT '年龄',
  `birthday` DATE DEFAULT NULL COMMENT '出生日期',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '所在城市',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
  `work_years` INT DEFAULT 0 COMMENT '工作年限',
  `education_level` VARCHAR(20) DEFAULT NULL COMMENT '最高学历',
  `expected_salary_min` DECIMAL(10,2) DEFAULT NULL COMMENT '期望最低薪资',
  `expected_salary_max` DECIMAL(10,2) DEFAULT NULL COMMENT '期望最高薪资',
  `expected_city` VARCHAR(50) DEFAULT NULL COMMENT '期望工作城市',
  `expected_position` VARCHAR(100) DEFAULT NULL COMMENT '期望职位',
  `self_introduction` TEXT COMMENT '自我介绍',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '附件URL（上传的原始文件）',
  `template_id` INT DEFAULT 1 COMMENT '使用的模板ID',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认简历：0-否，1-是',
  `completeness_score` INT DEFAULT 0 COMMENT '完整度评分（0-100）',
  `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-已完成',
  `parsed_data` JSON DEFAULT NULL COMMENT 'AI解析后的结构化数据',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_default` (`is_default`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历表';

-- =============================================
-- 2. 教育经历表（resume_education）
-- 说明：存储某份简历中选择展示的教育经历
--       与用户模块的 education 表（履历库）不同
--       这里是为特定简历定制的教育经历展示
-- =============================================
DROP TABLE IF EXISTS `resume_education`;
CREATE TABLE `resume_education` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `school` VARCHAR(100) NOT NULL COMMENT '学校名称',
  `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
  `degree` VARCHAR(20) DEFAULT NULL COMMENT '学历：大专、本科、硕士、博士',
  `start_date` DATE DEFAULT NULL COMMENT '入学时间',
  `end_date` DATE DEFAULT NULL COMMENT '毕业时间',
  `gpa` VARCHAR(10) DEFAULT NULL COMMENT 'GPA',
  `description` TEXT COMMENT '描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历教育经历表';

-- =============================================
-- 3. 工作经历表（resume_work_experience）
-- 说明：存储某份简历中选择展示的工作经历
--       与用户模块的 work_experience 表（履历库）不同
--       这里是为特定简历定制的工作经历展示
-- =============================================
DROP TABLE IF EXISTS `resume_work_experience`;
CREATE TABLE `resume_work_experience` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `company` VARCHAR(100) NOT NULL COMMENT '公司名称',
  `position` VARCHAR(100) NOT NULL COMMENT '职位',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '部门',
  `start_date` DATE DEFAULT NULL COMMENT '开始时间',
  `end_date` DATE DEFAULT NULL COMMENT '结束时间（NULL表示至今）',
  `is_current` TINYINT DEFAULT 0 COMMENT '是否当前工作：0-否，1-是',
  `description` TEXT COMMENT '工作内容描述',
  `achievements` TEXT COMMENT '工作业绩',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历工作经历表';

-- =============================================
-- 4. 项目经历表（resume_project）
-- =============================================
DROP TABLE IF EXISTS `resume_project`;
CREATE TABLE `resume_project` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `project_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `role` VARCHAR(50) DEFAULT NULL COMMENT '担任角色',
  `start_date` DATE DEFAULT NULL COMMENT '开始时间',
  `end_date` DATE DEFAULT NULL COMMENT '结束时间',
  `tech_stack` VARCHAR(200) DEFAULT NULL COMMENT '技术栈',
  `description` TEXT COMMENT '项目描述',
  `responsibilities` TEXT COMMENT '个人职责',
  `achievements` TEXT COMMENT '项目成果',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历项目经历表';

-- =============================================
-- 5. 技能表（resume_skill）
-- =============================================
DROP TABLE IF EXISTS `resume_skill`;
CREATE TABLE `resume_skill` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `skill_name` VARCHAR(50) NOT NULL COMMENT '技能名称',
  `proficiency` TINYINT DEFAULT 1 COMMENT '熟练程度：1-了解，2-熟悉，3-精通',
  `category` VARCHAR(20) DEFAULT NULL COMMENT '技能分类：编程语言、框架、数据库、工具等',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_skill_name` (`skill_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历技能表';

-- =============================================
-- 6. 证书表（resume_certificate）
-- =============================================
DROP TABLE IF EXISTS `resume_certificate`;
CREATE TABLE `resume_certificate` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `certificate_name` VARCHAR(100) NOT NULL COMMENT '证书名称',
  `issuer` VARCHAR(100) DEFAULT NULL COMMENT '颁发机构',
  `issue_date` DATE DEFAULT NULL COMMENT '获得时间',
  `certificate_no` VARCHAR(50) DEFAULT NULL COMMENT '证书编号',
  `attachment_url` VARCHAR(500) DEFAULT NULL COMMENT '证书附件URL',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='简历证书表';

-- =============================================
-- 7. 添加外键约束（可选，根据业务需求决定）
-- =============================================
-- ALTER TABLE `resume_education` ADD CONSTRAINT `fk_edu_resume` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE;
-- ALTER TABLE `resume_work_experience` ADD CONSTRAINT `fk_work_resume` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE;
-- ALTER TABLE `resume_project` ADD CONSTRAINT `fk_proj_resume` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE;
-- ALTER TABLE `resume_skill` ADD CONSTRAINT `fk_skill_resume` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE;
-- ALTER TABLE `resume_certificate` ADD CONSTRAINT `fk_cert_resume` FOREIGN KEY (`resume_id`) REFERENCES `resume` (`id`) ON DELETE CASCADE;

-- =============================================
-- 完成提示
-- =============================================
SELECT '简历模块数据库创建成功！' AS message;
SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = 'recsystem' AND table_name LIKE 'resume%';
