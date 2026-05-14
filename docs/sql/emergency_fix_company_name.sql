-- =============================================
-- 紧急修复：删除job表中多余的company_name字段
-- =============================================

USE recsystem;

-- 1. 确认字段存在
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT, EXTRA
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'recsystem' 
  AND TABLE_NAME = 'job' 
  AND COLUMN_NAME = 'company_name';

-- 2. 删除company_name字段（如果存在）
-- 注意：这个字段不应该存在于job表中，企业名称应该从enterprise_profile表关联查询
ALTER TABLE job DROP COLUMN IF EXISTS company_name;

-- 3. 验证删除成功
DESC job;

-- 4. 检查表结构是否完整
SHOW CREATE TABLE job;

-- 5. 测试插入数据（应该不再报company_name错误）
-- INSERT INTO job (company_id, title, description, requirements, salary_min, salary_max, city, created_by)
-- VALUES (2, '测试岗位', '测试描述', '测试要求', 5000, 10000, '北京', 2);

SELECT '修复完成！company_name字段已删除' AS message;
