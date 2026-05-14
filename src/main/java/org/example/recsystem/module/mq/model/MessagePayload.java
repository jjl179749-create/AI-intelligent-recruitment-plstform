package org.example.recsystem.module.mq.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * RabbitMQ消息负载类
 * 封装发送到消息队列的数据
 * 
 * @author AI Assistant
 * @date 2026-04-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessagePayload implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 任务ID（唯一标识）
     * 如果为空，生产者会自动生成UUID
     */
    private String taskId;
    
    /**
     * 任务类型代码
     * 对应 TaskType 枚举的 code 字段
     */
    private String taskType;
    
    /**
     * 任务数据
     * 具体的业务数据，以Map形式存储
     */
    private Map<String, Object> data;
    
    /**
     * 当前重试次数
     * 初始值为0，每次重试加1
     */
    @Builder.Default
    private Integer retryCount = 0;
    
    /**
     * 最大重试次数
     * 超过此次数后消息进入死信队列
     */
    @Builder.Default
    private Integer maxRetry = 3;
    
    /**
     * 创建时间戳（毫秒）
     * 如果为空，生产者会自动设置当前时间
     */
    private Long timestamp;
    
    /**
     * 优先级（1-10）
     * 数字越大优先级越高
     * 默认值为5
     */
    @Builder.Default
    private Integer priority = 5;
    
    /**
     * 验证消息是否有效
     * 
     * @return true 如果消息有效
     */
    public boolean isValid() {
        return taskType != null && !taskType.isEmpty() && data != null;
    }
}
