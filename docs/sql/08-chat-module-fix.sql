-- =============================================
-- 实时聊天模块 - 数据库修复脚本
-- 用途：修正message_type字段类型和添加关联查询字段说明
-- 执行时间：2026-04-17
-- =============================================

-- 1. 修改chat_message表的message_type字段类型
-- 从TINYINT改为VARCHAR(20)，支持字符串类型的消息类型
ALTER TABLE `chat_message` 
MODIFY COLUMN `message_type` VARCHAR(20) NOT NULL DEFAULT 'TEXT' 
COMMENT '消息类型：TEXT-文本，IMAGE-图片，FILE-文件，SYSTEM-系统消息';

-- 2. 验证修改结果
DESCRIBE `chat_message`;

-- 3. 查看修改后的表结构
SHOW CREATE TABLE `chat_message`;

-- =============================================
-- 说明：
-- 1. message_type字段已从整数类型改为字符串类型
--    - 原值：TINYINT (1, 2, 3, 4)
--    - 新值：VARCHAR ('TEXT', 'IMAGE', 'FILE', 'SYSTEM')
-- 
-- 2. ChatMessage实体类已添加以下非数据库字段（仅用于关联查询）：
--    - senderName: 发送者姓名
--    - senderAvatar: 发送者头像
--    这些字段不需要在数据库中创建，由Mapper XML中的LEFT JOIN自动填充
--
-- 3. 如果表中已有数据，message_type的值需要手动更新：
--    UPDATE chat_message SET message_type = 'TEXT' WHERE message_type = '1';
--    UPDATE chat_message SET message_type = 'IMAGE' WHERE message_type = '2';
--    UPDATE chat_message SET message_type = 'FILE' WHERE message_type = '3';
--    UPDATE chat_message SET message_type = 'SYSTEM' WHERE message_type = '4';
-- =============================================
