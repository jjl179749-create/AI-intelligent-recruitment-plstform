package org.example.recsystem.module.chat.entity;

import lombok.Data;
import org.example.recsystem.common.annotation.Autofill;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 聊天会话实体
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Data
public class ChatSession implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 会话标识（UUID）
     */
    private String sessionId;
    
    /**
     * 求职者ID
     */
    private Long jobSeekerId;
    
    /**
     * HR ID
     */
    private Long hrId;
    
    /**
     * 关联岗位ID
     */
    private Long jobId;
    
    /**
     * 关联投递ID
     */
    private Long applicationId;
    
    /**
     * 状态：1-进行中，2-已结束
     */
    private Integer status;
    
    /**
     * 最后一条消息内容
     */
    private String lastMessage;
    
    /**
     * 最后消息时间
     */
    @Autofill(Autofill.FillType.UPDATE)
    private LocalDateTime lastMessageTime;
    
    /**
     * 求职者未读数
     */
    private Integer seekerUnreadCount;
    
    /**
     * HR未读数
     */
    private Integer hrUnreadCount;
    
    /**
     * 创建时间
     */
    @Autofill(Autofill.FillType.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Autofill(Autofill.FillType.BOTH)
    private LocalDateTime updatedAt;
    
    // ==================== 非数据库字段（关联查询） ====================
    
    /**
     * 对方用户ID（关联查询）
     */
    private Long otherUserId;
    
    /**
     * 对方用户姓名（关联查询）
     */
    private String otherUserName;
    
    /**
     * 对方用户头像（关联查询）
     */
    private String otherUserAvatar;
    
    /**
     * 岗位标题（关联查询）
     */
    private String jobTitle;
}
