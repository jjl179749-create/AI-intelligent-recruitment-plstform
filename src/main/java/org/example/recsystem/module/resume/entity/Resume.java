package org.example.recsystem.module.resume.entity;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 简历实体类
 */
@Data
public class Resume implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 简历ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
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
     * 附件URL（上传的原始文件）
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
     * 状态：0-草稿，1-已完成
     */
    private Integer status;
    
    /**
     * AI解析后的结构化数据（JSON格式）
     */
    private String parsedData;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer deleted;
    
    // ==================== 非数据库字段 ====================
    
    /**
     * 教育经历列表
     */
    private List<ResumeEducation> educations;
    
    /**
     * 工作经历列表
     */
    private List<ResumeWorkExperience> workExperiences;
    
    /**
     * 项目经历列表
     */
    private List<ResumeProject> projects;
    
    /**
     * 技能列表
     */
    private List<ResumeSkill> skills;
    
    /**
     * 证书列表
     */
    private List<ResumeCertificate> certificates;
}
