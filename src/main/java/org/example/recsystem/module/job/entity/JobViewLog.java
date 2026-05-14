package org.example.recsystem.module.job.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 岗位浏览记录实体类
 */
@Data
public class JobViewLog implements Serializable {
    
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
     * 用户ID
     */
    private Long userId;
    
    /**
     * 浏览时间
     */
    private LocalDateTime viewTime;
    
    /**
     * 浏览时长（秒）
     */
    private Integer duration;
}
