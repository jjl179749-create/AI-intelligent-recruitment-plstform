package org.example.recsystem.module.application.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 面试安排实体（二期功能）
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
public class InterviewSchedule implements Serializable {
    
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
     * 面试时间
     */
    private LocalDateTime interviewTime;
    
    /**
     * 预计时长（分钟）
     */
    private Integer duration;
    
    /**
     * 面试地点
     */
    private String location;
    
    /**
     * 面试形式：现场、视频、电话
     */
    private String form;
    
    /**
     * 视频会议链接
     */
    private String meetingLink;
    
    /**
     * 面试官
     */
    private String interviewer;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 备注说明
     */
    private String remark;
    
    /**
     * 状态：1-待确认，2-已确认，3-已完成，4-已取消
     */
    private Integer status;
    
    /**
     * 创建人ID
     */
    private Long createdBy;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
