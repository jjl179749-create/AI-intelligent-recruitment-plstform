package org.example.recsystem.module.application.dto.response;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 投递详情VO（详情页展示用）
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
@Builder
public class ApplicationDetailVO implements Serializable {
    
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
     * 简历名称
     */
    private String resumeName;
    
    /**
     * 求职者姓名
     */
    private String applicantName;
    
    /**
     * 状态码
     */
    private Integer status;
    
    /**
     * 状态描述
     */
    private String statusDesc;
    
    /**
     * 求职信
     */
    private String coverLetter;
    
    /**
     * HR备注
     */
    private String hrRemark;
    
    /**
     * 面试时间
     */
    private LocalDateTime interviewTime;
    
    /**
     * 面试地点
     */
    private String interviewLocation;
    
    /**
     * 面试形式
     */
    private String interviewForm;
    
    /**
     * 拒绝原因
     */
    private String rejectReason;
    
    /**
     * 投递时间
     */
    private LocalDateTime appliedAt;
    
    /**
     * 查看时间
     */
    private LocalDateTime viewedAt;
    
    /**
     * 状态历史列表
     */
    private List<StatusHistoryItem> statusHistory;
    
    /**
     * 状态历史项
     */
    @Data
    @Builder
    public static class StatusHistoryItem implements Serializable {
        
        private static final long serialVersionUID = 1L;
        
        /**
         * 原状态
         */
        private Integer oldStatus;
        
        /**
         * 新状态
         */
        private Integer newStatus;
        
        /**
         * 状态描述
         */
        private String statusDesc;
        
        /**
         * 操作人ID
         */
        private Long operatorId;
        
        /**
         * 操作人类型
         */
        private Integer operatorType;
        
        /**
         * 备注
         */
        private String remark;
        
        /**
         * 操作时间
         */
        private LocalDateTime createdAt;
    }
}
