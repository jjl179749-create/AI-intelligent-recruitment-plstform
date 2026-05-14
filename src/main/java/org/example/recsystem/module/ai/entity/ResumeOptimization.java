package org.example.recsystem.module.ai.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 简历优化记录实体
 */
@Data
public class ResumeOptimization {
    
    private Long id;
    
    private Long resumeId;
    
    private Long userId;
    
    /**
     * 优化类型：completeness-完整性，quality-质量，targeted-针对性
     */
    private String optimizationType;
    
    /**
     * 原始内容
     */
    private String originalContent;
    
    /**
     * 优化后内容
     */
    private String optimizedContent;
    
    /**
     * 优化建议（JSON格式）
     */
    private String suggestions;
    
    /**
     * 是否采纳：0-未采纳，1-已采纳
     */
    private Integer isAccepted;
    
    private String modelName;
    
    private Integer tokenUsage;
    
    private LocalDateTime createdAt;
}
