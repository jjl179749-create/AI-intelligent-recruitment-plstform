package org.example.recsystem.module.ai.dto.request;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 解析简历请求DTO
 */
@Data
public class ParseResumeRequest {
    
    /**
     * 简历ID
     */
    @NotNull(message = "简历ID不能为空")
    private Long resumeId;
}
