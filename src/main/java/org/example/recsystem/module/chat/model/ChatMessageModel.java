package org.example.recsystem.module.chat.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * WebSocket通信消息模型
 * 用于前后端通过WebSocket进行实时通信
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageModel implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 消息ID（数据库中的主键）
     */
    private Long id;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 接收者ID
     */
    private Long receiverId;
    
    /**
     * 消息类型
     * TEXT - 文本消息
     * IMAGE - 图片消息
     * FILE - 文件消息
     * SYSTEM - 系统消息
     * READ_RECEIPT - 已读回执
     * DELIVERY_RECEIPT - 已送达回执
     * TYPING - 正在输入
     * ERROR - 错误消息
     */
    private String type;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 文件URL（图片/文件消息）
     */
    private String fileUrl;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 消息ID（用于回执，指向原消息）
     */
    private Long messageId;
    
    /**
     * 时间戳
     */
    private Long timestamp;
}
