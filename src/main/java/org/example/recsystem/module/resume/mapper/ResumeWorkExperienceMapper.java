package org.example.recsystem.module.resume.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.resume.entity.ResumeWorkExperience;

import java.util.List;

/**
 * 简历工作经历Mapper接口
 */
@Mapper
public interface ResumeWorkExperienceMapper {
    
    /**
     * 插入工作经历
     */
    int insert(ResumeWorkExperience experience);
    
    /**
     * 批量插入工作经历
     */
    int batchInsert(@Param("experiences") List<ResumeWorkExperience> experiences);
    
    /**
     * 根据简历ID查询工作经历
     */
    List<ResumeWorkExperience> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据ID查询工作经历
     */
    ResumeWorkExperience selectById(@Param("id") Long id);
    
    /**
     * 更新工作经历
     */
    int updateById(ResumeWorkExperience experience);
    
    /**
     * 删除工作经历
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 删除简历的所有工作经历
     */
    int deleteByResumeId(@Param("resumeId") Long resumeId);
}
