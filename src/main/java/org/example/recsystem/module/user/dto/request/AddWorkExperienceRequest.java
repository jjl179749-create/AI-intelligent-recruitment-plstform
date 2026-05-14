package org.example.recsystem.module.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 添加工作经历请求DTO
 */
@Data
public class AddWorkExperienceRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空")
    private String company;
    
    /**
     * 职位
     */
    @NotBlank(message = "职位不能为空")
    private String position;
    
    /**
     * 部门
     */
    private String department;
    
    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDate startDate;
    
    /**
     * 结束时间（NULL表示至今）
     */
    private LocalDate endDate;
    
    /**
     * 是否当前工作：0-否，1-是
     */
    private Integer isCurrent = 0;
    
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
    private Integer sortOrder = 0;
}
