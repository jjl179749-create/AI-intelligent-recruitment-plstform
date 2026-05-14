package org.example.recsystem.module.resume.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 简历技能实体类
 */
@Data
public class ResumeSkill implements Serializable {
    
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
     * 技能名称
     */
    private String skillName;
    
    /**
     * 熟练程度：1-了解，2-熟悉，3-精通
     */
    private Integer proficiency;
    
    /**
     * 技能分类：编程语言、框架、数据库、工具等
     */
    private String category;
    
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
