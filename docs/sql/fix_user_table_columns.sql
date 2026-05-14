-- =============================================
-- 检查并修复user表缺失字段问题
-- =============================================

USE recsystem;

-- 1. 检查user表结构
DESC user;

-- 2. 检查是否缺少last_login_time字段
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'recsystem' 
  AND TABLE_NAME = 'user' 
  AND COLUMN_NAME IN ('last_login_time', 'last_login_ip');

-- 3. 如果缺少last_login_time字段，添加它
ALTER TABLE user ADD COLUMN IF NOT EXISTS last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间' AFTER phone;

-- 4. 如果缺少last_login_ip字段，添加它
ALTER TABLE user ADD COLUMN IF NOT EXISTS last_login_ip VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP' AFTER last_login_time;

-- 5. 验证字段已添加
DESC user;

SELECT '修复完成！请重启后端服务' AS message;
