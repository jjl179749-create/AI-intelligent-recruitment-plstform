package org.example.recsystem.module.application.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.application.entity.InterviewSchedule;

import java.util.List;

/**
 * 面试安排Mapper接口（二期功能）
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Mapper
public interface InterviewScheduleMapper {
    
    /**
     * 插入面试安排
     * 
     * @param schedule 面试安排
     * @return 影响行数
     */
    int insert(InterviewSchedule schedule);
    
    /**
     * 根据ID查询面试安排
     * 
     * @param id 面试安排ID
     * @return 面试安排
     */
    InterviewSchedule selectById(@Param("id") Long id);
    
    /**
     * 更新面试安排
     * 
     * @param schedule 面试安排
     * @return 影响行数
     */
    int updateById(InterviewSchedule schedule);
    
    /**
     * 删除面试安排
     * 
     * @param id 面试安排ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 查询投递的面试安排
     * 
     * @param applicationId 投递ID
     * @return 面试安排列表
     */
    List<InterviewSchedule> selectByApplicationId(@Param("applicationId") Long applicationId);
}
