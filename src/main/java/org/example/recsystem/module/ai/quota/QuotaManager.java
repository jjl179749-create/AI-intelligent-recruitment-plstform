package org.example.recsystem.module.ai.quota;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.ai.entity.AiQuota;
import org.example.recsystem.module.ai.mapper.AiQuotaMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

/**
 * AI配额管理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuotaManager {
    
    private final AiQuotaMapper quotaMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String QUOTA_CACHE_KEY = "ai:quota:%d:%s:%s";
    
    /**
     * 检查是否有配额
     */
    public boolean hasQuota(Long userId, String quotaType) {
        String cacheKey = String.format(QUOTA_CACHE_KEY, userId, quotaType, LocalDate.now());
        
        // 先从Redis检查
        Integer usedToday = (Integer) redisTemplate.opsForValue().get(cacheKey);
        if (usedToday != null) {
            AiQuota quota = getOrCreateQuota(userId, quotaType);
            return usedToday < quota.getDailyLimit();
        }
        
        // 从数据库检查
        AiQuota quota = getOrCreateQuota(userId, quotaType);
        
        // 检查是否需要重置
        if (!quota.getLastResetDate().equals(LocalDate.now())) {
            resetQuota(quota);
        }
        
        // 更新缓存
        redisTemplate.opsForValue().set(cacheKey, quota.getUsedToday(), 1, TimeUnit.DAYS);
        
        return quota.getUsedToday() < quota.getDailyLimit();
    }
    
    /**
     * 增加使用次数
     */
    public void incrementUsage(Long userId, String quotaType) {
        String cacheKey = String.format(QUOTA_CACHE_KEY, userId, quotaType, LocalDate.now());
        
        // 更新Redis
        redisTemplate.opsForValue().increment(cacheKey);
        
        // 异步更新数据库
        AiQuota quota = quotaMapper.selectByUserIdAndType(userId, quotaType);
        if (quota != null) {
            quota.setUsedToday(quota.getUsedToday() + 1);
            quota.setTotalUsed(quota.getTotalUsed() + 1);
            quotaMapper.updateById(quota);
        }
    }
    
    /**
     * 获取或创建配额
     */
    private AiQuota getOrCreateQuota(Long userId, String quotaType) {
        AiQuota quota = quotaMapper.selectByUserIdAndType(userId, quotaType);
        
        if (quota == null) {
            quota = new AiQuota();
            quota.setUserId(userId);
            quota.setQuotaType(quotaType);
            quota.setDailyLimit(5); // 默认每日5次
            quota.setUsedToday(0);
            quota.setLastResetDate(LocalDate.now());
            quota.setTotalUsed(0);
            
            quotaMapper.insert(quota);
        }
        
        return quota;
    }
    
    /**
     * 重置配额
     */
    private void resetQuota(AiQuota quota) {
        quota.setUsedToday(0);
        quota.setLastResetDate(LocalDate.now());
        quotaMapper.updateById(quota);
    }
}
