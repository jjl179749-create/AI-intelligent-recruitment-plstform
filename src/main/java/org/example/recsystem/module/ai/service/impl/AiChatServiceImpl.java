package org.example.recsystem.module.ai.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.service.AiChatService;
import org.example.recsystem.module.ai.service.JobKnowledgeService;
import org.example.recsystem.module.ai.service.ResumeKnowledgeService;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * AI智能助手服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {
    
    private final LlmClientFactory llmClientFactory;
    private final ResumeKnowledgeService resumeKnowledgeService;
    private final JobKnowledgeService jobKnowledgeService;
    
    @Override
    public String chat(String message, String context, Long userId) {
        try {
            LlmClient llmClient = llmClientFactory.getClient();
            
            // 根据用户意图获取相关知识库信息
            String knowledgeContext = buildKnowledgeContext(message, userId);
            
            // 构建提示词
            String prompt = buildChatPrompt(message, context, knowledgeContext);
            
            log.info("AI对话提示词长度: {}", prompt.length());
            
            // 调用AI获取回复
            Map<String, Object> aiResponse = llmClient.generateAsJson(prompt, Map.class);
            
            log.info("AI对话响应: {}", aiResponse);
            
            // 提取回复内容
            String reply = (String) aiResponse.getOrDefault("reply", "抱歉，我暂时无法回答这个问题。");
            
            return reply;
            
        } catch (Exception e) {
            log.error("AI对话失败", e);
            throw new BusinessException("AI对话失败: " + e.getMessage());
        }
    }
    
    /**
     * 构建知识库上下文
     */
    private String buildKnowledgeContext(String message, Long userId) {
        StringBuilder knowledge = new StringBuilder();
        
        // 检测用户意图并获取相关知识
        if (message.contains("简历") || message.contains("优化")) {
            // 简历相关：获取用户简历信息
            if (userId != null) {
                String resumeSummary = resumeKnowledgeService.getResumeSummary(userId);
                knowledge.append("\n【用户简历信息】\n").append(resumeSummary).append("\n");
            }
        }
        
        if (message.contains("岗位") || message.contains("推荐") || message.contains("工作")) {
            // 岗位相关：获取热门岗位或推荐岗位
            String skills = extractSkillsFromMessage(message);
            if (skills != null && !skills.isEmpty()) {
                var jobs = jobKnowledgeService.recommendJobsBySkills(skills, 5);
                knowledge.append("\n【推荐岗位】\n").append(jobKnowledgeService.getJobsSummary(jobs)).append("\n");
            } else {
                var hotJobs = jobKnowledgeService.getHotJobs(5);
                knowledge.append("\n【热门岗位】\n").append(jobKnowledgeService.getJobsSummary(hotJobs)).append("\n");
            }
        }
        
        if (message.contains("完整") || message.contains("缺少")) {
            // 简历完整性检查
            if (userId != null) {
                String completeness = resumeKnowledgeService.analyzeResumeCompleteness(userId);
                knowledge.append("\n【简历完整性分析】\n").append(completeness).append("\n");
            }
        }
        
        return knowledge.toString();
    }
    
    /**
     * 从消息中提取技能关键词
     */
    private String extractSkillsFromMessage(String message) {
        // 简单的技能关键词提取（可以扩展为更复杂的NLP处理）
        String[] skillKeywords = {
            "Java", "Python", "JavaScript", "Vue", "React", "Spring",
            "MySQL", "Redis", "前端", "后端", "全栈", "Android", "iOS"
        };
        
        StringBuilder skills = new StringBuilder();
        for (String skill : skillKeywords) {
            if (message.contains(skill)) {
                if (skills.length() > 0) skills.append(",");
                skills.append(skill);
            }
        }
        
        return skills.toString();
    }
    
    /**
     * 构建对话提示词
     */
    private String buildChatPrompt(String message, String context, String knowledgeContext) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一个专业的AI招聘助手，名叫\"小智\"。你的职责是帮助用户优化简历、推荐岗位、提供求职建议。\n\n");
        
        if (knowledgeContext != null && !knowledgeContext.isEmpty()) {
            prompt.append(knowledgeContext).append("\n");
        }
        
        prompt.append("【当前上下文】\n");
        prompt.append(context != null ? context : "用户在系统中浏览").append("\n\n");
        
        prompt.append("【用户问题】\n");
        prompt.append(message).append("\n\n");
        
        prompt.append("【回答要求】\n");
        prompt.append("1. 语气友好、专业、简洁\n");
        prompt.append("2. 根据上下文提供针对性的建议\n");
        prompt.append("3. 如果涉及简历优化，给出具体的改进建议\n");
        prompt.append("4. 如果涉及岗位推荐，询问用户的技能和期望\n");
        prompt.append("5. 如果涉及面试技巧，提供实用的面试建议\n");
        prompt.append("6. 回答长度控制在200字以内\n");
        prompt.append("7. 使用中文回答\n\n");
        
        prompt.append("请以JSON格式返回：\n");
        prompt.append("{\n");
        prompt.append("  \"reply\": \"你的回复内容\"\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }
}
