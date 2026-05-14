package org.example.recsystem.module.mq.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.dto.response.ParseResultVO;
import org.example.recsystem.module.ai.entity.AiParseLog;
import org.example.recsystem.module.ai.mapper.AiParseLogMapper;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.example.recsystem.module.resume.entity.Resume;
import org.example.recsystem.module.resume.mapper.ResumeMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 简历解析消息处理器
 * 处理来自RabbitMQ的简历解析任务
 * 
 * @author AI Assistant
 * @date 2026-04-29
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResumeParseHandler implements MessageHandler {
    
    private final ResumeMapper resumeMapper;
    private final AiParseLogMapper parseLogMapper;
    private final LlmClientFactory llmClientFactory;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 解析结果缓存key前缀
     */
    private static final String PARSE_RESULT_CACHE_KEY = "ai:parse:result:";
    
    @Override
    public void handle(MessagePayload payload) throws Exception {
        log.info("开始处理简历解析任务 - taskId: {}", payload.getTaskId());
        
        // 1. 从消息中提取参数
        Map<String, Object> data = payload.getData();
        Long resumeId = getLongValue(data, "resumeId");
        Long userId = getLongValue(data, "userId");
        Long logId = getLongValue(data, "logId");
        
        if (resumeId == null || userId == null) {
            throw new BusinessException("消息数据不完整：缺少resumeId或userId");
        }
        
        // 2. 如果logId为空，创建新的解析日志
        if (logId == null) {
            logId = createParseLog(resumeId, userId);
        }
        
        // 3. 执行简历解析
        try {
            long startTime = System.currentTimeMillis();
            
            // 获取LLM客户端
            LlmClient llmClient = llmClientFactory.getClient();
            
            // 从数据库获取完整简历内容
            Resume resume = resumeMapper.selectFullById(resumeId);
            if (resume == null) {
                // 简历不存在是永久性错误，不应该重试
                throw new IllegalArgumentException("简历不存在，resumeId: " + resumeId);
            }
            
            // 构建简历文本
            String resumeText = buildResumeText(resume);
            
            // 构建提示词并调用AI
            String prompt = buildParsePrompt(resumeText);
            ParseResultVO result = llmClient.generateAsJson(prompt, ParseResultVO.class);
            
            // 设置状态
            result.setStatus(2);
            result.setStatusDesc("解析成功");
            
            long duration = System.currentTimeMillis() - startTime;
            
            // 4. 更新解析日志
            updateParseLogSuccess(logId, result, llmClient.getClass().getSimpleName(), 
                    llmClient.getTokenUsage(), duration);
            
            // 5. 缓存结果（24小时）
            String cacheKey = PARSE_RESULT_CACHE_KEY + logId;
            redisTemplate.opsForValue().set(cacheKey, result, 24, TimeUnit.HOURS);
            
            log.info("简历解析成功 - taskId: {}, logId: {}, resumeId: {}, duration: {}ms", 
                    payload.getTaskId(), logId, resumeId, duration);
            
        } catch (Exception e) {
            log.error("简历解析失败 - taskId: {}, resumeId: {}", payload.getTaskId(), resumeId, e);
            
            // 更新为失败状态
            updateParseLogFailure(logId, e.getMessage());
            
            // 抛出异常，触发重试机制
            throw e;
        }
    }
    
    /**
     * 创建解析日志
     */
    private Long createParseLog(Long resumeId, Long userId) {
        AiParseLog parseLog = new AiParseLog();
        parseLog.setResumeId(resumeId);
        parseLog.setUserId(userId);
        parseLog.setParseStatus(1); // 解析中
        parseLog.setCreatedAt(LocalDateTime.now());
        
        parseLogMapper.insert(parseLog);
        return parseLog.getId();
    }
    
    /**
     * 更新解析日志（成功）
     */
    private void updateParseLogSuccess(Long logId, ParseResultVO result, 
                                      String modelName, Integer tokenUsage, long duration) {
        try {
            AiParseLog parseLog = parseLogMapper.selectById(logId);
            if (parseLog != null) {
                parseLog.setParseStatus(2); // 解析成功
                parseLog.setParsedData(objectMapper.writeValueAsString(result));
                parseLog.setModelName(modelName);
                parseLog.setTokenUsage(tokenUsage);
                parseLog.setDuration((int) duration);
                parseLog.setUpdatedAt(LocalDateTime.now());
                
                parseLogMapper.updateById(parseLog);
            }
        } catch (Exception e) {
            log.error("更新解析日志失败 - logId: {}", logId, e);
        }
    }
    
    /**
     * 更新解析日志（失败）
     */
    private void updateParseLogFailure(Long logId, String errorMessage) {
        try {
            AiParseLog parseLog = parseLogMapper.selectById(logId);
            if (parseLog != null) {
                parseLog.setParseStatus(3); // 解析失败
                parseLog.setErrorMessage(errorMessage);
                parseLog.setUpdatedAt(LocalDateTime.now());
                
                parseLogMapper.updateById(parseLog);
            }
        } catch (Exception e) {
            log.error("更新解析日志失败 - logId: {}", logId, e);
        }
    }
    
    /**
     * 构建简历文本
     */
    private String buildResumeText(Resume resume) {
        StringBuilder sb = new StringBuilder();
        
        // 基本信息
        sb.append("姓名：").append(resume.getRealName() != null ? resume.getRealName() : "未填写").append("\n");
        sb.append("电话：").append(resume.getPhone() != null ? resume.getPhone() : "未填写").append("\n");
        sb.append("邮箱：").append(resume.getEmail() != null ? resume.getEmail() : "未填写").append("\n");
        sb.append("城市：").append(resume.getCity() != null ? resume.getCity() : "未填写").append("\n");
        sb.append("工作年限：").append(resume.getWorkYears() != null ? resume.getWorkYears() : 0).append("年\n");
        sb.append("学历：").append(resume.getEducationLevel() != null ? resume.getEducationLevel() : "未填写").append("\n");
        sb.append("自我介绍：").append(resume.getSelfIntroduction() != null ? resume.getSelfIntroduction() : "未填写").append("\n\n");
        
        // TODO: 添加教育经历、工作经历、项目经历、技能等详细信息
        // 注意：selectFullById 应该返回包含这些关联数据的Resume对象
        // 当前实现中，Resume实体可能不包含这些关联数据，需要后续完善
        
        return sb.toString();
    }
    
    /**
     * 构建解析提示词
     */
    private String buildParsePrompt(String resumeText) {
        return "你是一个专业的简历解析AI。请从以下简历文本中提取结构化信息，并以JSON格式返回。\n\n" +
                "要求：\n" +
                "1. 提取姓名、电话、邮箱、城市等基本信息\n" +
                "2. 提取教育经历列表\n" +
                "3. 提取工作经历列表\n" +
                "4. 提取项目经历列表\n" +
                "5. 提取技能清单\n" +
                "6. 如果某些信息不存在，对应字段返回null或空数组\n" +
                "7. 只返回JSON，不要其他内容\n" +
                "8. 所有字段名使用下划线命名（snake_case）\n\n" +
                "简历文本：\n" + resumeText;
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
}
