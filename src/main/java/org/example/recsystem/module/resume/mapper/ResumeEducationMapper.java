package org.example.recsystem.module.resume.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.resume.entity.ResumeEducation;

import java.util.List;

/**
 * 简历教育经历Mapper接口
 */
@Mapper
public interface ResumeEducationMapper {
    
    /**
     * 插入教育经历
     */
    int insert(ResumeEducation education);
    
    /**
     * 批量插入教育经历
     */
    int batchInsert(@Param("educations") List<ResumeEducation> educations);
    
    /**
     * 根据简历ID查询教育经历
     */
    List<ResumeEducation> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据ID查询教育经历
     */
    ResumeEducation selectById(@Param("id") Long id);
    
    /**
     * 更新教育经历
     */
    int updateById(ResumeEducation education);
    
    /**
     * 删除教育经历
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 删除简历的所有教育经历
     */
    int deleteByResumeId(@Param("resumeId") Long resumeId);
}
