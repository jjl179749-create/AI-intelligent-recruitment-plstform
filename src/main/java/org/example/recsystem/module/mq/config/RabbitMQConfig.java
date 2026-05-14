package org.example.recsystem.module.mq.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 * 
 * @author AI Assistant
 * @date 2026-04-27
 */
@Slf4j
@Configuration
public class RabbitMQConfig {
    
    /**
     * JSON消息转换器
     * 用于将Java对象序列化为JSON格式的消息
     * 
     * 注意：RabbitTemplate.convertAndSend()方法需要此转换器来序列化对象
     * 使用JSON而非Java原生序列化的优势：
     * 1. 人类可读，便于调试
     * 2. 跨语言兼容
     * 3. 版本兼容性好
     * 4. 可在RabbitMQ管理界面查看消息内容
     * 
     * @return Jackson2JsonMessageConverter实例
     */
    @Bean
    public MessageConverter messageConverter() {
        log.info("初始化RabbitMQ JSON消息转换器");
        return new Jackson2JsonMessageConverter();
    }
    
    /**
     * RabbitTemplate配置
     * 用于发送消息到RabbitMQ
     * 
     * @param connectionFactory 连接工厂
     * @param messageConverter 消息转换器
     * @return RabbitTemplate实例
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                        MessageConverter messageConverter) {
        log.info("初始化RabbitTemplate");
        
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        
        // 启用发布确认（Publisher Confirm）
        // 当消息成功到达Exchange时触发
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("消息成功发送到Exchange，correlationData: {}", correlationData);
            } else {
                log.error("消息发送到Exchange失败，cause: {}", cause);
            }
        });
        
        // 启用返回回调（Return Callback）
        // 当消息无法路由到任何Queue时触发
        template.setReturnsCallback(returned -> {
            log.error("消息路由失败 - Exchange: {}, RoutingKey: {}, Message: {}",
                    returned.getExchange(),
                    returned.getRoutingKey(),
                    returned.getMessage());
        });
        
        log.info("RabbitTemplate初始化完成，已启用发布确认和返回回调");
        return template;
    }
    
    /**
     * 监听器容器工厂配置
     * 用于配置消费者的行为
     * 
     * @param connectionFactory 连接工厂
     * @param messageConverter 消息转换器
     * @return SimpleRabbitListenerContainerFactory实例
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {
        
        log.info("初始化RabbitMQ监听器容器工厂");
        
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        
        // 并发配置
        factory.setConcurrentConsumers(5);      // 最小消费者数量
        factory.setMaxConcurrentConsumers(10);  // 最大消费者数量
        
        // 预取数量（每次从队列获取的消息数）
        // 设置为10表示每个消费者最多同时处理10条消息
        factory.setPrefetchCount(10);
        
        // 手动ACK模式
        // 必须在业务逻辑处理完成后手动确认消息
        factory.setAcknowledgeMode(org.springframework.amqp.core.AcknowledgeMode.MANUAL);
        
        // 不重新入队
        // 消息处理失败时不自动重新入队，而是进入死信队列
        factory.setDefaultRequeueRejected(false);
        
        log.info("监听器容器工厂初始化完成 - 并发数: 5-10, 预取数量: 10, ACK模式: MANUAL");
        return factory;
    }
}
