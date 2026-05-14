package org.example.recsystem.module.job.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.job.entity.JobViewLog;

import java.time.LocalDateTime;

/**
 * 岗位浏览记录Mapper接口
 */
@Mapper
public interface JobViewLogMapper {
    
    /**
     * 插入浏览记录
     */
    int insert(JobViewLog viewLog);
    
    /**
     * 统计某用户某岗位今天的浏览次数
     */
    long countByJobUserAndDate(@Param("jobId") Long jobId,
                               @Param("userId") Long userId,
                               @Param("startTime") LocalDateTime startTime);
}
