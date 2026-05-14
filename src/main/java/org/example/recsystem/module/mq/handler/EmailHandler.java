package org.example.recsystem.module.mq.handler;

import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 邮件消息处理器（预留实现）
 * 处理来自RabbitMQ的邮件发送任务
 * 
 * TODO: 后续集成邮件服务（如JavaMail、SendGrid等）
 * 
 * @author AI Assistant
 * @date 2026-04-30
 */
@Slf4j
@Component
public class EmailHandler implements MessageHandler {
    
    @Override
    public void handle(MessagePayload payload) throws Exception {
        log.info("开始处理邮件发送任务 - taskId: {}", payload.getTaskId());
        
        Map<String, Object> data = payload.getData();
        String to = (String) data.get("to");
        String subject = (String) data.get("subject");
        String content = (String) data.get("content");
        String type = (String) data.get("type");
        
        if (to == null || to.isEmpty()) {
            throw new BusinessException("收件人邮箱不能为空");
        }
        
        if (subject == null || subject.isEmpty()) {
            throw new BusinessException("邮件主题不能为空");
        }
        
        log.info("发送邮件 - 收件人: {}, 主题: {}, 类型: {}", to, subject, type);
        
        // TODO: 实现具体的邮件发送逻辑
        // 方案1：使用 JavaMail Sender
        // 方案2：使用第三方服务（SendGrid、阿里云邮件推送等）
        
        // 模拟发送延迟
        Thread.sleep(100);
        
        log.info("邮件发送成功 - taskId: {}, 收件人: {}", payload.getTaskId(), to);
    }
}
