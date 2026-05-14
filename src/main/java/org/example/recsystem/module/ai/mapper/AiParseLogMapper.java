package org.example.recsystem.module.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.ai.entity.AiParseLog;

import java.util.List;

/**
 * AI解析日志Mapper
 */
@Mapper
public interface AiParseLogMapper {
    
    /**
     * 插入解析日志
     */
    int insert(AiParseLog parseLog);
    
    /**
     * 根据ID查询
     */
    AiParseLog selectById(@Param("id") Long id);
    
    /**
     * 更新解析日志
     */
    int updateById(AiParseLog parseLog);
    
    /**
     * 根据简历ID查询解析记录
     */
    List<AiParseLog> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据用户ID查询解析记录
     */
    List<AiParseLog> selectByUserId(@Param("userId") Long userId);
}
