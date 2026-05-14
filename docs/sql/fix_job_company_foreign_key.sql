-- =============================================
-- 岗位模块 - 修复 company_id 外键关联
-- 说明：将 job.company_id 从关联 user.id 改为关联 enterprise_profile.id
-- =============================================

USE recsystem;

-- 1. 删除旧的外键约束
ALTER TABLE `job` DROP FOREIGN KEY `fk_job_company`;

-- 2. 添加新的外键约束（关联 enterprise_profile.id）
ALTER TABLE `job` 
ADD CONSTRAINT `fk_job_company` 
FOREIGN KEY (`company_id`) REFERENCES `enterprise_profile` (`id`) 
ON DELETE CASCADE ON UPDATE CASCADE;

-- 3. 验证外键约束
SELECT 
    CONSTRAINT_NAME,
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'recsystem'
  AND TABLE_NAME = 'job'
  AND CONSTRAINT_NAME = 'fk_job_company';

-- 4. 测试查询：岗位列表显示企业名称
SELECT 
    j.id AS job_id,
    j.title AS job_title,
    j.city,
    j.salary_min,
    j.salary_max,
    ep.company_name,
    ep.company_size,
    ep.industry
FROM job j
INNER JOIN enterprise_profile ep ON j.company_id = ep.id
WHERE j.deleted = 0 AND j.status = 1
ORDER BY j.created_at DESC;

SELECT 'company_id 外键修复成功！' AS message;
