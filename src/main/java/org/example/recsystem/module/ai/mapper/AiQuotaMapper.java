package org.example.recsystem.module.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.ai.entity.AiQuota;

/**
 * AI配额Mapper
 */
@Mapper
public interface AiQuotaMapper {
    
    /**
     * 插入配额
     */
    int insert(AiQuota quota);
    
    /**
     * 根据ID查询
     */
    AiQuota selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID和类型查询
     */
    AiQuota selectByUserIdAndType(@Param("userId") Long userId, @Param("quotaType") String quotaType);
    
    /**
     * 更新配额
     */
    int updateById(AiQuota quota);
}
