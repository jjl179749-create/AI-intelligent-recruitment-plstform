package org.example.recsystem.module.ai.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * AI使用配额实体
 */
@Data
public class AiQuota {
    
    private Long id;
    
    private Long userId;
    
    /**
     * 配额类型：parse-解析，optimize-优化，match-匹配
     */
    private String quotaType;
    
    /**
     * 每日限额
     */
    private Integer dailyLimit;
    
    /**
     * 今日已用
     */
    private Integer usedToday;
    
    /**
     * 上次重置日期
     */
    private LocalDate lastResetDate;
    
    /**
     * 累计使用
     */
    private Integer totalUsed;
    
    private LocalDateTime updatedAt;
}
