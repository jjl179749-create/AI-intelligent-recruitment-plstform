package org.example.recsystem.module.job.dto.response;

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
 * 岗位信息VO（列表项）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 岗位ID
     */
    private Long id;
    
    /**
     * 岗位名称
     */
    private String title;
    
    /**
     * 企业名称
     */
    private String companyName;
    
    /**
     * 工作城市
     */
    private String city;
    
    /**
     * 最低薪资
     */
    private BigDecimal salaryMin;
    
    /**
     * 最高薪资
     */
    private BigDecimal salaryMax;
    
    /**
     * 薪资单位
     */
    private String salaryUnit;
    
    /**
     * 经验要求
     */
    private String experienceRequired;
    
    /**
     * 学历要求
     */
    private String educationRequired;
    
    /**
     * 技能标签列表
     */
    private List<String> skillTags;
    
    /**
     * 岗位标签
     */
    private String tags;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 投递数
     */
    private Integer applyCount;
    
    /**
     * 刷新时间
     */
    private LocalDateTime refreshTime;
    
    /**
     * 截止日期
     */
    private LocalDate deadline;
    
    /**
     * 匹配度分数
     */
    private Double matchScore;
}
