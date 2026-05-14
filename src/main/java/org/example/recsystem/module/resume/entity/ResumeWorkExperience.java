package org.example.recsystem.module.resume.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 简历工作经历实体类
 */
@Data
public class ResumeWorkExperience implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 简历ID
     */
    private Long resumeId;
    
    /**
     * 公司名称
     */
    private String company;
    
    /**
     * 职位
     */
    private String position;
    
    /**
     * 部门
     */
    private String department;
    
    /**
     * 开始时间
     */
    private LocalDate startDate;
    
    /**
     * 结束时间（NULL表示至今）
     */
    private LocalDate endDate;
    
    /**
     * 是否当前工作：0-否，1-是
     */
    private Integer isCurrent;
    
    /**
     * 工作内容描述
     */
    private String description;
    
    /**
     * 工作业绩
     */
    private String achievements;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
