package org.example.recsystem.module.application.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.application.entity.Application;

import java.util.List;
import java.util.Map;

/**
 * 投递记录Mapper接口
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Mapper
public interface ApplicationMapper {
    
    /**
     * 插入投递记录
     * 
     * @param application 投递记录
     * @return 影响行数
     */
    int insert(Application application);
    
    /**
     * 根据ID查询投递记录
     * 
     * @param id 投递ID
     * @return 投递记录
     */
    Application selectById(@Param("id") Long id);
    
    /**
     * 更新投递记录
     * 
     * @param application 投递记录
     * @return 影响行数
     */
    int updateById(Application application);
    
    /**
     * 删除投递记录（逻辑删除）
     * 
     * @param id 投递ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 查询用户的投递列表
     * 
     * @param userId 用户ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 投递记录列表
     */
    List<Application> selectByUserId(@Param("userId") Long userId, 
                                     @Param("offset") Integer offset, 
                                     @Param("pageSize") Integer pageSize);
    
    /**
     * 统计用户的投递总数
     * 
     * @param userId 用户ID
     * @return 总数
     */
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 查询企业收到的投递列表
     * 
     * @param companyId 企业档案ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 投递记录列表
     */
    List<Application> selectByCompanyId(@Param("companyId") Long companyId, 
                                        @Param("offset") Integer offset, 
                                        @Param("pageSize") Integer pageSize);
    
    /**
     * 统计企业收到的投递总数
     * 
     * @param companyId 企业档案ID
     * @return 总数
     */
    long countByCompanyId(@Param("companyId") Long companyId);
    
    /**
     * 查询岗位的投递列表
     * 
     * @param jobId 岗位ID
     * @param offset 偏移量
     * @param pageSize 每页数量
     * @return 投递记录列表
     */
    List<Application> selectByJobId(@Param("jobId") Long jobId, 
                                    @Param("offset") Integer offset, 
                                    @Param("pageSize") Integer pageSize);
    
    /**
     * 统计岗位的投递总数
     * 
     * @param jobId 岗位ID
     * @return 总数
     */
    long countByJobId(@Param("jobId") Long jobId);
    
    /**
     * 检查用户是否已投递该岗位
     * 
     * @param userId 用户ID
     * @param jobId 岗位ID
     * @return 投递记录（null表示未投递）
     */
    Application selectByUserIdAndJobId(@Param("userId") Long userId, @Param("jobId") Long jobId);
    
    /**
     * 统计各状态数量
     * 
     * @param companyId 企业档案ID
     * @return 状态统计列表（包含status和count字段）
     */
    List<Map<String, Object>> countByStatus(@Param("companyId") Long companyId);
}
