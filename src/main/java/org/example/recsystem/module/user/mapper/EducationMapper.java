package org.example.recsystem.module.user.mapper;

import org.apache.ibatis.annotations.*;
import org.example.recsystem.module.user.entity.Education;

import java.util.List;

/**
 * 教育经历Mapper接口
 */
@Mapper
public interface EducationMapper {
    
    /**
     * 插入教育经历
     *
     * @param education 教育经历对象
     * @return 影响行数
     */
    int insert(Education education);
    
    /**
     * 根据ID查询教育经历
     *
     * @param id 教育经历ID
     * @return 教育经历对象
     */
    @Select("SELECT * FROM education WHERE id = #{id}")
    Education selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询教育经历列表（按排序）
     *
     * @param userId 用户ID
     * @return 教育经历列表
     */
    @Select("SELECT * FROM education WHERE user_id = #{userId} ORDER BY sort_order ASC, created_at DESC")
    List<Education> selectByUserIdOrderBySort(@Param("userId") Long userId);
    
    /**
     * 更新教育经历
     *
     * @param education 教育经历对象
     * @return 影响行数
     */
    int updateById(Education education);
    
    /**
     * 根据ID删除教育经历
     *
     * @param id 教育经历ID
     * @return 影响行数
     */
    @Delete("DELETE FROM education WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据用户ID删除所有教育经历
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM education WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
