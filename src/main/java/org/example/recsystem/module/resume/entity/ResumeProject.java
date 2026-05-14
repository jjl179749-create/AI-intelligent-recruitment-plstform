package org.example.recsystem.module.resume.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 简历项目经历实体类
 */
@Data
public class ResumeProject implements Serializable {
    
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
     * 项目名称
     */
    private String projectName;
    
    /**
     * 担任角色
     */
    private String role;
    
    /**
     * 开始时间
     */
    private LocalDate startDate;
    
    /**
     * 结束时间
     */
    private LocalDate endDate;
    
    /**
     * 技术栈
     */
    private String techStack;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 个人职责
     */
    private String responsibilities;
    
    /**
     * 项目成果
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
