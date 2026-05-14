package org.example.recsystem.module.resume.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建简历请求DTO
 */
@Data
public class CreateResumeRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 简历名称
     */
    @NotBlank(message = "简历名称不能为空")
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
    private Integer templateId = 1;
    
    /**
     * 教育经历列表
     */
    private List<EducationDTO> educations;
    
    /**
     * 工作经历列表
     */
    private List<WorkExperienceDTO> workExperiences;
    
    /**
     * 项目经历列表
     */
    private List<ProjectDTO> projects;
    
    /**
     * 技能列表
     */
    private List<SkillDTO> skills;
    
    /**
     * 证书列表
     */
    private List<CertificateDTO> certificates;
    
    /**
     * 教育经历DTO
     */
    @Data
    public static class EducationDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String school;
        private String major;
        private String degree;
        private LocalDate startDate;
        private LocalDate endDate;
        private String gpa;
        private String description;
    }
    
    /**
     * 工作经历DTO
     */
    @Data
    public static class WorkExperienceDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String company;
        private String position;
        private String department;
        private LocalDate startDate;
        private LocalDate endDate;
        private Integer isCurrent;
        private String description;
        private String achievements;
    }
    
    /**
     * 项目经历DTO
     */
    @Data
    public static class ProjectDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String projectName;
        private String role;
        private LocalDate startDate;
        private LocalDate endDate;
        private String techStack;
        private String description;
        private String responsibilities;
        private String achievements;
    }
    
    /**
     * 技能DTO
     */
    @Data
    public static class SkillDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String skillName;
        private Integer proficiency;
        private String category;
    }
    
    /**
     * 证书DTO
     */
    @Data
    public static class CertificateDTO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String certificateName;
        private String issuer;
        private LocalDate issueDate;
        private String certificateNo;
    }
}
