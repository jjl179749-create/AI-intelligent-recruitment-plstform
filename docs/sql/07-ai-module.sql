-- AI简历解析与优化模块 - 数据库初始化脚本

-- 1. AI解析日志表
CREATE TABLE IF NOT EXISTS `ai_parse_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `file_url` VARCHAR(500) DEFAULT NULL COMMENT '文件URL',
  `parse_status` TINYINT NOT NULL DEFAULT 0 COMMENT '解析状态：0-待解析，1-解析中，2-解析成功，3-解析失败',
  `original_data` JSON DEFAULT NULL COMMENT '原始解析数据',
  `parsed_data` JSON DEFAULT NULL COMMENT '结构化解析结果',
  `error_message` TEXT COMMENT '错误信息',
  `model_name` VARCHAR(50) DEFAULT NULL COMMENT '使用的AI模型',
  `token_usage` INT DEFAULT 0 COMMENT 'Token消耗量',
  `cost` DECIMAL(10,4) DEFAULT 0.0000 COMMENT '费用（元）',
  `duration` INT DEFAULT 0 COMMENT '耗时（毫秒）',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI解析日志表';

-- 2. 匹配分析表
CREATE TABLE IF NOT EXISTS `match_analysis` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `application_id` BIGINT NOT NULL COMMENT '投递ID',
  `job_id` BIGINT NOT NULL COMMENT '岗位ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `overall_score` DECIMAL(5,2) DEFAULT NULL COMMENT '综合匹配度（0-100）',
  `skill_score` DECIMAL(5,2) DEFAULT NULL COMMENT '技能匹配度',
  `experience_score` DECIMAL(5,2) DEFAULT NULL COMMENT '经验匹配度',
  `education_score` DECIMAL(5,2) DEFAULT NULL COMMENT '学历匹配度',
  `industry_score` DECIMAL(5,2) DEFAULT NULL COMMENT '行业匹配度',
  `advantages` JSON DEFAULT NULL COMMENT '优势分析',
  `disadvantages` JSON DEFAULT NULL COMMENT '劣势分析',
  `suggestions` JSON DEFAULT NULL COMMENT '改进建议',
  `analysis_report` TEXT COMMENT '完整分析报告',
  `model_name` VARCHAR(50) DEFAULT NULL COMMENT '使用的AI模型',
  `token_usage` INT DEFAULT 0 COMMENT 'Token消耗量',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_application` (`application_id`),
  KEY `idx_job_id` (`job_id`),
  KEY `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='匹配分析表';

-- 3. 简历优化记录表
CREATE TABLE IF NOT EXISTS `resume_optimization` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `resume_id` BIGINT NOT NULL COMMENT '简历ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `optimization_type` VARCHAR(20) NOT NULL COMMENT '优化类型：completeness-完整性，quality-质量，targeted-针对性',
  `original_content` TEXT COMMENT '原始内容',
  `optimized_content` TEXT COMMENT '优化后内容',
  `suggestions` JSON DEFAULT NULL COMMENT '优化建议',
  `is_accepted` TINYINT DEFAULT 0 COMMENT '是否采纳：0-未采纳，1-已采纳',
  `model_name` VARCHAR(50) DEFAULT NULL COMMENT '使用的AI模型',
  `token_usage` INT DEFAULT 0 COMMENT 'Token消耗量',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_resume_id` (`resume_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历优化记录表';

-- 4. AI使用配额表
CREATE TABLE IF NOT EXISTS `ai_quota` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `quota_type` VARCHAR(20) NOT NULL COMMENT '配额类型：parse-解析，optimize-优化，match-匹配',
  `daily_limit` INT NOT NULL DEFAULT 5 COMMENT '每日限额',
  `used_today` INT NOT NULL DEFAULT 0 COMMENT '今日已用',
  `last_reset_date` DATE NOT NULL COMMENT '上次重置日期',
  `total_used` INT NOT NULL DEFAULT 0 COMMENT '累计使用',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_type` (`user_id`, `quota_type`),
  KEY `idx_last_reset` (`last_reset_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI使用配额表';
