package org.example.recsystem.module.job.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.job.dto.request.JobSearchRequest;
import org.example.recsystem.module.job.entity.Job;

import java.util.List;

/**
 * 岗位Mapper接口
 */
@Mapper
public interface JobMapper {
    
    /**
     * 插入岗位
     */
    int insert(Job job);
    
    /**
     * 根据ID查询岗位
     */
    Job selectById(@Param("id") Long id);
    
    /**
     * 更新岗位
     */
    int updateById(Job job);
    
    /**
     * 删除岗位（逻辑删除）
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 分页搜索岗位
     */
    List<Job> searchJobs(@Param("request") JobSearchRequest request, 
                         @Param("offset") Integer offset, 
                         @Param("limit") Integer limit);
    
    /**
     * 搜索岗位总数
     */
    long countSearchJobs(@Param("request") JobSearchRequest request);
    
    /**
     * 增加浏览量
     */
    int incrementViewCount(@Param("jobId") Long jobId);
    
    /**
     * 增加投递数
     */
    int incrementApplyCount(@Param("jobId") Long jobId);
    
    /**
     * 获取热门岗位
     */
    List<Job> getHotJobs(@Param("limit") Integer limit);
    
    /**
     * 根据技能标签搜索岗位
     */
    List<Job> searchBySkills(@Param("skills") List<String> skills, @Param("limit") Integer limit);
    
    /**
     * 获取企业发布的岗位列表
     */
    List<Job> selectByCompanyId(@Param("companyId") Long companyId,
                                @Param("offset") Integer offset,
                                @Param("limit") Integer limit);
    
    /**
     * 统计企业岗位数量
     */
    long countByCompanyId(@Param("companyId") Long companyId);
}
