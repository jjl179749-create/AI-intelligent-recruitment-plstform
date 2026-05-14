package org.example.recsystem.module.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.MqConstants;
import org.example.recsystem.module.mq.handler.StatisticsHandler;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 统计消费者
 * 监听统计队列，处理异步数据统计任务
 * 
 * @author AI Assistant
 * @date 2026-04-30
 */
@Slf4j
@Component
public class StatisticsConsumer extends AbstractMessageConsumer {
    
    public StatisticsConsumer(StatisticsHandler statisticsHandler) {
        super(statisticsHandler);
    }
    
    /**
     * 监听统计队列
     * 
     * @param payload 消息负载
     * @param message 原始消息对象
     * @param channel RabbitMQ通道
     */
    @RabbitListener(queues = MqConstants.QUEUE_STATISTICS)
    public void onMessage(MessagePayload payload, Message message, Channel channel) {
        log.debug("收到统计消息 - taskId: {}", payload.getTaskId());
        handleMessage(payload, message, channel);
    }
}
