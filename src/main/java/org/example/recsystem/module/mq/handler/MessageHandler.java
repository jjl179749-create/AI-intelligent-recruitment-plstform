package org.example.recsystem.module.mq.handler;

import org.example.recsystem.module.mq.model.MessagePayload;

/**
 * 消息处理器接口
 * 定义处理消息的标准方法
 * 
 * @author AI Assistant
 * @date 2026-04-29
 */
public interface MessageHandler {
    
    /**
     * 处理消息
     * 
     * @param payload 消息负载
     * @throws Exception 处理异常
     */
    void handle(MessagePayload payload) throws Exception;
}
