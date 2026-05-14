package org.example.recsystem.module.application.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.example.recsystem.module.mq.producer.MessageProducer;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 通知生产者 - 发送异步通知（基于RabbitMQ）
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationProducer {
    
    private final MessageProducer messageProducer;
    
    /**
     * 发送新投递通知给HR
     * 
     * @param hrUserId HR用户ID
     * @param applicationId 投递ID
     * @param jobTitle 岗位名称
     * @param applicantName 求职者姓名
     */
    public void sendNewApplicationNotification(Long hrUserId, Long applicationId, 
                                                String jobTitle, String applicantName) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("type", "NEW_APPLICATION");
            data.put("hrUserId", hrUserId);
            data.put("applicationId", applicationId);
            data.put("jobTitle", jobTitle);
            data.put("applicantName", applicantName);
            
            MessagePayload payload = MessagePayload.builder()
                    .taskType("NOTIFICATION")
                    .data(data)
                    .build();
            
            String taskId = messageProducer.sendMessage(payload);
            log.info("[RabbitMQ] 新投递通知发送成功 - taskId: {}, HR用户ID: {}, 投递ID: {}", 
                    taskId, hrUserId, applicationId);
            
        } catch (Exception e) {
            log.error("[RabbitMQ] 新投递通知发送失败 - HR用户ID: {}, 投递ID: {}", 
                    hrUserId, applicationId, e);
            // 通知失败不影响主流程
        }
    }
    
    /**
     * 发送状态变更通知给求职者
     * 
     * @param applicantUserId 求职者用户ID
     * @param applicationId 投递ID
     * @param newStatus 新状态码
     * @param statusDesc 状态描述
     * @param jobTitle 岗位名称
     */
    public void sendStatusChangeNotification(Long applicantUserId, Long applicationId,
                                              Integer newStatus, String statusDesc,
                                              String jobTitle) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("type", "STATUS_CHANGE");
            data.put("applicantUserId", applicantUserId);
            data.put("applicationId", applicationId);
            data.put("newStatus", newStatus);
            data.put("statusDesc", statusDesc);
            data.put("jobTitle", jobTitle);
            
            MessagePayload payload = MessagePayload.builder()
                    .taskType("NOTIFICATION")
                    .data(data)
                    .build();
            
            String taskId = messageProducer.sendMessage(payload);
            log.info("[RabbitMQ] 状态变更通知发送成功 - taskId: {}, 求职者ID: {}, 投递ID: {}", 
                    taskId, applicantUserId, applicationId);
            
        } catch (Exception e) {
            log.error("[RabbitMQ] 状态变更通知发送失败 - 求职者ID: {}, 投递ID: {}", 
                    applicantUserId, applicationId, e);
            // 通知失败不影响主流程
        }
    }
    
    /**
     * 发送面试安排通知给求职者
     * 
     * @param applicantUserId 求职者用户ID
     * @param applicationId 投递ID
     * @param interviewTime 面试时间
     * @param location 面试地点
     * @param form 面试形式
     */
    public void sendInterviewScheduleNotification(Long applicantUserId, Long applicationId,
                                                   String interviewTime, String location,
                                                   String form) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("type", "INTERVIEW_INVITE");
            data.put("applicantUserId", applicantUserId);
            data.put("applicationId", applicationId);
            data.put("interviewTime", interviewTime);
            data.put("location", location);
            data.put("form", form);
            
            MessagePayload payload = MessagePayload.builder()
                    .taskType("NOTIFICATION")
                    .data(data)
                    .build();
            
            String taskId = messageProducer.sendMessage(payload);
            log.info("[RabbitMQ] 面试安排通知发送成功 - taskId: {}, 求职者ID: {}, 投递ID: {}", 
                    taskId, applicantUserId, applicationId);
            
        } catch (Exception e) {
            log.error("[RabbitMQ] 面试安排通知发送失败 - 求职者ID: {}, 投递ID: {}", 
                    applicantUserId, applicationId, e);
            // 通知失败不影响主流程
        }
    }
}
