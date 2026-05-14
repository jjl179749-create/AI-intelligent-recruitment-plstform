package org.example.recsystem.module.mq.producer.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.MessageProcessException;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.example.recsystem.module.mq.model.TaskType;
import org.example.recsystem.module.mq.producer.MessageProducer;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * RabbitMQ消息生产者实现类
 * 负责将消息发送到RabbitMQ队列
 * 
 * @author AI Assistant
 * @date 2026-04-28
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQProducer implements MessageProducer {
    
    private final RabbitTemplate rabbitTemplate;
    
    /**
     * 直连交换机名称
     */
    private static final String EXCHANGE_DIRECT = "ai.exchange.direct";
    
    @Override
    public String sendMessage(MessagePayload payload) {
        try {
            // 验证消息
            if (!payload.isValid()) {
                throw new MessageProcessException("消息无效：taskType和data不能为空");
            }
            
            // 生成任务ID（如果为空）
            if (payload.getTaskId() == null || payload.getTaskId().isEmpty()) {
                payload.setTaskId(UUID.randomUUID().toString());
            }
            
            // 设置时间戳（如果为空）
            if (payload.getTimestamp() == null) {
                payload.setTimestamp(System.currentTimeMillis());
            }
            
            // 获取任务类型信息
            TaskType taskType = TaskType.fromCode(payload.getTaskType());
            String routingKey = taskType.getRoutingKey();
            
            log.info("准备发送消息 - taskId: {}, taskType: {}, queue: {}, routingKey: {}", 
                    payload.getTaskId(), 
                    payload.getTaskType(),
                    taskType.getQueueName(),
                    routingKey);
            
            // 发送消息到交换机
            rabbitTemplate.convertAndSend(EXCHANGE_DIRECT, routingKey, payload);
            
            log.info("消息发送成功 - taskId: {}, queue: {}", 
                    payload.getTaskId(), 
                    taskType.getQueueName());
            
            return payload.getTaskId();
            
        } catch (IllegalArgumentException e) {
            log.error("消息发送失败 - 无效的任务类型: {}", payload.getTaskType(), e);
            throw new MessageProcessException(
                    payload.getTaskId(), 
                    payload.getTaskType(), 
                    "无效的任务类型: " + payload.getTaskType(), 
                    e
            );
        } catch (Exception e) {
            log.error("消息发送失败 - taskId: {}", payload.getTaskId(), e);
            throw new MessageProcessException(
                    payload.getTaskId(), 
                    payload.getTaskType(), 
                    "消息发送失败: " + e.getMessage(), 
                    e
            );
        }
    }
    
    @Override
    public String sendDelayedMessage(MessagePayload payload, long delaySeconds) {
        log.warn("延迟消息功能暂未完全实现，需要安装rabbitmq-delayed-message-exchange插件");
        log.info("当前实现：立即发送消息，delaySeconds: {}", delaySeconds);
        
        // TODO: 实现真正的延迟消息
        // 方案1：安装 rabbitmq-delayed-message-exchange 插件
        // 方案2：使用 TTL + 死信队列实现延迟
        
        return sendMessage(payload);
    }
    
    @Override
    public String sendHighPriorityMessage(MessagePayload payload) {
        // 设置最高优先级
        payload.setPriority(10);
        
        log.info("发送高优先级消息 - taskId: {}, priority: {}", 
                payload.getTaskId(), 
                payload.getPriority());
        
        // TODO: 如果需要真正的优先级队列，需要配置队列支持优先级
        // 在 QueueConfig 中为队列添加 x-max-priority 参数
        
        return sendMessage(payload);
    }
}
