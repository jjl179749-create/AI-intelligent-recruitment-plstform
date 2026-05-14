package org.example.recsystem.module.ai.service;

/**
 * AI智能助手服务接口
 */
public interface AiChatService {
    
    /**
     * 与AI助手对话
     * @param message 用户消息
     * @param context 上下文信息
     * @param userId 用户ID
     * @return AI回复
     */
    String chat(String message, String context, Long userId);
}
