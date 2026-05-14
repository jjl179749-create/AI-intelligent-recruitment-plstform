package org.example.recsystem.module.job.service;

import org.example.recsystem.module.job.dto.request.CreateJobRequest;
import org.example.recsystem.module.job.dto.request.JobSearchRequest;
import org.example.recsystem.module.job.dto.request.UpdateJobRequest;
import org.example.recsystem.module.job.dto.response.JobDetailVO;
import org.example.recsystem.module.job.dto.response.JobVO;

import java.util.List;

/**
 * 岗位服务接口
 */
public interface JobService {
    
    /**
     * 创建岗位
     *
     * @param request 创建请求
     * @param userId 用户ID
     * @return 岗位ID
     */
    Long createJob(CreateJobRequest request, Long userId);
    
    /**
     * 更新岗位
     *
     * @param jobId 岗位ID
     * @param request 更新请求
     * @param userId 用户ID
     */
    void updateJob(Long jobId, UpdateJobRequest request, Long userId);
    
    /**
     * 删除岗位
     *
     * @param jobId 岗位ID
     * @param userId 用户ID
     */
    void deleteJob(Long jobId, Long userId);
    
    /**
     * 下架岗位
     *
     * @param jobId 岗位ID
     * @param userId 用户ID
     */
    void offlineJob(Long jobId, Long userId);
    
    /**
     * 刷新岗位
     *
     * @param jobId 岗位ID
     * @param userId 用户ID
     */
    void refreshJob(Long jobId, Long userId);
    
    /**
     * 根据ID查询岗位详情
     *
     * @param jobId 岗位ID
     * @param viewerId 查看者ID（用于计算匹配度）
     * @return 岗位详情
     */
    JobDetailVO getJobDetail(Long jobId, Long viewerId);
    
    /**
     * 搜索岗位
     *
     * @param request 搜索请求
     * @param userId 用户ID（用于计算匹配度）
     * @return 岗位列表（分页）
     */
    List<JobVO> searchJobs(JobSearchRequest request, Long userId);
    
    /**
     * 统计搜索结果总数
     *
     * @param request 搜索请求
     * @return 总数
     */
    long countSearchJobs(JobSearchRequest request);
    
    /**
     * 获取热门岗位
     *
     * @param limit 数量限制
     * @return 热门岗位列表
     */
    List<JobVO> getHotJobs(Integer limit);
    
    /**
     * 获取企业发布的岗位列表
     *
     * @param companyId 企业ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 岗位列表
     */
    List<JobVO> getCompanyJobs(Long companyId, Integer pageNum, Integer pageSize);
    
    /**
     * 统计企业岗位数量
     *
     * @param companyId 企业ID
     * @return 岗位数量
     */
    long countCompanyJobs(Long companyId);
    
    /**
     * 根据技能推荐岗位
     *
     * @param skills 技能列表
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐岗位列表
     */
    List<JobVO> recommendJobsBySkills(List<String> skills, Long userId, Integer limit);
}
