package org.example.recsystem.module.resume.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.resume.entity.ResumeSkill;

import java.util.List;

/**
 * 简历技能Mapper接口
 */
@Mapper
public interface ResumeSkillMapper {
    
    /**
     * 插入技能
     */
    int insert(ResumeSkill skill);
    
    /**
     * 批量插入技能
     */
    int batchInsert(@Param("skills") List<ResumeSkill> skills);
    
    /**
     * 根据简历ID查询技能
     */
    List<ResumeSkill> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据ID查询技能
     */
    ResumeSkill selectById(@Param("id") Long id);
    
    /**
     * 更新技能
     */
    int updateById(ResumeSkill skill);
    
    /**
     * 删除技能
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 删除简历的所有技能
     */
    int deleteByResumeId(@Param("resumeId") Long resumeId);
}
