package org.example.recsystem.module.job.entity;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 岗位实体类
 */
@Data
public class Job implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 岗位ID
     */
    private Long id;
    
    /**
     * 企业ID（关联enterprise_profile表的id）
     */
    private Long companyId;
    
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
     * 薪资单位：月、年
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
     * 经验要求：不限、1年以下、1-3年、3-5年、5-10年、10年以上
     */
    private String experienceRequired;
    
    /**
     * 学历要求：不限、大专、本科、硕士、博士
     */
    private String educationRequired;
    
    /**
     * 招聘人数
     */
    private Integer recruitNumber;
    
    /**
     * 工作类型：全职、兼职、实习
     */
    private String jobType;
    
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
     * 创建人ID
     */
    private Long createdBy;
    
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
     * 企业名称（用于展示，不从数据库读取）
     */
    private String companyName;
    
    /**
     * 技能标签列表
     */
    private List<String> skillTags;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 匹配度分数
     */
    private Double matchScore;
}
