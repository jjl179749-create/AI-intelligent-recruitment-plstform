-- =============================================
-- 简历模块 - 修复 start_date 字段约束
-- 说明：将 start_date 从 NOT NULL 改为允许 NULL
-- 原因：用户可能暂时不知道具体开始时间
-- =============================================

USE recsystem;

-- 1. 修改教育经历表
ALTER TABLE `resume_education` 
MODIFY COLUMN `start_date` DATE DEFAULT NULL COMMENT '入学时间';

-- 2. 修改工作经历表
ALTER TABLE `resume_work_experience` 
MODIFY COLUMN `start_date` DATE DEFAULT NULL COMMENT '开始时间';

-- 3. 修改项目经历表
ALTER TABLE `resume_project` 
MODIFY COLUMN `start_date` DATE DEFAULT NULL COMMENT '开始时间';

-- 验证修改结果
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    IS_NULLABLE,
    COLUMN_TYPE,
    COLUMN_COMMENT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'recsystem'
  AND TABLE_NAME IN ('resume_education', 'resume_work_experience', 'resume_project')
  AND COLUMN_NAME = 'start_date';

SELECT 'start_date 字段修改成功！' AS message;
