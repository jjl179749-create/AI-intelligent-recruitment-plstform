package org.example.recsystem.module.chat.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.chat.constant.ChatConstant;
import org.example.recsystem.module.chat.dto.response.MessageVO;
import org.example.recsystem.module.chat.entity.ChatMessage;
import org.example.recsystem.module.chat.mapper.ChatMessageMapper;
import org.example.recsystem.module.chat.mapper.ChatSessionMapper;
import org.example.recsystem.module.chat.model.ChatMessageModel;
import org.example.recsystem.module.chat.service.ChatMessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天消息服务实现类
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatMessageServiceImpl implements ChatMessageService {
    
    private final ChatMessageMapper chatMessageMapper;
    private final ChatSessionMapper chatSessionMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveMessage(ChatMessageModel chatMessage) {
        // ChatMessageModel转ChatMessage实体
        ChatMessage message = new ChatMessage();
        message.setSessionId(chatMessage.getSessionId());
        message.setSenderId(chatMessage.getSenderId());
        message.setReceiverId(chatMessage.getReceiverId());
        message.setMessageType(chatMessage.getType()); // String类型直接赋值
        message.setContent(chatMessage.getContent());
        message.setFileUrl(chatMessage.getFileUrl());
        message.setFileName(chatMessage.getFileName());
        message.setFileSize(chatMessage.getFileSize());
        message.setStatus(ChatConstant.MESSAGE_STATUS_SENT); // 已发送
        message.setIsRecalled(0); // 未撤回
        message.setSentAt(LocalDateTime.now());
        message.setCreatedAt(LocalDateTime.now());
        
        // 插入数据库
        chatMessageMapper.insert(message);
        
        // 更新会话的最后消息
        chatSessionMapper.updateLastMessage(
                chatMessage.getSessionId(),
                chatMessage.getContent(),
                LocalDateTime.now()
        );
        
        // 增加接收者的未读数
        chatSessionMapper.updateUnreadCount(
                chatMessage.getSessionId(),
                chatMessage.getReceiverId(),
                1
        );
        
        log.info("消息保存成功: messageId={}, sessionId={}", message.getId(), message.getSessionId());
        
        return message.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsDelivered(Long messageId) {
        chatMessageMapper.updateStatus(messageId, ChatConstant.MESSAGE_STATUS_DELIVERED, 
                "delivered_at", LocalDateTime.now());
        log.debug("消息标记为已送达: messageId={}", messageId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long messageId) {
        chatMessageMapper.updateStatus(messageId, ChatConstant.MESSAGE_STATUS_READ, 
                "read_at", LocalDateTime.now());
        log.debug("消息标记为已读: messageId={}", messageId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallMessage(Long messageId, Long userId) {
        // 1. 查询消息
        ChatMessage message = chatMessageMapper.selectById(messageId);
        if (message == null) {
            throw new RuntimeException("消息不存在");
        }
        
        // 2. 验证权限（仅发送者可撤回）
        if (!message.getSenderId().equals(userId)) {
            throw new RuntimeException("无权撤回此消息");
        }
        
        // 3. 验证时间（2分钟内可撤回）
        LocalDateTime sentAt = message.getSentAt();
        if (sentAt != null) {
            long minutesDiff = java.time.Duration.between(sentAt, LocalDateTime.now()).toMinutes();
            if (minutesDiff > ChatConstant.RECALL_TIME_LIMIT_MINUTES) {
                throw new RuntimeException("超过撤回时间限制（2分钟）");
            }
        }
        
        // 4. 撤回消息
        chatMessageMapper.updateRecalled(messageId, LocalDateTime.now());
        
        log.info("消息撤回成功: messageId={}", messageId);
    }
    
    @Override
    public List<MessageVO> getMessageHistory(String sessionId, Long lastMessageId, Integer limit) {
        // 1. 查询消息列表（数据库按DESC排序）
        List<ChatMessage> messages = chatMessageMapper.selectBySessionId(sessionId, lastMessageId, limit);
        
        // 2. 转换为MessageVO
        List<MessageVO> voList = messages.stream().map(msg -> {
            MessageVO vo = new MessageVO();
            vo.setId(msg.getId());
            vo.setSessionId(msg.getSessionId());
            vo.setSenderId(msg.getSenderId());
            vo.setReceiverId(msg.getReceiverId());
            vo.setMessageType(msg.getMessageType());
            vo.setContent(msg.getContent());
            vo.setFileUrl(msg.getFileUrl());
            vo.setFileName(msg.getFileName());
            vo.setFileSize(msg.getFileSize());
            vo.setStatus(msg.getStatus());
            vo.setIsRecalled(msg.getIsRecalled());
            vo.setSentAt(msg.getSentAt());
            vo.setReadAt(msg.getReadAt());
            vo.setSenderName(msg.getSenderName());
            vo.setSenderAvatar(msg.getSenderAvatar());
            return vo;
        }).collect(Collectors.toList());
        
        // 3. 反转列表（数据库是倒序，前端需要正序：旧→新）
        java.util.Collections.reverse(voList);
        
        return voList;
    }
    
    @Override
    public List<MessageVO> searchMessages(String sessionId, String keyword) {
        // 1. 搜索消息
        List<ChatMessage> messages = chatMessageMapper.searchByKeyword(sessionId, keyword);
        
        // 2. 转换为MessageVO
        return messages.stream().map(msg -> {
            MessageVO vo = new MessageVO();
            vo.setId(msg.getId());
            vo.setSessionId(msg.getSessionId());
            vo.setSenderId(msg.getSenderId());
            vo.setReceiverId(msg.getReceiverId());
            vo.setMessageType(msg.getMessageType());
            vo.setContent(msg.getContent());
            vo.setFileUrl(msg.getFileUrl());
            vo.setFileName(msg.getFileName());
            vo.setFileSize(msg.getFileSize());
            vo.setStatus(msg.getStatus());
            vo.setIsRecalled(msg.getIsRecalled());
            vo.setSentAt(msg.getSentAt());
            vo.setReadAt(msg.getReadAt());
            vo.setSenderName(msg.getSenderName());
            vo.setSenderAvatar(msg.getSenderAvatar());
            return vo;
        }).collect(Collectors.toList());
    }
}
