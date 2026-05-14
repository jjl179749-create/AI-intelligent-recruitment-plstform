package org.example.recsystem.module.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.ai.entity.MatchAnalysis;

import java.util.List;

/**
 * 匹配分析Mapper
 */
@Mapper
public interface MatchAnalysisMapper {
    
    /**
     * 插入匹配分析
     */
    int insert(MatchAnalysis matchAnalysis);
    
    /**
     * 根据ID查询
     */
    MatchAnalysis selectById(@Param("id") Long id);
    
    /**
     * 根据投递ID查询
     */
    MatchAnalysis selectByApplicationId(@Param("applicationId") Long applicationId);
    
    /**
     * 更新匹配分析
     */
    int updateById(MatchAnalysis matchAnalysis);
    
    /**
     * 根据岗位ID查询
     */
    List<MatchAnalysis> selectByJobId(@Param("jobId") Long jobId);
    
    /**
     * 根据简历ID查询
     */
    List<MatchAnalysis> selectByResumeId(@Param("resumeId") Long resumeId);
}
