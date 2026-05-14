package org.example.recsystem.module.application.dto.response;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 投递信息VO（列表展示用）
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
@Builder
public class ApplicationVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 投递ID
     */
    private Long id;
    
    /**
     * 岗位ID
     */
    private Long jobId;
    
    /**
     * 岗位名称
     */
    private String jobTitle;
    
    /**
     * 公司名称
     */
    private String companyName;
    
    /**
     * 简历ID
     */
    private Long resumeId;
    
    /**
     * 简历名称
     */
    private String resumeName;
    
    /**
     * 状态码
     */
    private Integer status;
    
    /**
     * 状态描述
     */
    private String statusDesc;
    
    /**
     * 匹配度分数
     */
    private BigDecimal matchScore;
    
    /**
     * 投递时间
     */
    private LocalDateTime appliedAt;
    
    /**
     * 查看时间
     */
    private LocalDateTime viewedAt;
}
