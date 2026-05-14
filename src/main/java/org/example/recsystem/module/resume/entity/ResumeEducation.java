package org.example.recsystem.module.resume.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 简历教育经历实体类
 */
@Data
public class ResumeEducation implements Serializable {
    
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
     * 学校名称
     */
    private String school;
    
    /**
     * 专业
     */
    private String major;
    
    /**
     * 学历：大专、本科、硕士、博士
     */
    private String degree;
    
    /**
     * 入学时间
     */
    private LocalDate startDate;
    
    /**
     * 毕业时间
     */
    private LocalDate endDate;
    
    /**
     * GPA
     */
    private String gpa;
    
    /**
     * 描述
     */
    private String description;
    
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
