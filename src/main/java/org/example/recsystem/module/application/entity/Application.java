package org.example.recsystem.module.application.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 投递记录实体
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
public class Application implements Serializable {
    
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
     * 求职者ID
     */
    private Long userId;
    
    /**
     * 简历ID
     */
    private Long resumeId;
    
    /**
     * 企业档案ID（关联enterprise_profile.id；冗余自job.company_id，用于快速查询和岗位删除后保留企业信息）
     */
    private Long companyId;
    
    /**
     * 状态：1-已投递，2-已查看，3-待面试，4-面试中，5-已通过，6-已拒绝，7-已撤回
     */
    private Integer status;
    
    /**
     * 求职信
     */
    private String coverLetter;
    
    /**
     * HR备注
     */
    private String hrRemark;
    
    /**
     * 最近一次面试时间（冗余字段，用于快速展示；详细安排见interview_schedule表）
     */
    private LocalDateTime interviewTime;
    
    /**
     * 最近一次面试地点（冗余字段）
     */
    private String interviewLocation;
    
    /**
     * 最近一次面试形式：现场、视频、电话（冗余字段）
     */
    private String interviewForm;
    
    /**
     * 拒绝原因
     */
    private String rejectReason;
    
    /**
     * 匹配度分数（0-100）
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
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer deleted;
    
    // ==================== 非数据库字段 ====================
    
    /**
     * 岗位名称（非数据库字段）
     */
    private String jobTitle;
    
    /**
     * 公司名称（非数据库字段）
     */
    private String companyName;
    
    /**
     * 简历名称（非数据库字段）
     */
    private String resumeName;
    
    /**
     * 求职者姓名（非数据库字段）
     */
    private String applicantName;
}
