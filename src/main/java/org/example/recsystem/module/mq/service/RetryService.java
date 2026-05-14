package org.example.recsystem.module.mq.service;

import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.stereotype.Service;

/**
 * 重试服务
 * 负责记录重试日志和管理消息重试
 * 
 * 注意：RabbitMQ 的重试机制由消费者通过 basicNack(requeue=true) 实现
 * 此服务主要用于记录重试历史和提供监控数据
 * 
 * @author AI Assistant
 * @date 2026-05-01
 */
@Slf4j
@Service
public class RetryService {
    
    /**
     * 记录重试日志
     * 
     * @param payload 消息负载
     * @param errorMessage 错误信息
     */
    public void logRetry(MessagePayload payload, String errorMessage) {
        if (payload == null) {
            log.warn("消息负载为空，无法记录重试日志");
            return;
        }
        
        Integer retryCount = payload.getRetryCount() != null ? payload.getRetryCount() : 0;
        Integer maxRetry = payload.getMaxRetry() != null ? payload.getMaxRetry() : 3;
        
        log.warn("========== 消息重试记录 ==========");
        log.warn("任务ID: {}", payload.getTaskId());
        log.warn("任务类型: {}", payload.getTaskType());
        log.warn("重试次数: {}/{}", retryCount, maxRetry);
        log.warn("错误信息: {}", errorMessage);
        log.warn("时间戳: {}", payload.getTimestamp());
        log.warn("====================================");
        
        // TODO: 后续可以将重试记录存储到数据库
        // 1. 创建 mq_retry_log 表
        // 2. 插入重试记录
        // 3. 用于后续分析和监控
    }
    
    /**
     * 获取剩余重试次数
     * 
     * @param payload 消息负载
     * @return 剩余重试次数
     */
    public int getRemainingRetries(MessagePayload payload) {
        if (payload == null) {
            return 0;
        }
        
        Integer retryCount = payload.getRetryCount() != null ? payload.getRetryCount() : 0;
        Integer maxRetry = payload.getMaxRetry() != null ? payload.getMaxRetry() : 3;
        
        return Math.max(0, maxRetry - retryCount);
    }
    
    /**
     * 判断是否可以重试
     * 
     * @param payload 消息负载
     * @return true 如果可以重试
     */
    public boolean canRetry(MessagePayload payload) {
        return getRemainingRetries(payload) > 0;
    }
}
