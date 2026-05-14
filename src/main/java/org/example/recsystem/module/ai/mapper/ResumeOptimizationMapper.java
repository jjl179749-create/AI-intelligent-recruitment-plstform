package org.example.recsystem.module.ai.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.ai.entity.ResumeOptimization;

import java.util.List;

/**
 * 简历优化记录Mapper
 */
@Mapper
public interface ResumeOptimizationMapper {
    
    /**
     * 插入优化记录
     */
    int insert(ResumeOptimization optimization);
    
    /**
     * 根据ID查询
     */
    ResumeOptimization selectById(@Param("id") Long id);
    
    /**
     * 更新优化记录
     */
    int updateById(ResumeOptimization optimization);
    
    /**
     * 根据简历ID查询
     */
    List<ResumeOptimization> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据用户ID查询
     */
    List<ResumeOptimization> selectByUserId(@Param("userId") Long userId);
}
