package org.example.recsystem.module.ai.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 优化简历请求DTO
 */
@Data
public class OptimizeResumeRequest {
    
    /**
     * 简历ID
     */
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
    
    /**
     * 优化类型：completeness-完整性，quality-质量，targeted-针对性
     */
    @NotBlank(message = "优化类型不能为空")
    private String optimizationType;
    
    /**
     * 待优化的内容（可选，如果不传则优化整个简历）
     */
    private String content;
}
