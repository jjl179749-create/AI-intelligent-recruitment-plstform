package org.example.recsystem.module.resume.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 简历证书实体类
 */
@Data
public class ResumeCertificate implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 简历ID
     */
    private Long resumeId;
    
    /**
     * 证书名称
     */
    private String certificateName;
    
    /**
     * 颁发机构
     */
    private String issuer;
    
    /**
     * 获得时间
     */
    private LocalDate issueDate;
    
    /**
     * 证书编号
     */
    private String certificateNo;
    
    /**
     * 证书附件URL
     */
    private String attachmentUrl;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
