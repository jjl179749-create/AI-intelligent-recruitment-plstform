package org.example.recsystem.module.application.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 投递简历请求DTO
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
public class ApplyJobRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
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
     * 求职信
     */
    private String coverLetter;
}
