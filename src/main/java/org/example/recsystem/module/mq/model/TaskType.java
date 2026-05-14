package org.example.recsystem.module.mq.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * RabbitMQ任务类型枚举
 * 定义所有异步任务的类型、队列名称和路由键
 * 
 * @author AI Assistant
 * @date 2026-04-28
 */
@Getter
@AllArgsConstructor
public enum TaskType {
    
    /**
     * 简历AI解析任务
     */
    RESUME_PARSE("RESUME_PARSE", "简历解析", "ai.queue.resume.parse", "routing.resume.parse"),
    
    /**
     * 站内通知发送任务
     */
    NOTIFICATION("NOTIFICATION", "通知发送", "ai.queue.notification", "routing.notification"),
    
    /**
     * 邮件发送任务
     */
    EMAIL_SEND("EMAIL_SEND", "邮件发送", "ai.queue.email", "routing.email"),
    
    /**
     * 短信发送任务
     */
    SMS_SEND("SMS_SEND", "短信发送", "ai.queue.sms", "routing.sms"),
    
    /**
     * 匹配度计算任务
     */
    MATCH_CALCULATE("MATCH_CALCULATE", "匹配度计算", "ai.queue.match", "routing.match"),
    
    /**
     * 数据统计任务
     */
    DATA_STATISTICS("DATA_STATISTICS", "数据统计", "ai.queue.statistics", "routing.statistics"),
    
    /**
     * 岗位推荐更新任务
     */
    JOB_RECOMMEND("JOB_RECOMMEND", "岗位推荐", "ai.queue.recommend", "routing.recommend");
    
    /**
     * 任务类型代码
     */
    private final String code;
    
    /**
     * 任务描述
     */
    private final String description;
    
    /**
     * 队列名称
     */
    private final String queueName;
    
    /**
     * 路由键
     */
    private final String routingKey;
    
    /**
     * 根据代码获取任务类型
     * 
     * @param code 任务类型代码
     * @return 任务类型枚举
     * @throws IllegalArgumentException 如果代码无效
     */
    public static TaskType fromCode(String code) {
        for (TaskType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的任务类型: " + code);
    }
}
