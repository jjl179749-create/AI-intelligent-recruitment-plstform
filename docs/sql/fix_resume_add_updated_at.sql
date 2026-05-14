-- =============================================
-- 简历模块 - 添加 updated_at 字段
-- 说明：为教育经历、工作经历、项目经历表添加 updated_at 字段
-- =============================================

USE recsystem;

-- 1. 为教育经历表添加 updated_at 字段
ALTER TABLE `resume_education` 
ADD COLUMN `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `created_at`;

-- 2. 为工作经历表添加 updated_at 字段
ALTER TABLE `resume_work_experience` 
ADD COLUMN `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `created_at`;

-- 3. 为项目经历表添加 updated_at 字段
ALTER TABLE `resume_project` 
ADD COLUMN `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `created_at`;

-- 验证修改结果
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE,
    COLUMN_DEFAULT,
    EXTRA,
    COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'recsystem'
  AND TABLE_NAME IN ('resume_education', 'resume_work_experience', 'resume_project')
  AND COLUMN_NAME = 'updated_at'
ORDER BY TABLE_NAME, ORDINAL_POSITION;

SELECT 'updated_at 字段添加成功！' AS message;
