package org.example.recsystem.module.job.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 岗位技能标签实体类
 */
@Data
public class JobSkillTag implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 岗位ID
     */
    private Long jobId;
    
    /**
     * 技能名称
     */
    private String skillName;
    
    /**
     * 重要程度：1-一般，2-重要，3-必须
     */
    private Integer importance;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
