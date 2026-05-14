package org.example.recsystem.module.resume.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 简历详情VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeDetailVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 简历ID
     */
    private Long id;
    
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
     * 头像URL
     */
    private String avatar;
    
    /**
     * 附件URL
     */
    private String attachmentUrl;
    
    /**
     * 使用的模板ID
     */
    private Integer templateId;
    
    /**
     * 是否默认简历：0-否，1-是
     */
    private Integer isDefault;
    
    /**
     * 完整度评分（0-100）
     */
    private Integer completenessScore;
    
    /**
     * 教育经历列表
     */
    private List<EducationVO> educations;
    
    /**
     * 工作经历列表
     */
    private List<WorkExperienceVO> workExperiences;
    
    /**
     * 项目经历列表
     */
    private List<ProjectVO> projects;
    
    /**
     * 技能列表
     */
    private List<SkillVO> skills;
    
    /**
     * 证书列表
     */
    private List<CertificateVO> certificates;
    
    /**
     * 教育经历VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EducationVO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long id;
        private String school;
        private String major;
        private String degree;
        private LocalDate startDate;
        private LocalDate endDate;
        private String gpa;
        private String description;
    }
    
    /**
     * 工作经历VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkExperienceVO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long id;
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
     * 项目经历VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectVO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long id;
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
     * 技能VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillVO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long id;
        private String skillName;
        private Integer proficiency;
        private String category;
    }
    
    /**
     * 证书VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CertificateVO implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Long id;
        private String certificateName;
        private String issuer;
        private LocalDate issueDate;
        private String certificateNo;
    }
}
