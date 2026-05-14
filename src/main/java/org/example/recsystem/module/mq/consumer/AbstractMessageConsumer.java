package org.example.recsystem.module.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.MessageProcessException;
import org.example.recsystem.module.mq.handler.MessageHandler;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.amqp.core.Message;

/**
 * 抽象消息消费者
 * 提供消息处理的通用逻辑，包括手动ACK、异常处理、重试和死信
 * 
 * @author AI Assistant
 * @date 2026-04-29
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractMessageConsumer {
    
    protected final MessageHandler messageHandler;
    
    /**
     * 处理消息（模板方法）
     * 子类通过 @RabbitListener 注解监听队列，并调用此方法
     * 
     * @param payload 消息负载
     * @param message 原始消息对象
     * @param channel RabbitMQ通道
     */
    public void handleMessage(MessagePayload payload, Message message, Channel channel) {
        String taskId = null;
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        
        try {
            // 获取任务ID
            taskId = payload.getTaskId();
            
            log.info("开始处理消息 - taskId: {}, taskType: {}, queue: {}", 
                    taskId, 
                    payload.getTaskType(),
                    message.getMessageProperties().getConsumerQueue());
            
            // 执行业务逻辑（由具体处理器实现）
            messageHandler.handle(payload);
            
            // 手动ACK确认消息
            channel.basicAck(deliveryTag, false);
            
            log.info("消息处理成功 - taskId: {}", taskId);
            
        } catch (Exception e) {
            log.error("消息处理失败 - taskId: {}, taskType: {}", 
                    taskId, 
                    payload != null ? payload.getTaskType() : "unknown", 
                    e);
            
            try {
                // 处理失败逻辑
                handleFailure(payload, e, channel, deliveryTag);
            } catch (Exception ex) {
                log.error("处理失败逻辑异常 - taskId: {}", taskId, ex);
                // 拒绝消息，不重新入队（进入死信队列）
                try {
                    channel.basicNack(deliveryTag, false, false);
                } catch (Exception nackEx) {
                    log.error("拒绝消息失败 - taskId: {}", taskId, nackEx);
                }
            }
        }
    }
    
    /**
     * 处理失败逻辑
     * 根据重试次数决定是重新入队还是进入死信队列
     * 
     * @param payload 消息负载
     * @param e 异常信息
     * @param channel RabbitMQ通道
     * @param deliveryTag 消息投递标签
     * @throws Exception 处理异常
     */
    protected void handleFailure(MessagePayload payload, Exception e, 
                                Channel channel, long deliveryTag) throws Exception {
        if (payload == null) {
            log.error("消息负载为空，直接拒绝消息");
            channel.basicNack(deliveryTag, false, false);
            return;
        }
        
        String taskId = payload.getTaskId();
        Integer retryCount = payload.getRetryCount() != null ? payload.getRetryCount() : 0;
        Integer maxRetry = payload.getMaxRetry() != null ? payload.getMaxRetry() : 3;
        
        // 判断是否为永久性错误（不应该重试）
        if (e instanceof IllegalArgumentException) {
            log.error("消息存在永久性错误，不重试，直接进入死信队列 - taskId: {}, error: {}", 
                    taskId, e.getMessage());
            channel.basicNack(deliveryTag, false, false);
            logDeadLetter(payload, e);
            return;
        }
        
        // 检查是否可以重试
        if (retryCount < maxRetry) {
            // 增加重试次数
            payload.setRetryCount(retryCount + 1);
            
            log.warn("消息将重试 - taskId: {}, retryCount: {}/{}, error: {}", 
                    taskId, 
                    payload.getRetryCount(), 
                    maxRetry, 
                    e.getMessage());
            
            // 拒绝消息并重新入队
            channel.basicNack(deliveryTag, false, true);
            
        } else {
            // 超过最大重试次数，进入死信队列
            log.error("消息超过最大重试次数，将进入死信队列 - taskId: {}, retryCount: {}/{}", 
                    taskId, 
                    retryCount, 
                    maxRetry);
            
            // 拒绝消息，不重新入队（触发死信）
            channel.basicNack(deliveryTag, false, false);
            
            // 记录死信日志
            logDeadLetter(payload, e);
        }
    }
    
    /**
     * 记录死信日志
     * 
     * @param payload 消息负载
     * @param e 异常信息
     */
    private void logDeadLetter(MessagePayload payload, Exception e) {
        log.error("========== 死信消息详情 ==========");
        log.error("任务ID: {}", payload.getTaskId());
        log.error("任务类型: {}", payload.getTaskType());
        log.error("重试次数: {}/{}", payload.getRetryCount(), payload.getMaxRetry());
        log.error("创建时间: {}", payload.getTimestamp());
        log.error("错误信息: {}", e.getMessage());
        log.error("错误堆栈:", e);
        log.error("====================================");
    }
}
