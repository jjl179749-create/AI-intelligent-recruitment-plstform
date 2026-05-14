package org.example.recsystem.module.mq.producer;

import org.example.recsystem.module.mq.model.MessagePayload;

/**
 * 消息生产者接口
 * 定义发送消息到RabbitMQ的标准方法
 * 
 * @author AI Assistant
 * @date 2026-04-28
 */
public interface MessageProducer {
    
    /**
     * 发送普通消息
     * 
     * @param payload 消息负载
     * @return 任务ID
     */
    String sendMessage(MessagePayload payload);
    
    /**
     * 发送延迟消息
     * 需要安装 rabbitmq-delayed-message-exchange 插件
     * 
     * @param payload 消息负载
     * @param delaySeconds 延迟秒数
     * @return 任务ID
     */
    String sendDelayedMessage(MessagePayload payload, long delaySeconds);
    
    /**
     * 发送高优先级消息
     * 
     * @param payload 消息负载
     * @return 任务ID
     */
    String sendHighPriorityMessage(MessagePayload payload);
}
