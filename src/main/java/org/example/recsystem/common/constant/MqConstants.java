package org.example.recsystem.common.constant;

/**
 * RabbitMQ消息队列常量类
 * 
 * @author AI Assistant
 * @date 2026-04-27
 */
public class MqConstants {
    
    /**
     * 交换机名称前缀
     */
    public static final String EXCHANGE_PREFIX = "ai.exchange.";
    
    /**
     * 队列名称前缀
     */
    public static final String QUEUE_PREFIX = "ai.queue.";
    
    /**
     * 路由键前缀
     */
    public static final String ROUTING_KEY_PREFIX = "routing.";
    
    /**
     * 直连交换机
     */
    public static final String EXCHANGE_DIRECT = EXCHANGE_PREFIX + "direct";
    
    /**
     * 主题交换机
     */
    public static final String EXCHANGE_TOPIC = EXCHANGE_PREFIX + "topic";
    
    /**
     * 死信交换机
     */
    public static final String EXCHANGE_DEAD_LETTER = EXCHANGE_PREFIX + "dead.letter";
    
    /**
     * 简历解析队列
     */
    public static final String QUEUE_RESUME_PARSE = QUEUE_PREFIX + "resume.parse";
    public static final String ROUTING_KEY_RESUME_PARSE = ROUTING_KEY_PREFIX + "resume.parse";
    
    /**
     * 通知发送队列
     */
    public static final String QUEUE_NOTIFICATION = QUEUE_PREFIX + "notification";
    public static final String ROUTING_KEY_NOTIFICATION = ROUTING_KEY_PREFIX + "notification";
    
    /**
     * 邮件发送队列
     */
    public static final String QUEUE_EMAIL = QUEUE_PREFIX + "email";
    public static final String ROUTING_KEY_EMAIL = ROUTING_KEY_PREFIX + "email";
    
    /**
     * 短信发送队列
     */
    public static final String QUEUE_SMS = QUEUE_PREFIX + "sms";
    public static final String ROUTING_KEY_SMS = ROUTING_KEY_PREFIX + "sms";
    
    /**
     * 匹配度计算队列
     */
    public static final String QUEUE_MATCH = QUEUE_PREFIX + "match";
    public static final String ROUTING_KEY_MATCH = ROUTING_KEY_PREFIX + "match";
    
    /**
     * 数据统计队列
     */
    public static final String QUEUE_STATISTICS = QUEUE_PREFIX + "statistics";
    public static final String ROUTING_KEY_STATISTICS = ROUTING_KEY_PREFIX + "statistics";
    
    /**
     * 岗位推荐队列
     */
    public static final String QUEUE_RECOMMEND = QUEUE_PREFIX + "recommend";
    public static final String ROUTING_KEY_RECOMMEND = ROUTING_KEY_PREFIX + "recommend";
    
    /**
     * 死信队列
     */
    public static final String QUEUE_DEAD_LETTER = QUEUE_PREFIX + "dead.letter";
    public static final String ROUTING_KEY_DEAD_LETTER = ROUTING_KEY_PREFIX + "dead.letter";
    
    /**
     * 默认最大重试次数
     */
    public static final int DEFAULT_MAX_RETRY = 3;
    
    /**
     * 默认批量处理数量
     */
    public static final int DEFAULT_BATCH_SIZE = 10;
    
    /**
     * 消息属性Key
     */
    public static class MessageKeys {
        public static final String TASK_ID = "taskId";
        public static final String TASK_TYPE = "taskType";
        public static final String DATA = "data";
        public static final String RETRY_COUNT = "retryCount";
        public static final String MAX_RETRY = "maxRetry";
        public static final String TIMESTAMP = "timestamp";
        public static final String PRIORITY = "priority";
    }
    
    /**
     * 任务类型
     */
    public static class TaskType {
        public static final String RESUME_PARSE = "RESUME_PARSE";
        public static final String NOTIFICATION = "NOTIFICATION";
        public static final String EMAIL_SEND = "EMAIL_SEND";
        public static final String SMS_SEND = "SMS_SEND";
        public static final String MATCH_CALCULATE = "MATCH_CALCULATE";
        public static final String DATA_STATISTICS = "DATA_STATISTICS";
        public static final String JOB_RECOMMEND = "JOB_RECOMMEND";
    }
}
