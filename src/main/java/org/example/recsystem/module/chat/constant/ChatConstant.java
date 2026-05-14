package org.example.recsystem.module.chat.constant;

/**
 * 聊天模块常量定义
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
public class ChatConstant {
    
    /**
     * 消息类型（已废弃，现在使用String类型）
     * @deprecated 使用字符串类型："TEXT", "IMAGE", "FILE", "SYSTEM"
     */
    @Deprecated
    public static final int MESSAGE_TYPE_TEXT = 1;      // 文本消息
    @Deprecated
    public static final int MESSAGE_TYPE_IMAGE = 2;     // 图片消息
    @Deprecated
    public static final int MESSAGE_TYPE_FILE = 3;      // 文件消息
    @Deprecated
    public static final int MESSAGE_TYPE_SYSTEM = 4;    // 系统消息
    
    /**
     * 消息状态
     */
    public static final int MESSAGE_STATUS_SENT = 1;        // 已发送
    public static final int MESSAGE_STATUS_DELIVERED = 2;   // 已送达
    public static final int MESSAGE_STATUS_READ = 3;        // 已读
    
    /**
     * 会话状态
     */
    public static final int SESSION_STATUS_ACTIVE = 1;   // 进行中
    public static final int SESSION_STATUS_CLOSED = 2;   // 已结束
    
    /**
     * 撤回时间限制（分钟）
     */
    public static final int RECALL_TIME_LIMIT_MINUTES = 2;
    
    /**
     * Redis Key前缀
     */
    public static final String REDIS_ONLINE_STATUS_PREFIX = "chat:online:";
    
    /**
     * WebSocket路径
     */
    public static final String WEBSOCKET_PATH = "/ws/chat";
}
