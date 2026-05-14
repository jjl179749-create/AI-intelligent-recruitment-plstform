package org.example.recsystem.module.user.mapper;

import org.apache.ibatis.annotations.*;
import org.example.recsystem.module.user.entity.JobSeekerProfile;

/**
 * 求职者档案Mapper接口
 */
@Mapper
public interface JobSeekerProfileMapper {
    
    /**
     * 插入求职者档案
     *
     * @param profile 档案对象
     * @return 影响行数
     */
    int insert(JobSeekerProfile profile);
    
    /**
     * 根据ID查询档案
     *
     * @param id 档案ID
     * @return 档案对象
     */
    @Select("SELECT * FROM job_seeker_profile WHERE id = #{id}")
    JobSeekerProfile selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询档案
     *
     * @param userId 用户ID
     * @return 档案对象
     */
    @Select("SELECT * FROM job_seeker_profile WHERE user_id = #{userId}")
    JobSeekerProfile selectByUserId(@Param("userId") Long userId);
    
    /**
     * 更新档案信息
     *
     * @param profile 档案对象
     * @return 影响行数
     */
    int updateById(JobSeekerProfile profile);
    
    /**
     * 根据用户ID更新档案
     *
     * @param profile 档案对象
     * @return 影响行数
     */
    int updateByUserId(JobSeekerProfile profile);
}
