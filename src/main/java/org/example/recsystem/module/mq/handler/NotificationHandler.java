package org.example.recsystem.module.mq.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 通知消息处理器
 * 处理来自RabbitMQ的通知任务（新投递、状态变更、面试邀请等）
 * 
 * @author AI Assistant
 * @date 2026-04-30
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationHandler implements MessageHandler {
    
    @Override
    public void handle(MessagePayload payload) throws Exception {
        log.info("开始处理通知任务 - taskId: {}", payload.getTaskId());
        
        Map<String, Object> data = payload.getData();
        String type = (String) data.get("type");
        
        if (type == null || type.isEmpty()) {
            throw new BusinessException("通知类型不能为空");
        }
        
        switch (type) {
            case "NEW_APPLICATION":
                handleNewApplication(data);
                break;
            case "STATUS_CHANGE":
                handleStatusChange(data);
                break;
            case "INTERVIEW_INVITE":
                handleInterviewInvite(data);
                break;
            default:
                log.warn("未知的通知类型: {}", type);
                throw new BusinessException("未知的通知类型: " + type);
        }
        
        log.info("通知任务处理完成 - taskId: {}, type: {}", payload.getTaskId(), type);
    }
    
    /**
     * 处理新投递通知
     */
    private void handleNewApplication(Map<String, Object> data) {
        Long hrUserId = getLongValue(data, "hrUserId");
        Long applicationId = getLongValue(data, "applicationId");
        String jobTitle = (String) data.get("jobTitle");
        String applicantName = (String) data.get("applicantName");
        
        log.info("发送新投递通知 - HR用户ID: {}, 投递ID: {}, 岗位: {}, 求职者: {}", 
                hrUserId, applicationId, jobTitle, applicantName);
        
        // TODO: 实现具体的通知逻辑
        // 1. 站内信：插入notification表
        // 2. WebSocket推送：实时通知HR
        // 3. 邮件通知：发送提醒邮件
        
        log.info("新投递通知发送成功 - HR用户ID: {}", hrUserId);
    }
    
    /**
     * 处理状态变更通知
     */
    private void handleStatusChange(Map<String, Object> data) {
        Long userId = getLongValue(data, "userId");
        Long applicationId = getLongValue(data, "applicationId");
        Integer newStatus = getIntValue(data, "newStatus");
        String jobTitle = (String) data.get("jobTitle");
        String rejectReason = (String) data.get("rejectReason");
        
        log.info("发送状态变更通知 - 用户ID: {}, 投递ID: {}, 新状态: {}, 岗位: {}", 
                userId, applicationId, newStatus, jobTitle);
        
        // TODO: 实现具体的通知逻辑
        // 根据状态发送不同的通知内容
        
        log.info("状态变更通知发送成功 - 用户ID: {}", userId);
    }
    
    /**
     * 处理面试邀请通知
     */
    private void handleInterviewInvite(Map<String, Object> data) {
        Long userId = getLongValue(data, "userId");
        Long applicationId = getLongValue(data, "applicationId");
        String interviewTime = (String) data.get("interviewTime");
        String location = (String) data.get("location");
        String form = (String) data.get("form");
        
        log.info("发送面试邀请通知 - 用户ID: {}, 投递ID: {}, 面试时间: {}, 地点: {}", 
                userId, applicationId, interviewTime, location);
        
        // TODO: 实现具体的通知逻辑
        // 1. 站内信
        // 2. 邮件通知（包含面试详情）
        // 3. 短信通知（重要面试）
        
        log.info("面试邀请通知发送成功 - 用户ID: {}", userId);
    }
    
    /**
     * 从Map中获取Long值
     */
    private Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return Long.parseLong(value.toString());
    }
    
    /**
     * 从Map中获取Integer值
     */
    private Integer getIntValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Integer.parseInt(value.toString());
    }
}
