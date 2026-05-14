package org.example.recsystem.module.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

/**
 * 匹配分析VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchAnalysisVO {
    
    private Long id;
    
    /**
     * 综合匹配度（0-100）
     */
    @JsonProperty("overall_score")
    private BigDecimal overallScore;
    
    /**
     * 技能匹配度
     */
    @JsonProperty("skill_score")
    private BigDecimal skillScore;
    
    /**
     * 经验匹配度
     */
    @JsonProperty("experience_score")
    private BigDecimal experienceScore;
    
    /**
     * 学历匹配度
     */
    @JsonProperty("education_score")
    private BigDecimal educationScore;
    
    /**
     * 行业匹配度
     */
    @JsonProperty("industry_score")
    private BigDecimal industryScore;
    
    /**
     * 优势列表
     */
    private List<String> advantages;
    
    /**
     * 劣势列表
     */
    private List<String> disadvantages;
    
    /**
     * 改进建议
     */
    private List<String> suggestions;
    
    /**
     * 完整分析报告
     */
    private String analysisReport;
}
