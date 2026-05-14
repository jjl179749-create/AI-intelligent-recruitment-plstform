package org.example.recsystem.module.chat.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.chat.constant.ChatConstant;
import org.example.recsystem.module.chat.manager.SessionManager;
import org.example.recsystem.module.chat.model.ChatMessageModel;
import org.example.recsystem.module.chat.service.ChatMessageService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.LocalDateTime;

/**
 * WebSocket消息处理器
 * 处理聊天相关的WebSocket消息
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {
    
    private final SessionManager sessionManager;
    private final ChatMessageService chatMessageService;
    private final ObjectMapper objectMapper;
    
    /**
     * 连接建立后调用
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 从 attributes获取用户信息
        Long userId = (Long) session.getAttributes().get("userId");
        String userType = (String) session.getAttributes().get("userType");
        
        if (userId != null) {
            // 注册用户会话
            sessionManager.registerUser(userId, session);
            
            log.info("WebSocket连接建立成功: userId={}, userType={}", userId, userType);
        } else {
            log.warn("WebSocket连接建立失败：无法获取用户信息");
            session.close(CloseStatus.NOT_ACCEPTABLE);
        }
    }
    
    /**
     * 处理文本消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            // 解析JSON为ChatMessageModel
            String payload = message.getPayload();
            log.debug("收到WebSocket消息: {}", payload);
            
            ChatMessageModel chatMessage = objectMapper.readValue(payload, ChatMessageModel.class);
            
            // 设置发送者ID
            Long senderId = (Long) session.getAttributes().get("userId");
            chatMessage.setSenderId(senderId);
            chatMessage.setTimestamp(System.currentTimeMillis());
            
            // 根据type分发到不同处理方法
            String type = chatMessage.getType();
            if (type == null) {
                sendErrorMessage(session, "消息类型不能为空");
                return;
            }
            
            switch (type) {
                case "TEXT":
                    handleTextMessageType(chatMessage);
                    break;
                case "IMAGE":
                    handleImageMessage(chatMessage);
                    break;
                case "FILE":
                    handleFileMessage(chatMessage);
                    break;
                case "READ_RECEIPT":
                    handleReadReceipt(chatMessage);
                    break;
                case "DELIVERY_RECEIPT":
                    // 已送达回执由系统自动发送，不需要前端发送
                    log.warn("收到意外的DELIVERY_RECEIPT消息");
                    break;
                case "TYPING":
                    handleTyping(chatMessage);
                    break;
                default:
                    sendErrorMessage(session, "不支持的消息类型: " + type);
            }
        } catch (Exception e) {
            log.error("处理WebSocket消息异常", e);
            sendErrorMessage(session, "消息处理失败: " + e.getMessage());
        }
    }
    
    /**
     * 连接关闭后调用
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 从 attributes获取用户信息
        Long userId = (Long) session.getAttributes().get("userId");
        
        if (userId != null) {
            // 注销用户会话
            sessionManager.unregisterUser(userId, session);
            
            log.info("WebSocket连接关闭: userId={}, status={}", userId, status);
        }
    }
    
    /**
     * 传输错误处理
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        log.error("WebSocket传输错误: userId={}", userId, exception);
    }
    
    // ==================== 消息处理方法 ====================
    
    /**
     * 处理文本消息
     */
    private void handleTextMessageType(ChatMessageModel chatMessage) {
        try {
            log.info("收到文本消息: sessionId={}, senderId={}, receiverId={}, content={}", 
                    chatMessage.getSessionId(), chatMessage.getSenderId(), 
                    chatMessage.getReceiverId(), chatMessage.getContent());
            
            // 敏感词过滤
            String content = filterSensitiveWords(chatMessage.getContent());
            chatMessage.setContent(content);
            
            // 保存到数据库
            Long messageId = chatMessageService.saveMessage(chatMessage);
            chatMessage.setId(messageId);
            log.info("消息已保存到数据库: messageId={}", messageId);
            
            // 返回给发送者（用于立即显示）
            log.info("准备返回消息给发送者: senderId={}", chatMessage.getSenderId());
            sendMessageToUser(chatMessage.getSenderId(), chatMessage);
            
            // 转发给接收者
            log.info("准备转发消息给接收者: receiverId={}", chatMessage.getReceiverId());
            forwardMessage(chatMessage);
            
            log.info("文本消息处理成功: messageId={}", messageId);
        } catch (Exception e) {
            log.error("处理文本消息失败", e);
            // 通知发送者消息发送失败
            sendErrorMessage(getSession(chatMessage.getSenderId()), 
                    "消息发送失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理图片消息（TODO）
     */
    private void handleImageMessage(ChatMessageModel chatMessage) {
        log.info("图片消息暂未实现");
        sendErrorMessage(getSession(chatMessage.getSenderId()), "图片消息功能开发中");
    }
    
    /**
     * 处理文件消息（TODO）
     */
    private void handleFileMessage(ChatMessageModel chatMessage) {
        log.info("文件消息暂未实现");
        sendErrorMessage(getSession(chatMessage.getSenderId()), "文件消息功能开发中");
    }
    
    /**
     * 处理已读回执
     */
    private void handleReadReceipt(ChatMessageModel chatMessage) {
        try {
            Long messageId = chatMessage.getMessageId();
            if (messageId != null) {
                // 标记消息为已读
                chatMessageService.markAsRead(messageId);
                
                // 通知发送者消息已读
                ChatMessageModel receipt = ChatMessageModel.builder()
                        .type("READ_RECEIPT")
                        .messageId(messageId)
                        .receiverId(chatMessage.getSenderId())
                        .timestamp(System.currentTimeMillis())
                        .build();
                
                sendMessageToUser(chatMessage.getSenderId(), receipt);
                
                log.info("已读回执处理成功: messageId={}", messageId);
            }
        } catch (Exception e) {
            log.error("处理已读回执失败", e);
        }
    }
    
    /**
     * 处理正在输入状态
     */
    private void handleTyping(ChatMessageModel chatMessage) {
        try {
            // 转发正在输入状态给接收者
            ChatMessageModel typingMessage = ChatMessageModel.builder()
                    .type("TYPING")
                    .sessionId(chatMessage.getSessionId())
                    .senderId(chatMessage.getSenderId())
                    .receiverId(chatMessage.getReceiverId())
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            forwardMessage(typingMessage);
            
            log.debug("正在输入状态已转发");
        } catch (Exception e) {
            log.error("处理正在输入状态失败", e);
        }
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 转发消息给接收者
     */
    private void forwardMessage(ChatMessageModel chatMessage) {
        try {
            Long receiverId = chatMessage.getReceiverId();
            if (receiverId == null) {
                log.warn("接收者ID为空，无法转发消息");
                return;
            }
            
            // 检查接收者是否在线
            if (!sessionManager.isUserOnline(receiverId)) {
                log.info("接收者{}不在线，消息已存储但不转发", receiverId);
                return;
            }
            
            // 获取接收者的Session
            WebSocketSession receiverSession = sessionManager.getSession(receiverId);
            if (receiverSession != null && receiverSession.isOpen()) {
                sendMessage(receiverSession, chatMessage);
                log.info("消息已转发给接收者: {}", receiverId);
            } else {
                log.warn("接收者Session不存在或已关闭: {}", receiverId);
            }
        } catch (Exception e) {
            log.error("转发消息失败", e);
        }
    }
    
    /**
     * 发送消息到指定Session
     */
    private void sendMessage(WebSocketSession session, ChatMessageModel message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            log.debug("发送WebSocket消息: type={}, sessionId={}, length={}", 
                    message.getType(), session.getId(), json.length());
            session.sendMessage(new TextMessage(json));
            log.debug("WebSocket消息发送成功");
        } catch (Exception e) {
            log.error("发送WebSocket消息失败: sessionId={}, error={}", 
                    session.getId(), e.getMessage(), e);
        }
    }
    
    /**
     * 发送消息给指定用户
     */
    private void sendMessageToUser(Long userId, ChatMessageModel message) {
        WebSocketSession session = sessionManager.getSession(userId);
        if (session != null && session.isOpen()) {
            sendMessage(session, message);
        }
    }
    
    /**
     * 发送错误消息
     */
    private void sendErrorMessage(WebSocketSession session, String error) {
        if (session == null || !session.isOpen()) {
            return;
        }
        
        try {
            ChatMessageModel errorMessage = ChatMessageModel.builder()
                    .type("ERROR")
                    .content(error)
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            sendMessage(session, errorMessage);
        } catch (Exception e) {
            log.error("发送错误消息失败", e);
        }
    }
    
    /**
     * 发送已送达回执
     */
    private void sendDeliveryReceipt(ChatMessageModel originalMessage) {
        try {
            ChatMessageModel receipt = ChatMessageModel.builder()
                    .type("DELIVERY_RECEIPT")
                    .messageId(originalMessage.getId())
                    .receiverId(originalMessage.getSenderId())
                    .timestamp(System.currentTimeMillis())
                    .build();
            
            sendMessageToUser(originalMessage.getSenderId(), receipt);
            
            log.debug("已送达回执已发送: messageId={}", originalMessage.getId());
        } catch (Exception e) {
            log.error("发送已送达回执失败", e);
        }
    }
    
    /**
     * 获取用户的WebSocketSession
     */
    private WebSocketSession getSession(Long userId) {
        return sessionManager.getSession(userId);
    }
    
    /**
     * 敏感词过滤（基础版）
     * TODO: 后续可以集成专业的敏感词过滤服务
     */
    private String filterSensitiveWords(String content) {
        if (content == null) {
            return "";
        }
        
        // 简单的敏感词替换示例
        String[] sensitiveWords = {"敏感词1", "敏感词2"};
        String filtered = content;
        for (String word : sensitiveWords) {
            filtered = filtered.replace(word, "***");
        }
        
        return filtered;
    }
}
