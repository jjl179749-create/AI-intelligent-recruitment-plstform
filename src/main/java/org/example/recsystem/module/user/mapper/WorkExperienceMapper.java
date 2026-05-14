package org.example.recsystem.module.user.mapper;

import org.apache.ibatis.annotations.*;
import org.example.recsystem.module.user.entity.WorkExperience;

import java.util.List;

/**
 * 工作经历Mapper接口
 */
@Mapper
public interface WorkExperienceMapper {
    
    /**
     * 插入工作经历
     *
     * @param workExperience 工作经历对象
     * @return 影响行数
     */
    int insert(WorkExperience workExperience);
    
    /**
     * 根据ID查询工作经历
     *
     * @param id 工作经历ID
     * @return 工作经历对象
     */
    @Select("SELECT * FROM work_experience WHERE id = #{id}")
    WorkExperience selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询工作经历列表（按排序）
     *
     * @param userId 用户ID
     * @return 工作经历列表
     */
    @Select("SELECT * FROM work_experience WHERE user_id = #{userId} ORDER BY sort_order ASC, created_at DESC")
    List<WorkExperience> selectByUserIdOrderBySort(@Param("userId") Long userId);
    
    /**
     * 更新工作经历
     *
     * @param workExperience 工作经历对象
     * @return 影响行数
     */
    int updateById(WorkExperience workExperience);
    
    /**
     * 根据ID删除工作经历
     *
     * @param id 工作经历ID
     * @return 影响行数
     */
    @Delete("DELETE FROM work_experience WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据用户ID删除所有工作经历
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM work_experience WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
