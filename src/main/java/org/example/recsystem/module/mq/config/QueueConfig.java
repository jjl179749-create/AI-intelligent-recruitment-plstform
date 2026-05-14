package org.example.recsystem.module.mq.config;

import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.MqConstants;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ队列配置类
 * 定义所有队列、交换机和绑定关系
 * 
 * @author AI Assistant
 * @date 2026-04-27
 */
@Slf4j
@Configuration
public class QueueConfig {
    
    // ==================== 交换机定义 ====================
    
    /**
     * 直连交换机
     * 用于精确路由匹配
     */
    @Bean
    public DirectExchange directExchange() {
        log.info("创建直连交换机: {}", MqConstants.EXCHANGE_DIRECT);
        return new DirectExchange(MqConstants.EXCHANGE_DIRECT, true, false);
    }
    
    /**
     * 主题交换机（预留）
     * 用于模式匹配路由
     */
    @Bean
    public TopicExchange topicExchange() {
        log.info("创建主题交换机: {}", MqConstants.EXCHANGE_TOPIC);
        return new TopicExchange(MqConstants.EXCHANGE_TOPIC, true, false);
    }
    
    /**
     * 死信交换机
     * 用于接收处理失败的消息
     */
    @Bean
    public DirectExchange deadLetterExchange() {
        log.info("创建死信交换机: {}", MqConstants.EXCHANGE_DEAD_LETTER);
        return new DirectExchange(MqConstants.EXCHANGE_DEAD_LETTER, true, false);
    }
    
    // ==================== 队列定义 ====================
    
    /**
     * 简历解析队列
     * 配置死信队列，处理失败的消息会转发到死信队列
     */
    @Bean
    public Queue resumeParseQueue() {
        log.info("创建简历解析队列: {}", MqConstants.QUEUE_RESUME_PARSE);
        return QueueBuilder.durable(MqConstants.QUEUE_RESUME_PARSE)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 通知发送队列
     */
    @Bean
    public Queue notificationQueue() {
        log.info("创建通知发送队列: {}", MqConstants.QUEUE_NOTIFICATION);
        return QueueBuilder.durable(MqConstants.QUEUE_NOTIFICATION)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 邮件发送队列
     */
    @Bean
    public Queue emailQueue() {
        log.info("创建邮件发送队列: {}", MqConstants.QUEUE_EMAIL);
        return QueueBuilder.durable(MqConstants.QUEUE_EMAIL)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 短信发送队列
     */
    @Bean
    public Queue smsQueue() {
        log.info("创建短信发送队列: {}", MqConstants.QUEUE_SMS);
        return QueueBuilder.durable(MqConstants.QUEUE_SMS)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 匹配度计算队列
     */
    @Bean
    public Queue matchQueue() {
        log.info("创建匹配度计算队列: {}", MqConstants.QUEUE_MATCH);
        return QueueBuilder.durable(MqConstants.QUEUE_MATCH)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 数据统计队列
     */
    @Bean
    public Queue statisticsQueue() {
        log.info("创建数据统计队列: {}", MqConstants.QUEUE_STATISTICS);
        return QueueBuilder.durable(MqConstants.QUEUE_STATISTICS)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 岗位推荐队列
     */
    @Bean
    public Queue recommendQueue() {
        log.info("创建岗位推荐队列: {}", MqConstants.QUEUE_RECOMMEND);
        return QueueBuilder.durable(MqConstants.QUEUE_RECOMMEND)
                .withArgument("x-dead-letter-exchange", MqConstants.EXCHANGE_DEAD_LETTER)
                .withArgument("x-dead-letter-routing-key", MqConstants.ROUTING_KEY_DEAD_LETTER)
                .build();
    }
    
    /**
     * 死信队列
     * 接收所有处理失败的消息
     */
    @Bean
    public Queue deadLetterQueue() {
        log.info("创建死信队列: {}", MqConstants.QUEUE_DEAD_LETTER);
        return QueueBuilder.durable(MqConstants.QUEUE_DEAD_LETTER).build();
    }
    
    // ==================== 绑定关系定义 ====================
    
    /**
     * 绑定：简历解析队列 -> 直连交换机
     */
    @Bean
    public Binding resumeParseBinding(Queue resumeParseQueue, DirectExchange directExchange) {
        log.info("绑定简历解析队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_RESUME_PARSE);
        return BindingBuilder.bind(resumeParseQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_RESUME_PARSE);
    }
    
    /**
     * 绑定：通知队列 -> 直连交换机
     */
    @Bean
    public Binding notificationBinding(Queue notificationQueue, DirectExchange directExchange) {
        log.info("绑定通知队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_NOTIFICATION);
        return BindingBuilder.bind(notificationQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_NOTIFICATION);
    }
    
    /**
     * 绑定：邮件队列 -> 直连交换机
     */
    @Bean
    public Binding emailBinding(Queue emailQueue, DirectExchange directExchange) {
        log.info("绑定邮件队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_EMAIL);
        return BindingBuilder.bind(emailQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_EMAIL);
    }
    
    /**
     * 绑定：短信队列 -> 直连交换机
     */
    @Bean
    public Binding smsBinding(Queue smsQueue, DirectExchange directExchange) {
        log.info("绑定短信队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_SMS);
        return BindingBuilder.bind(smsQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_SMS);
    }
    
    /**
     * 绑定：匹配度队列 -> 直连交换机
     */
    @Bean
    public Binding matchBinding(Queue matchQueue, DirectExchange directExchange) {
        log.info("绑定匹配度队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_MATCH);
        return BindingBuilder.bind(matchQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_MATCH);
    }
    
    /**
     * 绑定：统计队列 -> 直连交换机
     */
    @Bean
    public Binding statisticsBinding(Queue statisticsQueue, DirectExchange directExchange) {
        log.info("绑定统计队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_STATISTICS);
        return BindingBuilder.bind(statisticsQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_STATISTICS);
    }
    
    /**
     * 绑定：推荐队列 -> 直连交换机
     */
    @Bean
    public Binding recommendBinding(Queue recommendQueue, DirectExchange directExchange) {
        log.info("绑定推荐队列到直连交换机，路由键: {}", MqConstants.ROUTING_KEY_RECOMMEND);
        return BindingBuilder.bind(recommendQueue)
                .to(directExchange)
                .with(MqConstants.ROUTING_KEY_RECOMMEND);
    }
    
    /**
     * 绑定：死信队列 -> 死信交换机
     */
    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        log.info("绑定死信队列到死信交换机，路由键: {}", MqConstants.ROUTING_KEY_DEAD_LETTER);
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(MqConstants.ROUTING_KEY_DEAD_LETTER);
    }
}
