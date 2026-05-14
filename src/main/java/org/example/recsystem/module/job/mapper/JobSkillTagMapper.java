package org.example.recsystem.module.job.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.job.entity.JobSkillTag;

import java.util.List;

/**
 * 岗位技能标签Mapper接口
 */
@Mapper
public interface JobSkillTagMapper {
    
    /**
     * 批量插入技能标签
     */
    int batchInsert(@Param("tags") List<JobSkillTag> tags);
    
    /**
     * 根据岗位ID查询技能标签
     */
    List<JobSkillTag> selectByJobId(@Param("jobId") Long jobId);
    
    /**
     * 删除岗位的所有技能标签
     */
    int deleteByJobId(@Param("jobId") Long jobId);
}
