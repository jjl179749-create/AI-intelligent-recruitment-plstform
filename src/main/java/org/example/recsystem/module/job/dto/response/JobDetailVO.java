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
 * 岗位详情VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDetailVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 岗位ID
     */
    private Long id;
    
    /**
     * 企业ID
     */
    private Long companyId;
    
    /**
     * HR ID（岗位创建人）
     */
    private Long hrId;
    
    /**
     * 企业名称
     */
    private String companyName;
    
    /**
     * 岗位名称
     */
    private String title;
    
    /**
     * 职位描述
     */
    private String description;
    
    /**
     * 职位要求
     */
    private String requirements;
    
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
     * 工作城市
     */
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
    private Integer recruitNumber;
    
    /**
     * 工作类型
     */
    private String jobType;
    
    /**
     * 岗位福利
     */
    private String welfare;
    
    /**
     * 岗位标签
     */
    private String tags;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 技能标签列表
     */
    private List<String> skillTags;
    
    /**
     * 状态：0-待审核，1-招聘中，2-已下架，3-已结束
     */
    private Integer status;
    
    /**
     * 刷新时间
     */
    private LocalDateTime refreshTime;
    
    /**
     * 浏览量
     */
    private Integer viewCount;
    
    /**
     * 投递数
     */
    private Integer applyCount;
    
    /**
     * 截止日期
     */
    private LocalDate deadline;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 匹配度分数
     */
    private Double matchScore;
}
