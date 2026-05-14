-- =============================================
-- 检查HR账号登录问题
-- =============================================

USE recsystem;

-- 1. 查看所有用户
SELECT id, username, user_type, status, nickname, email, phone, login_fail_count, locked_until
FROM user
ORDER BY id;

-- 2. 特别检查企业类型用户（user_type = 2）
SELECT id, username, user_type, status, nickname, email, phone, 
       login_fail_count, locked_until, created_at
FROM user
WHERE user_type = 2;

-- 3. 检查企业档案是否存在
SELECT ep.id, ep.user_id, ep.company_name, u.username, u.user_type
FROM enterprise_profile ep
INNER JOIN user u ON ep.user_id = u.id
WHERE u.user_type = 2;

-- 4. 如果有HR账号但登录失败，重置登录失败次数和锁定状态
-- UPDATE user SET login_fail_count = 0, locked_until = NULL WHERE username = 'hr@company.com';

-- 5. 检查测试数据中的HR账号密码
-- 测试密码: Password123
-- BCrypt哈希: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi

SELECT '请检查以上数据，确认HR账号是否存在且状态正常' AS message;
