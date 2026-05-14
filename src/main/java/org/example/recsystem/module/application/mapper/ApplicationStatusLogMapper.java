package org.example.recsystem.module.application.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.application.entity.ApplicationStatusLog;

import java.util.List;

/**
 * 投递状态流转日志Mapper接口
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Mapper
public interface ApplicationStatusLogMapper {
    
    /**
     * 插入状态日志
     * 
     * @param log 状态日志
     * @return 影响行数
     */
    int insert(ApplicationStatusLog log);
    
    /**
     * 根据ID查询状态日志
     * 
     * @param id 日志ID
     * @return 状态日志
     */
    ApplicationStatusLog selectById(@Param("id") Long id);
    
    /**
     * 查询投递的状态历史
     * 
     * @param applicationId 投递ID
     * @return 状态日志列表（按时间排序）
     */
    List<ApplicationStatusLog> selectByApplicationId(@Param("applicationId") Long applicationId);
}
