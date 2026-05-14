-- 检查job表结构
DESC job;

-- 检查是否有company_name字段
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'recsystem' 
  AND TABLE_NAME = 'job' 
  AND COLUMN_NAME = 'company_name';

-- 如果有company_name字段且NOT NULL，需要修改为允许NULL或删除该字段
-- ALTER TABLE job MODIFY COLUMN company_name VARCHAR(100) DEFAULT NULL COMMENT '企业名称';
-- 或者删除该字段
-- ALTER TABLE job DROP COLUMN company_name;

-- 检查触发器
SHOW TRIGGERS LIKE 'job';
