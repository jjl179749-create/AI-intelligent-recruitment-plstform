package org.example.recsystem.module.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.MqConstants;
import org.example.recsystem.module.mq.handler.EmailHandler;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 邮件消费者
 * 监听邮件队列，处理异步邮件发送任务
 * 
 * @author AI Assistant
 * @date 2026-04-30
 */
@Slf4j
@Component
public class EmailConsumer extends AbstractMessageConsumer {
    
    public EmailConsumer(EmailHandler emailHandler) {
        super(emailHandler);
    }
    
    /**
     * 监听邮件队列
     * 
     * @param payload 消息负载
     * @param message 原始消息对象
     * @param channel RabbitMQ通道
     */
    @RabbitListener(queues = MqConstants.QUEUE_EMAIL)
    public void onMessage(MessagePayload payload, Message message, Channel channel) {
        log.debug("收到邮件消息 - taskId: {}", payload.getTaskId());
        handleMessage(payload, message, channel);
    }
}
