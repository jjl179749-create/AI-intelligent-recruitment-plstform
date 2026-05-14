package org.example.recsystem.module.chat.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.recsystem.module.chat.entity.ChatMessage;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天消息Mapper
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Mapper
public interface ChatMessageMapper {
    
    /**
     * 根据会话ID查询消息历史（分页）
     * 
     * @param sessionId 会话ID
     * @param lastMessageId 最后一条消息ID（用于分页，传null则从最新开始）
     * @param limit 查询数量
     * @return 消息列表
     */
    List<ChatMessage> selectBySessionId(@Param("sessionId") String sessionId, 
                                         @Param("lastMessageId") Long lastMessageId, 
                                         @Param("limit") Integer limit);
    
    /**
     * 根据ID查询消息
     * 
     * @param id 消息ID
     * @return 消息信息
     */
    @Select("SELECT * FROM chat_message WHERE id = #{id}")
    ChatMessage selectById(Long id);
    
    /**
     * 插入消息
     * 
     * @param message 消息对象
     * @return 影响行数
     */
    @Insert("INSERT INTO chat_message(session_id, sender_id, receiver_id, message_type, content, " +
            "file_url, file_name, file_size, status, is_recalled, sent_at, created_at) " +
            "VALUES(#{sessionId}, #{senderId}, #{receiverId}, #{messageType}, #{content}, " +
            "#{fileUrl}, #{fileName}, #{fileSize}, #{status}, #{isRecalled}, #{sentAt}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ChatMessage message);
    
    /**
     * 更新消息状态（送达/已读）
     * 
     * @param messageId 消息ID
     * @param status 新状态
     * @param timeField 时间字段名（delivered_at 或 read_at）
     * @param timeValue 时间值
     * @return 影响行数
     */
    int updateStatus(@Param("messageId") Long messageId, 
                     @Param("status") Integer status, 
                     @Param("timeField") String timeField,
                     @Param("timeValue") LocalDateTime timeValue);
    
    /**
     * 撤回消息
     * 
     * @param messageId 消息ID
     * @param recalledAt 撤回时间
     * @return 影响行数
     */
    int updateRecalled(@Param("messageId") Long messageId, 
                       @Param("recalledAt") LocalDateTime recalledAt);
    
    /**
     * 搜索消息（根据关键词）
     * 
     * @param sessionId 会话ID
     * @param keyword 关键词
     * @return 消息列表
     */
    List<ChatMessage> searchByKeyword(@Param("sessionId") String sessionId, 
                                       @Param("keyword") String keyword);
}
