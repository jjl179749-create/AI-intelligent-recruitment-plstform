package org.example.recsystem.module.user.dto.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 更新企业档案请求DTO
 */
@Data
public class UpdateEnterpriseProfileRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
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
}
