package org.example.recsystem.module.user.entity;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 求职者档案实体类
 */
@Data
public class JobSeekerProfile implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 真实姓名
     */
    private String realName;
    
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
     * 工作年限
     */
    private Integer workYears;
    
    /**
     * 最高学历
     */
    private String educationLevel;
    
    /**
     * 自我介绍
     */
    private String selfIntroduction;
    
    /**
     * 资料完整度：0-不完整，1-完整
     */
    private Integer isComplete;
    
    /**
     * 完整度评分（0-100）
     */
    private Integer completenessScore;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
