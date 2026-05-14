package org.example.recsystem.module.ai.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 匹配分析请求DTO
 */
@Data
public class AnalyzeMatchRequest {
    
    /**
     * 岗位ID
     */
    @NotNull(message = "岗位ID不能为空")
    private Long jobId;
    
    /**
     * 简历ID
     */
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
    
    /**
     * 投递ID（可选）
     */
    private Long applicationId;
}
