package org.example.recsystem.module.job.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建岗位请求DTO
 */
@Data
public class CreateJobRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 岗位名称
     */
    @NotBlank(message = "岗位名称不能为空")
    @Size(max = 100, message = "岗位名称不能超过100个字符")
    private String title;
    
    /**
     * 职位描述
     */
    @NotBlank(message = "职位描述不能为空")
    private String description;
    
    /**
     * 职位要求
     */
    @NotBlank(message = "职位要求不能为空")
    private String requirements;
    
    /**
     * 最低薪资
     */
    @NotNull(message = "最低薪资不能为空")
    @DecimalMin(value = "0", message = "最低薪资不能小于0")
    private BigDecimal salaryMin;
    
    /**
     * 最高薪资
     */
    @NotNull(message = "最高薪资不能为空")
    @DecimalMin(value = "0", message = "最高薪资不能小于0")
    private BigDecimal salaryMax;
    
    /**
     * 薪资单位：月、年
     */
    private String salaryUnit = "月";
    
    /**
     * 工作城市
     */
    @NotBlank(message = "工作城市不能为空")
    private String city;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 经验要求
     */
    private String experienceRequired;
    
    /**
     * 学历要求
     */
    private String educationRequired;
    
    /**
     * 招聘人数
     */
    @Min(value = 1, message = "招聘人数至少为1")
    private Integer recruitNumber = 1;
    
    /**
     * 工作类型：全职、兼职、实习
     */
    private String jobType = "全职";
    
    /**
     * 岗位福利，多个用逗号分隔
     */
    private String welfare;
    
    /**
     * 岗位标签，多个用逗号分隔
     */
    private String tags;
    
    /**
     * 岗位分类ID
     */
    private Long categoryId;
    
    /**
     * 技能标签列表
     */
    private List<String> skillTags;
    
    /**
     * 截止日期
     */
    private LocalDate deadline;
}
