-- ============================================
-- AI招聘系统 - 用户模块数据库设计
-- 创建日期: 2026-04-15
-- 数据库版本: MySQL 8.0+
-- 字符集: utf8mb4
-- ============================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `recsystem` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `recsystem`;

-- ============================================
-- 1. 用户表（user）
-- 说明：管理系统中的两类用户角色：求职者和企业HR
-- ============================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名（手机号或邮箱）',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
  `user_type` TINYINT NOT NULL COMMENT '用户类型：1-求职者，2-企业HR',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常，2-待审核',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
  `login_fail_count` INT DEFAULT 0 COMMENT '登录失败次数',
  `locked_until` DATETIME DEFAULT NULL COMMENT '锁定截止时间',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_phone` (`phone`),
  KEY `idx_email` (`email`),
  KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 求职者档案表（job_seeker_profile）
-- 说明：存储求职者的详细个人信息和求职意向
-- ============================================
DROP TABLE IF EXISTS `job_seeker_profile`;
CREATE TABLE `job_seeker_profile` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `gender` TINYINT DEFAULT NULL COMMENT '性别：0-未知，1-男，2-女',
  `age` INT DEFAULT NULL COMMENT '年龄',
  `birthday` DATE DEFAULT NULL COMMENT '出生日期',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '所在城市',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
  `expected_salary_min` DECIMAL(10,2) DEFAULT NULL COMMENT '期望最低薪资',
  `expected_salary_max` DECIMAL(10,2) DEFAULT NULL COMMENT '期望最高薪资',
  `expected_city` VARCHAR(50) DEFAULT NULL COMMENT '期望工作城市',
  `expected_position` VARCHAR(100) DEFAULT NULL COMMENT '期望职位',
  `work_years` INT DEFAULT 0 COMMENT '工作年限',
  `education_level` VARCHAR(20) DEFAULT NULL COMMENT '最高学历',
  `self_introduction` TEXT COMMENT '自我介绍',
  `is_complete` TINYINT DEFAULT 0 COMMENT '资料完整度：0-不完整，1-完整',
  `completeness_score` INT DEFAULT 0 COMMENT '完整度评分（0-100）',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_city` (`city`),
  KEY `idx_education` (`education_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职者档案表';

-- ============================================
-- 3. 教育经历表（education）
-- 说明：存储用户的完整学历和教育背景信息（履历库）
--       用户可以在个人中心维护所有教育经历
--       创建简历时从中选择要展示的经历
-- ============================================
DROP TABLE IF EXISTS `education`;
CREATE TABLE `education` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `school` VARCHAR(100) NOT NULL COMMENT '学校名称',
  `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
  `degree` VARCHAR(20) DEFAULT NULL COMMENT '学历：本科、硕士、博士等',
  `start_date` DATE NOT NULL COMMENT '入学时间',
  `end_date` DATE DEFAULT NULL COMMENT '毕业时间',
  `gpa` VARCHAR(10) DEFAULT NULL COMMENT 'GPA',
  `description` TEXT COMMENT '描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教育经历表';

-- ============================================
-- 4. 工作经历表（work_experience）
-- 说明：存储用户的完整工作履历和职业经验（履历库）
--       用户可以在个人中心维护所有工作经历
--       创建简历时从中选择要展示的经历
-- ============================================
DROP TABLE IF EXISTS `work_experience`;
CREATE TABLE `work_experience` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `company` VARCHAR(100) NOT NULL COMMENT '公司名称',
  `position` VARCHAR(100) NOT NULL COMMENT '职位',
  `department` VARCHAR(100) DEFAULT NULL COMMENT '部门',
  `start_date` DATE NOT NULL COMMENT '开始时间',
  `end_date` DATE DEFAULT NULL COMMENT '结束时间（NULL表示至今）',
  `is_current` TINYINT DEFAULT 0 COMMENT '是否当前工作：0-否，1-是',
  `description` TEXT COMMENT '工作内容描述',
  `achievements` TEXT COMMENT '工作业绩',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作经历表';

-- ============================================
-- 5. 企业档案表（enterprise_profile）
-- 说明：存储企业HR所属公司的详细信息
-- ============================================
DROP TABLE IF EXISTS `enterprise_profile`;
CREATE TABLE `enterprise_profile` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `company_name` VARCHAR(100) NOT NULL COMMENT '企业名称',
  `company_size` VARCHAR(20) DEFAULT NULL COMMENT '公司规模：0-20人、20-99人、100-499人、500-999人、1000人以上',
  `industry` VARCHAR(50) DEFAULT NULL COMMENT '所属行业',
  `company_intro` TEXT COMMENT '企业简介',
  `website` VARCHAR(255) DEFAULT NULL COMMENT '公司网站',
  `address` VARCHAR(255) DEFAULT NULL COMMENT '公司地址',
  `hr_name` VARCHAR(50) DEFAULT NULL COMMENT 'HR姓名',
  `hr_position` VARCHAR(50) DEFAULT NULL COMMENT 'HR职位',
  `certification_status` TINYINT DEFAULT 0 COMMENT '认证状态：0-未认证，1-认证中，2-已认证，3-认证失败',
  `certification_material` VARCHAR(500) DEFAULT NULL COMMENT '认证材料URL',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_company_name` (`company_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业档案表';

-- ============================================
-- 初始化测试数据（可选）
-- ============================================

-- 插入测试用户（密码: Password123，BCrypt加密后的值）
INSERT INTO `user` (`username`, `password`, `user_type`, `status`, `nickname`, `email`, `phone`) VALUES
('13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, 1, '张三', 'zhangsan@example.com', '13800138000'),
('hr@company.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 2, 1, '李四HR', 'hr@company.com', '13900139000');

-- 插入求职者档案
INSERT INTO `job_seeker_profile` (`user_id`, `real_name`, `gender`, `age`, `city`, `expected_salary_min`, `expected_salary_max`, `expected_city`, `expected_position`, `work_years`, `education_level`, `self_introduction`, `is_complete`, `completeness_score`) VALUES
(1, '张三', 1, 25, '北京', 15000.00, 25000.00, '北京', 'Java开发工程师', 3, '本科', '热爱编程，有3年Java开发经验', 1, 85);

-- 插入教育经历（用户履历库）
INSERT INTO `education` (`user_id`, `school`, `major`, `degree`, `start_date`, `end_date`, `gpa`, `sort_order`) VALUES
(1, '北京大学', '计算机科学与技术', '本科', '2017-09-01', '2021-06-30', '3.8', 1);

-- 插入工作经历（用户履历库）
INSERT INTO `work_experience` (`user_id`, `company`, `position`, `department`, `start_date`, `end_date`, `is_current`, `description`, `sort_order`) VALUES
(1, '某科技公司', 'Java开发工程师', '技术部', '2021-07-01', NULL, 1, '负责后端系统开发和维护', 1);

-- 插入企业档案
INSERT INTO `enterprise_profile` (`user_id`, `company_name`, `company_size`, `industry`, `company_intro`, `hr_name`, `hr_position`, `certification_status`) VALUES
(2, '某某科技有限公司', '100-499人', '互联网', '专注于人工智能技术研发', '李四', 'HR经理', 2);

-- ============================================
-- 完成提示
-- ============================================
SELECT '用户模块数据库表创建完成！' AS message;
