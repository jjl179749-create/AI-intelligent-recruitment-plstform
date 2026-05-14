package org.example.recsystem.module.chat.entity;

import lombok.Data;
import org.example.recsystem.common.annotation.Autofill;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 聊天消息实体
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Data
public class ChatMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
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
     * 消息类型：TEXT-文本，IMAGE-图片，FILE-文件，SYSTEM-系统消息
     */
    private String messageType;
    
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
     * 状态：1-已发送，2-已送达，3-已读
     */
    private Integer status;
    
    /**
     * 是否撤回：0-否，1-是
     */
    private Integer isRecalled;
    
    /**
     * 撤回时间
     */
    private LocalDateTime recalledAt;
    
    /**
     * 发送时间
     */
    @Autofill(Autofill.FillType.INSERT)
    private LocalDateTime sentAt;
    
    /**
     * 送达时间
     */
    private LocalDateTime deliveredAt;
    
    /**
     * 阅读时间
     */
    private LocalDateTime readAt;
    
    /**
     * 创建时间
     */
    @Autofill(Autofill.FillType.INSERT)
    private LocalDateTime createdAt;
    
    // ==================== 非数据库字段（关联查询） ====================
    
    /**
     * 发送者姓名（关联查询）
     */
    private String senderName;
    
    /**
     * 发送者头像（关联查询）
     */
    private String senderAvatar;
}
