package org.example.recsystem.module.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 安排面试请求（二期功能）
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
public class ScheduleInterviewRequest {
    
    /**
     * 面试时间
     */
    @NotNull(message = "面试时间不能为空")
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
    @NotBlank(message = "面试形式不能为空")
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
}
