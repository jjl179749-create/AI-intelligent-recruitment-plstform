-- =============================================
-- 简历模块 - 为技能表和证书表添加 updated_at 字段
-- 说明：为保持一致性，为这两个表也添加 updated_at 字段
-- =============================================

USE recsystem;

-- 1. 为技能表添加 updated_at 字段
ALTER TABLE `resume_skill` 
ADD COLUMN `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `created_at`;

-- 2. 为证书表添加 updated_at 字段
ALTER TABLE `resume_certificate` 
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
  AND TABLE_NAME IN ('resume_skill', 'resume_certificate')
  AND COLUMN_NAME = 'updated_at'
ORDER BY TABLE_NAME, ORDINAL_POSITION;

SELECT '技能表和证书表 updated_at 字段添加成功！' AS message;
