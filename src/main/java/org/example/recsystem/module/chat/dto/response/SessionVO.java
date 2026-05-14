package org.example.recsystem.module.chat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会话VO
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 会话ID
     */
    private String sessionId;
    
    /**
     * 对方用户ID
     */
    private Long otherUserId;
    
    /**
     * 对方用户姓名
     */
    private String otherUserName;
    
    /**
     * 对方用户头像
     */
    private String otherUserAvatar;
    
    /**
     * 最后一条消息内容
     */
    private String lastMessage;
    
    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;
    
    /**
     * 未读数（根据当前用户动态计算）
     */
    private Integer unreadCount;
    
    /**
     * 是否在线
     */
    private Boolean isOnline;
    
    /**
     * 关联岗位标题（如有）
     */
    private String jobTitle;
}
