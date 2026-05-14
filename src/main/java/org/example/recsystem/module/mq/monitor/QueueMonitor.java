package org.example.recsystem.module.mq.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * RabbitMQ队列监控
 * 定时监控队列状态，检测消息积压情况
 * 
 * @author AI Assistant
 * @date 2026-05-01
 */
@Slf4j
@Component
public class QueueMonitor {
    
    private RabbitAdmin rabbitAdmin;
    
    private final ConnectionFactory connectionFactory;
    
    public QueueMonitor(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }
    
    /**
     * 初始化 RabbitAdmin
     */
    @PostConstruct
    public void init() {
        this.rabbitAdmin = new RabbitAdmin(connectionFactory);
        log.info("QueueMonitor 初始化完成");
    }
    
    /**
     * 需要监控的队列列表
     */
    private static final List<String> MONITORED_QUEUES = Arrays.asList(
            "ai.queue.resume.parse",
            "ai.queue.notification",
            "ai.queue.email",
            "ai.queue.sms",
            "ai.queue.match",
            "ai.queue.statistics",
            "ai.queue.recommend",
            "ai.queue.dead.letter"
    );
    
    /**
     * 告警阈值：队列中消息数量超过此值时发出告警
     */
    private static final int ALERT_THRESHOLD = 100;
    
    /**
     * 定时监控队列状态（每分钟执行一次）
     */
    @Scheduled(fixedRate = 60000) // 60秒 = 60000毫秒
    public void monitorQueues() {
        log.debug("开始执行队列监控...");
        
        try {
            for (String queueName : MONITORED_QUEUES) {
                try {
                    // 使用 RabbitAdmin 获取队列属性
                    Properties queueProperties = rabbitAdmin.getQueueProperties(queueName);
                    
                    if (queueProperties != null) {
                        // 从属性中获取消息数量和消费者数量
                        long messageCount = getMessageCount(queueProperties);
                        long consumerCount = getConsumerCount(queueProperties);
                        
                        // 记录队列状态
                        log.info("队列监控 - 队列: {}, 消息数: {}, 消费者数: {}", 
                                queueName, messageCount, consumerCount);
                        
                        // 检查是否超过告警阈值
                        if (messageCount > ALERT_THRESHOLD) {
                            log.warn("【告警】队列消息积压 - 队列: {}, 消息数: {}, 阈值: {}", 
                                    queueName, messageCount, ALERT_THRESHOLD);
                            
                            // TODO: 发送告警通知
                            // sendAlert(queueName, messageCount);
                        }
                        
                        // 检查是否有消费者
                        if (consumerCount == 0 && messageCount > 0) {
                            log.error("【严重告警】队列无消费者 - 队列: {}, 消息数: {}", 
                                    queueName, messageCount);
                        }
                    } else {
                        log.warn("队列不存在或无法获取信息 - 队列: {}", queueName);
                    }
                    
                } catch (Exception e) {
                    log.error("监控队列失败 - 队列: {}", queueName, e);
                }
            }
            
            log.debug("队列监控完成");
            
        } catch (Exception e) {
            log.error("队列监控执行异常", e);
        }
    }
    
    /**
     * 从队列属性中获取消息数量
     */
    private long getMessageCount(Properties properties) {
        if (properties == null) {
            return 0;
        }
        
        // RabbitMQ 返回的属性中，消息数量在 "QUEUE_MESSAGE_COUNT" 键中
        Object messageCount = properties.get("QUEUE_MESSAGE_COUNT");
        if (messageCount instanceof Number) {
            return ((Number) messageCount).longValue();
        }
        
        return 0;
    }
    
    /**
     * 从队列属性中获取消费者数量
     */
    private long getConsumerCount(Properties properties) {
        if (properties == null) {
            return 0;
        }
        
        // RabbitMQ 返回的属性中，消费者数量在 "CONSUMER_COUNT" 键中
        Object consumerCount = properties.get("CONSUMER_COUNT");
        if (consumerCount instanceof Number) {
            return ((Number) consumerCount).longValue();
        }
        
        return 0;
    }
    
    /**
     * 发送告警通知（预留实现）
     * 
     * @param queueName 队列名称
     * @param messageCount 消息数量
     */
    private void sendAlert(String queueName, long messageCount) {
        log.error("========== 队列积压告警 ==========");
        log.error("队列名称: {}", queueName);
        log.error("消息数量: {}", messageCount);
        log.error("告警阈值: {}", ALERT_THRESHOLD);
        log.error("建议操作: 检查消费者状态、增加消费者数量、优化处理逻辑");
        log.error("====================================");
        
        // TODO: 集成告警通知
        // 方案1：发送邮件给管理员
        // 方案2：发送钉钉/企业微信 webhook
        // 方案3：调用短信接口
        // 方案4：推送到监控平台
    }
}
