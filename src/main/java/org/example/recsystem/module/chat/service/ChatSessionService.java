package org.example.recsystem.module.chat.service;

import org.example.recsystem.module.chat.dto.response.SessionVO;

import java.util.List;
import java.util.Map;

/**
 * 聊天会话服务接口
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
public interface ChatSessionService {
    
    /**
     * 获取或创建会话
     * 
     * @param jobSeekerId 求职者ID
     * @param hrId HR ID
     * @param jobId 岗位ID（可选）
     * @param applicationId 投递ID（可选）
     * @return 会话ID
     */
    String getOrCreateSession(Long jobSeekerId, Long hrId, Long jobId, Long applicationId);
    
    /**
     * 获取用户的会话列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 会话VO列表
     */
    List<SessionVO> getUserSessions(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 获取会话详情
     * 
     * @param sessionId 会话ID
     * @param userId 用户ID（用于权限验证）
     * @return 会话VO
     */
    SessionVO getSessionDetail(String sessionId, Long userId);
    
    /**
     * 关闭会话
     * 
     * @param sessionId 会话ID
     */
    void closeSession(String sessionId);
    
    /**
     * 重置未读数
     * 
     * @param sessionId 会话ID
     * @param userId 用户ID
     */
    void resetUnreadCount(String sessionId, Long userId);
    
    /**
     * 获取所有会话的未读数
     * 
     * @param userId 用户ID
     * @return 会话ID -> 未读数的映射
     */
    Map<String, Integer> getUnreadCounts(Long userId);
}
