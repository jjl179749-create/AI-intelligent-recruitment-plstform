package org.example.recsystem.module.ai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 匹配分析实体
 */
@Data
public class MatchAnalysis {
    
    private Long id;
    
    private Long applicationId;
    
    private Long jobId;
    
    private Long resumeId;
    
    /**
     * 综合匹配度（0-100）
     */
    private BigDecimal overallScore;
    
    /**
     * 技能匹配度
     */
    private BigDecimal skillScore;
    
    /**
     * 经验匹配度
     */
    private BigDecimal experienceScore;
    
    /**
     * 学历匹配度
     */
    private BigDecimal educationScore;
    
    /**
     * 行业匹配度
     */
    private BigDecimal industryScore;
    
    /**
     * 优势分析（JSON格式）
     */
    private String advantages;
    
    /**
     * 劣势分析（JSON格式）
     */
    private String disadvantages;
    
    /**
     * 改进建议（JSON格式）
     */
    private String suggestions;
    
    /**
     * 完整分析报告
     */
    private String analysisReport;
    
    private String modelName;
    
    private Integer tokenUsage;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
