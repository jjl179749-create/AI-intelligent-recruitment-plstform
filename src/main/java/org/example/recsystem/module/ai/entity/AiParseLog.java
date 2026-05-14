package org.example.recsystem.module.ai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI解析日志实体
 */
@Data
public class AiParseLog {
    
    private Long id;
    
    private Long resumeId;
    
    private Long userId;
    
    private String fileUrl;
    
    /**
     * 解析状态：0-待解析，1-解析中，2-解析成功，3-解析失败
     */
    private Integer parseStatus;
    
    private String originalData;
    
    private String parsedData;
    
    private String errorMessage;
    
    private String modelName;
    
    private Integer tokenUsage;
    
    private BigDecimal cost;
    
    private Integer duration;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
