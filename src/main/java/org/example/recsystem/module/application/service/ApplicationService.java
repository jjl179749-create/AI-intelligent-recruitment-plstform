package org.example.recsystem.module.application.service;

import org.example.recsystem.module.application.dto.request.ApplyJobRequest;
import org.example.recsystem.module.application.dto.request.UpdateStatusRequest;
import org.example.recsystem.module.application.dto.response.ApplicationDetailVO;
import org.example.recsystem.module.application.dto.response.ApplicationVO;

import java.util.List;
import java.util.Map;

/**
 * 投递服务接口
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
public interface ApplicationService {
    
    /**
     * 投递简历
     * 
     * @param request 投递请求
     * @param userId 求职者用户ID
     * @return 投递ID
     */
    Long applyJob(ApplyJobRequest request, Long userId);
    
    /**
     * 撤回投递
     * 
     * @param applicationId 投递ID
     * @param userId 求职者用户ID
     */
    void withdrawApplication(Long applicationId, Long userId);
    
    /**
     * 更新投递状态（HR操作）
     * 
     * @param applicationId 投递ID
     * @param request 状态更新请求
     * @param hrId HR用户ID
     */
    void updateStatus(Long applicationId, UpdateStatusRequest request, Long hrId);
    
    /**
     * 获取投递详情
     * 
     * @param applicationId 投递ID
     * @param userId 用户ID
     * @param userType 用户类型：1-求职者，2-HR
     * @return 投递详情
     */
    ApplicationDetailVO getApplicationDetail(Long applicationId, Long userId, Integer userType);
    
    /**
     * 获取用户的投递列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 投递列表
     */
    List<ApplicationVO> getUserApplications(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 统计用户投递总数
     * 
     * @param userId 用户ID
     * @return 总数
     */
    long countUserApplications(Long userId);
    
    /**
     * 获取企业收到的投递列表
     * 
     * @param companyId 企业档案ID（注意：不是用户ID）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 投递列表
     */
    List<ApplicationVO> getCompanyApplications(Long companyId, Integer pageNum, Integer pageSize);
    
    /**
     * 统计企业收到的投递总数
     * 
     * @param companyId 企业档案ID
     * @return 总数
     */
    long countCompanyApplications(Long companyId);
    
    /**
     * 获取岗位的投递列表
     * 
     * @param jobId 岗位ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 投递列表
     */
    List<ApplicationVO> getJobApplications(Long jobId, Integer pageNum, Integer pageSize);
    
    /**
     * 统计岗位的投递总数
     * 
     * @param jobId 岗位ID
     * @return 总数
     */
    long countJobApplications(Long jobId);
    
    /**
     * 获取投递统计数据
     * 
     * @param companyId 企业档案ID
     * @return 各状态数量统计（key: 状态码，value: 数量）
     */
    Map<Integer, Long> getApplicationStatistics(Long companyId);
}
