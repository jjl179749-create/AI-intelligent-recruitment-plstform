package org.example.recsystem.module.ai.processor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.dto.response.MatchAnalysisVO;
import org.springframework.stereotype.Component;

/**
 * 匹配分析器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchAnalyzer {
    
    private final LlmClientFactory llmClientFactory;
    
    /**
     * 分析人岗匹配度
     */
    public MatchAnalysisVO analyzeMatch(String jobDescription, String resumeContent) {
        String prompt = buildMatchAnalysisPrompt(jobDescription, resumeContent);
        
        LlmClient llmClient = llmClientFactory.getClient();
        return llmClient.generateAsJson(prompt, MatchAnalysisVO.class);
    }
    
    /**
     * 构建匹配分析提示词
     */
    private String buildMatchAnalysisPrompt(String jobDesc, String resume) {
        return String.format(
            "你是一个专业的招聘顾问。请分析以下求职者简历与岗位的匹配度。\n\n" +
            "岗位要求：\n%s\n\n" +
            "求职者简历：\n%s\n\n" +
            "请从以下维度进行分析（满分100分）：\n" +
            "1. 技能匹配度\n" +
            "2. 经验匹配度\n" +
            "3. 学历匹配度\n" +
            "4. 行业匹配度\n" +
            "5. 综合匹配度\n\n" +
            "并列出：\n" +
            "- 优势：至少3条\n" +
            "- 劣势：至少2条\n" +
            "- 改进建议：至少3条\n\n" +
            "返回JSON格式（所有字段名使用下划线命名）：\n" +
            "{\n" +
            "  \"overall_score\": 85.5,\n" +
            "  \"skill_score\": 90,\n" +
            "  \"experience_score\": 80,\n" +
            "  \"education_score\": 85,\n" +
            "  \"industry_score\": 75,\n" +
            "  \"advantages\": [\"优势1\", \"优势2\"],\n" +
            "  \"disadvantages\": [\"劣势1\"],\n" +
            "  \"suggestions\": [\"建议1\"]\n" +
            "}",
            jobDesc, resume
        );
    }
}
