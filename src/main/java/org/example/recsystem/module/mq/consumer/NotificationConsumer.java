package org.example.recsystem.module.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.MqConstants;
import org.example.recsystem.module.mq.handler.NotificationHandler;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 通知消费者
 * 监听通知队列，处理异步通知任务（新投递、状态变更、面试邀请等）
 * 
 * @author AI Assistant
 * @date 2026-04-30
 */
@Slf4j
@Component
public class NotificationConsumer extends AbstractMessageConsumer {
    
    public NotificationConsumer(NotificationHandler notificationHandler) {
        super(notificationHandler);
    }
    
    /**
     * 监听通知队列
     * 
     * @param payload 消息负载
     * @param message 原始消息对象
     * @param channel RabbitMQ通道
     */
    @RabbitListener(queues = MqConstants.QUEUE_NOTIFICATION)
    public void onMessage(MessagePayload payload, Message message, Channel channel) {
        log.debug("收到通知消息 - taskId: {}", payload.getTaskId());
        handleMessage(payload, message, channel);
    }
}
