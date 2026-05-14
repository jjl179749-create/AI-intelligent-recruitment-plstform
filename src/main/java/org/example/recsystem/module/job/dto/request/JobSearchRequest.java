package org.example.recsystem.module.job.dto.request;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 岗位搜索请求DTO
 */
@Data
public class JobSearchRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 关键词（搜索标题和描述）
     */
    private String keyword;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 最低薪资
     */
    private BigDecimal salaryMin;
    
    /**
     * 最高薪资
     */
    private BigDecimal salaryMax;
    
    /**
     * 经验要求
     */
    private String experienceRequired;
    
    /**
     * 学历要求
     */
    private String educationRequired;
    
    /**
     * 工作类型
     */
    private String jobType;
    
    /**
     * 排序字段：created_at、salary、view_count
     */
    private String sortBy = "created_at";
    
    /**
     * 排序方式：asc/desc
     */
    private String sortOrder = "desc";
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量
     */
    private Integer pageSize = 10;
    
    /**
     * 计算偏移量
     */
    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
