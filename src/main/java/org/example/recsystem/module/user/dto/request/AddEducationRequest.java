package org.example.recsystem.module.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 添加教育经历请求DTO
 */
@Data
public class AddEducationRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 学校名称
     */
    @NotBlank(message = "学校名称不能为空")
    private String school;
    
    /**
     * 专业
     */
    private String major;
    
    /**
     * 学历：本科、硕士、博士等
     */
    private String degree;
    
    /**
     * 入学时间
     */
    @NotNull(message = "入学时间不能为空")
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
    private Integer sortOrder = 0;
}
