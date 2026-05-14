package org.example.recsystem.module.resume.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.resume.entity.ResumeProject;

import java.util.List;

/**
 * 简历项目经历Mapper接口
 */
@Mapper
public interface ResumeProjectMapper {
    
    /**
     * 插入项目经历
     */
    int insert(ResumeProject project);
    
    /**
     * 批量插入项目经历
     */
    int batchInsert(@Param("projects") List<ResumeProject> projects);
    
    /**
     * 根据简历ID查询项目经历
     */
    List<ResumeProject> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据ID查询项目经历
     */
    ResumeProject selectById(@Param("id") Long id);
    
    /**
     * 更新项目经历
     */
    int updateById(ResumeProject project);
    
    /**
     * 删除项目经历
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 删除简历的所有项目经历
     */
    int deleteByResumeId(@Param("resumeId") Long resumeId);
}
