package org.example.recsystem.module.resume.dto.request;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 更新简历请求DTO
 */
@Data
public class UpdateResumeRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 简历名称
     */
    private String name;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;
    
    /**
     * 年龄
     */
    private Integer age;
    
    /**
     * 出生日期
     */
    private LocalDate birthday;
    
    /**
     * 所在城市
     */
    private String city;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 工作年限
     */
    private Integer workYears;
    
    /**
     * 最高学历
     */
    private String educationLevel;
    
    /**
     * 期望最低薪资
     */
    private BigDecimal expectedSalaryMin;
    
    /**
     * 期望最高薪资
     */
    private BigDecimal expectedSalaryMax;
    
    /**
     * 期望工作城市
     */
    private String expectedCity;
    
    /**
     * 期望职位
     */
    private String expectedPosition;
    
    /**
     * 自我介绍
     */
    private String selfIntroduction;
    
    /**
     * 使用的模板ID
     */
    private Integer templateId;
    
    /**
     * 教育经历列表（传null表示不更新）
     */
    private List<CreateResumeRequest.EducationDTO> educations;
    
    /**
     * 工作经历列表（传null表示不更新）
     */
    private List<CreateResumeRequest.WorkExperienceDTO> workExperiences;
    
    /**
     * 项目经历列表（传null表示不更新）
     */
    private List<CreateResumeRequest.ProjectDTO> projects;
    
    /**
     * 技能列表（传null表示不更新）
     */
    private List<CreateResumeRequest.SkillDTO> skills;
    
    /**
     * 证书列表（传null表示不更新）
     */
    private List<CreateResumeRequest.CertificateDTO> certificates;
}
