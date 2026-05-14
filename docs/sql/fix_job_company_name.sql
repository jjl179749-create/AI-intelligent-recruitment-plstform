-- =============================================
-- 修复job表的company_name字段问题
-- =============================================

-- 1. 检查是否存在company_name字段
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'recsystem' 
  AND TABLE_NAME = 'job' 
  AND COLUMN_NAME = 'company_name';

-- 2. 如果存在company_name字段，删除它（因为应该从enterprise_profile表关联查询）
-- 注意：执行前请确认该字段确实存在且不需要
ALTER TABLE job DROP COLUMN IF EXISTS company_name;

-- 3. 验证表结构
DESC job;

-- 4. 如果需要保留company_name用于冗余存储，修改为允许NULL
-- ALTER TABLE job MODIFY COLUMN company_name VARCHAR(100) DEFAULT NULL COMMENT '企业名称（冗余字段）';
