package org.example.recsystem.module.chat.service;

import org.example.recsystem.module.chat.dto.response.MessageVO;
import org.example.recsystem.module.chat.model.ChatMessageModel;

import java.util.List;

/**
 * 聊天消息服务接口
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
public interface ChatMessageService {
    
    /**
     * 保存消息
     * 
     * @param chatMessage 消息模型
     * @return 消息ID
     */
    Long saveMessage(ChatMessageModel chatMessage);
    
    /**
     * 标记消息为已送达
     * 
     * @param messageId 消息ID
     */
    void markAsDelivered(Long messageId);
    
    /**
     * 标记消息为已读
     * 
     * @param messageId 消息ID
     */
    void markAsRead(Long messageId);
    
    /**
     * 撤回消息
     * 
     * @param messageId 消息ID
     * @param userId 用户ID（用于权限验证）
     */
    void recallMessage(Long messageId, Long userId);
    
    /**
     * 获取消息历史
     * 
     * @param sessionId 会话ID
     * @param lastMessageId 最后一条消息ID（分页用，null则从最新开始）
     * @param limit 查询数量
     * @return 消息VO列表
     */
    List<MessageVO> getMessageHistory(String sessionId, Long lastMessageId, Integer limit);
    
    /**
     * 搜索消息
     * 
     * @param sessionId 会话ID
     * @param keyword 关键词
     * @return 消息VO列表
     */
    List<MessageVO> searchMessages(String sessionId, String keyword);
}
