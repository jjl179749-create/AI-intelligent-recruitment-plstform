package org.example.recsystem.module.user.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 企业档案实体类
 */
@Data
public class EnterpriseProfile implements Serializable {
    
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
     * 企业名称
     */
    private String companyName;
    
    /**
     * 公司规模：0-20人、20-99人、100-499人、500-999人、1000人以上
     */
    private String companySize;
    
    /**
     * 所属行业
     */
    private String industry;
    
    /**
     * 企业简介
     */
    private String companyIntro;
    
    /**
     * 公司网站
     */
    private String website;
    
    /**
     * 公司地址
     */
    private String address;
    
    /**
     * HR姓名
     */
    private String hrName;
    
    /**
     * HR职位
     */
    private String hrPosition;
    
    /**
     * 认证状态：0-未认证，1-认证中，2-已认证，3-认证失败
     */
    private Integer certificationStatus;
    
    /**
     * 认证材料URL
     */
    private String certificationMaterial;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
