package org.example.recsystem.module.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.dto.response.OptimizationSuggestionVO;
import org.example.recsystem.module.ai.entity.ResumeOptimization;
import org.example.recsystem.module.ai.mapper.ResumeOptimizationMapper;
import org.example.recsystem.module.ai.quota.QuotaManager;
import org.example.recsystem.module.ai.service.ResumeOptimizationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 简历优化服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeOptimizationServiceImpl implements ResumeOptimizationService {
    
    private final ResumeOptimizationMapper optimizationMapper;
    private final QuotaManager quotaManager;
    private final LlmClientFactory llmClientFactory;
    private final ObjectMapper objectMapper;
    
    @Override
    public OptimizationSuggestionVO optimizeResume(Long resumeId, String optimizationType, String content, Long userId) {
        // 验证输入
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("请提供待优化的内容");
        }
        
        try {
            LlmClient llmClient = llmClientFactory.getClient();
            
            // 3. 构建提示词并调用AI
            String prompt = buildOptimizationPrompt(optimizationType, content);
            
            // 调用AI获取优化建议
            Map<String, Object> aiResponse = llmClient.generateAsJson(prompt, Map.class);
            
            // 调试日志
            log.info("AI响应: {}", aiResponse);
            log.info("optimized_content: {}", aiResponse.get("optimized_content"));
            log.info("suggestions: {}", aiResponse.get("suggestions"));
            
            // 3. 构建结果（注意：AI返回的是下划线命名）
            OptimizationSuggestionVO result = OptimizationSuggestionVO.builder()
                .optimizationType(optimizationType)
                .originalContent(content)
                .optimizedContent((String) aiResponse.getOrDefault("optimized_content", content))
                .suggestions((java.util.List<String>) aiResponse.getOrDefault("suggestions", Arrays.asList("请查看优化后的内容")))
                .isAccepted(0)
                .build();
            
            // 3. 保存优化记录
            ResumeOptimization optimization = new ResumeOptimization();
            optimization.setResumeId(resumeId);
            optimization.setUserId(userId);
            optimization.setOptimizationType(optimizationType);
            optimization.setOriginalContent(content);
            optimization.setOptimizedContent(result.getOptimizedContent());
            optimization.setIsAccepted(0);
            optimization.setCreatedAt(LocalDateTime.now());
            
            optimizationMapper.insert(optimization);
            result.setOptimizationId(optimization.getId());
            
            // 4. 更新配额（已禁用）
            // quotaManager.incrementUsage(userId, "optimize");
            
            return result;
            
        } catch (Exception e) {
            log.error("简历优化失败", e);
            throw new BusinessException("简历优化失败: " + e.getMessage());
        }
    }
    
    @Override
    public OptimizationSuggestionVO getOptimization(Long optimizationId) {
        ResumeOptimization optimization = optimizationMapper.selectById(optimizationId);
        if (optimization == null) {
            throw new BusinessException("未找到优化记录");
        }
        
        return OptimizationSuggestionVO.builder()
            .optimizationId(optimization.getId())
            .optimizationType(optimization.getOptimizationType())
            .originalContent(optimization.getOriginalContent())
            .optimizedContent(optimization.getOptimizedContent())
            .isAccepted(optimization.getIsAccepted())
            .build();
    }
    
    @Override
    public void acceptOptimization(Long optimizationId, Long userId) {
        ResumeOptimization optimization = optimizationMapper.selectById(optimizationId);
        if (optimization == null) {
            throw new BusinessException("未找到优化记录");
        }
        
        if (!optimization.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此记录");
        }
        
        optimization.setIsAccepted(1);
        optimizationMapper.updateById(optimization);
    }
    
    /**
     * 构建优化提示词
     */
    private String buildOptimizationPrompt(String optimizationType, String content) {
        String typeDesc = switch (optimizationType) {
            case "completeness" -> "完整性优化：检查并补充缺失的信息";
            case "quality" -> "质量提升：优化表达方式和专业性";
            case "targeted" -> "针对性优化：根据目标岗位定制优化";
            default -> "优化";
        };
        
        return "你是一个专业的简历优化顾问。请对以下内容进行" + typeDesc + "。\n\n" +
            "要求：\n" +
            "1. 保持原意不变\n" +
            "2. 提升专业性和吸引力\n" +
            "3. 使用更精准的词汇\n" +
            "4. 突出亮点和成就\n" +
            "5. 所有字段名使用下划线命名（snake_case）\n\n" +
            "请以JSON格式返回：\n" +
            "{\n" +
            "  \"optimized_content\": \"优化后的内容\",\n" +
            "  \"suggestions\": [\"建议1\", \"建议2\", \"建议3\"]\n" +
            "}\n\n" +
            "待优化内容：\n" + content;
    }
}
