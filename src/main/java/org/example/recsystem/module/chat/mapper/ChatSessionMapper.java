package org.example.recsystem.module.chat.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.chat.entity.ChatSession;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天会话Mapper
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Mapper
public interface ChatSessionMapper {
    
    /**
     * 根据会话ID查询
     * 
     * @param sessionId 会话ID
     * @return 会话信息
     */
    ChatSession selectBySessionId(@Param("sessionId") String sessionId);
    
    /**
     * 根据会话ID查询（含用户和岗位信息）
     * 
     * @param sessionId 会话ID
     * @param userId 当前用户ID（用于确定对方用户）
     * @return 会话信息
     */
    ChatSession selectBySessionIdWithUserInfo(@Param("sessionId") String sessionId, 
                                               @Param("userId") Long userId);
    
    /**
     * 查询用户的会话列表
     * 
     * @param userId 用户ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 会话列表
     */
    List<ChatSession> selectByUserId(@Param("userId") Long userId, 
                                      @Param("offset") Integer offset, 
                                      @Param("pageSize") Integer pageSize);
    
    /**
     * 查询特定会话（根据求职者和HR及岗位）
     * 
     * @param seekerId 求职者ID
     * @param hrId HR ID
     * @param jobId 岗位ID
     * @return 会话信息
     */
    ChatSession selectByUsersAndJob(@Param("seekerId") Long seekerId, 
                                     @Param("hrId") Long hrId, 
                                     @Param("jobId") Long jobId);
    
    /**
     * 更新最后消息
     * 
     * @param sessionId 会话ID
     * @param lastMessage 最后消息内容
     * @param lastMessageTime 最后消息时间
     * @return 影响行数
     */
    int updateLastMessage(@Param("sessionId") String sessionId, 
                          @Param("lastMessage") String lastMessage, 
                          @Param("lastMessageTime") LocalDateTime lastMessageTime);
    
    /**
     * 更新未读数
     * 
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @param increment 增量（正数增加，负数减少）
     * @return 影响行数
     */
    int updateUnreadCount(@Param("sessionId") String sessionId, 
                          @Param("userId") Long userId, 
                          @Param("increment") Integer increment);
    
    /**
     * 重置未读数为0
     * 
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @return 影响行数
     */
    int resetUnreadCount(@Param("sessionId") String sessionId, @Param("userId") Long userId);
    
    /**
     * 更新会话状态
     * 
     * @param sessionId 会话ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("sessionId") String sessionId, @Param("status") Integer status);
    
    /**
     * 插入会话
     * 
     * @param session 会话对象
     * @return 影响行数
     */
    int insert(ChatSession session);
}
