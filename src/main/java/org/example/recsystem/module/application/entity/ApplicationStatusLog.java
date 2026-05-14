package org.example.recsystem.module.application.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 投递状态流转日志实体
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
public class ApplicationStatusLog implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 投递ID
     */
    private Long applicationId;
    
    /**
     * 原状态
     */
    private Integer oldStatus;
    
    /**
     * 新状态
     */
    private Integer newStatus;
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 操作人类型：1-求职者，2-HR
     */
    private Integer operatorType;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
