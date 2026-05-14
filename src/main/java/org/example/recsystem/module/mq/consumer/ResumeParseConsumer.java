package org.example.recsystem.module.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.MqConstants;
import org.example.recsystem.module.mq.handler.ResumeParseHandler;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 简历解析消费者
 * 监听简历解析队列，处理异步简历解析任务
 * 
 * @author AI Assistant
 * @date 2026-04-29
 */
@Slf4j
@Component
public class ResumeParseConsumer extends AbstractMessageConsumer {
    
    public ResumeParseConsumer(ResumeParseHandler resumeParseHandler) {
        super(resumeParseHandler);
    }
    
    /**
     * 监听简历解析队列
     * 
     * @param payload 消息负载
     * @param message 原始消息对象
     * @param channel RabbitMQ通道
     */
    @RabbitListener(queues = MqConstants.QUEUE_RESUME_PARSE)
    public void onMessage(MessagePayload payload, Message message, Channel channel) {
        log.debug("收到简历解析消息 - taskId: {}", payload.getTaskId());
        handleMessage(payload, message, channel);
    }
}
