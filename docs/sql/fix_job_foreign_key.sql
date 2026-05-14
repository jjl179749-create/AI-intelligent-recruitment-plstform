-- =============================================
-- 修复job表的外键约束
-- 说明：建立user(1) → job(N)的一对多关系
-- =============================================

USE recsystem;

-- 1. 检查是否已存在外键约束
SELECT 
    CONSTRAINT_NAME,
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'recsystem'
  AND TABLE_NAME = 'job'
  AND REFERENCED_TABLE_NAME IS NOT NULL;

-- 2. 如果不存在外键，添加外键约束
-- 注意：执行前请确保job表中的company_id都能对应到user表中存在的记录
ALTER TABLE `job` 
ADD CONSTRAINT `fk_job_company` 
FOREIGN KEY (`company_id`) REFERENCES `user` (`id`) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- 3. 验证外键是否创建成功
SHOW CREATE TABLE job;

-- 4. 测试关联查询（获取岗位及企业名称）
SELECT 
    j.id AS job_id,
    j.title AS job_title,
    j.city,
    j.salary_min,
    j.salary_max,
    ep.company_name,
    u.nickname AS hr_name
FROM job j
INNER JOIN user u ON j.company_id = u.id
LEFT JOIN enterprise_profile ep ON u.id = ep.user_id
WHERE j.deleted = 0
LIMIT 10;

-- 5. 查看企业与岗位的对应关系
SELECT 
    u.id AS user_id,
    u.username,
    u.user_type,
    ep.company_name,
    COUNT(j.id) AS job_count
FROM user u
LEFT JOIN enterprise_profile ep ON u.id = ep.user_id
LEFT JOIN job j ON u.id = j.company_id AND j.deleted = 0
WHERE u.user_type = 2  -- 企业类型用户
GROUP BY u.id, u.username, u.user_type, ep.company_name
ORDER BY job_count DESC;
