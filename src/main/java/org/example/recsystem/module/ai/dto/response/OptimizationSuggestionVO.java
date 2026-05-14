package org.example.recsystem.module.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 优化建议VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptimizationSuggestionVO {
    
    private Long optimizationId;
    
    /**
     * 优化类型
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
     * 优化建议列表
     */
    private List<String> suggestions;
    
    /**
     * 是否已采纳
     */
    private Integer isAccepted;
}
