package org.example.recsystem.module.user.service;

import org.example.recsystem.module.user.dto.request.AddEducationRequest;
import org.example.recsystem.module.user.dto.request.AddWorkExperienceRequest;
import org.example.recsystem.module.user.dto.request.UpdateEnterpriseProfileRequest;
import org.example.recsystem.module.user.dto.request.UpdateJobSeekerProfileRequest;
import org.example.recsystem.module.user.entity.Education;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.entity.JobSeekerProfile;
import org.example.recsystem.module.user.entity.WorkExperience;

import java.util.List;

/**
 * 档案服务接口
 */
public interface ProfileService {
    
    // ==================== 求职者档案 ====================
    
    /**
     * 获取求职者档案
     *
     * @param userId 用户ID
     * @return 求职者档案
     */
    JobSeekerProfile getJobSeekerProfile(Long userId);
    
    /**
     * 更新求职者档案
     *
     * @param userId 用户ID
     * @param request 更新请求
     */
    void updateJobSeekerProfile(Long userId, UpdateJobSeekerProfileRequest request);
    
    // ==================== 教育经历 ====================
    
    /**
     * 获取教育经历列表
     *
     * @param userId 用户ID
     * @return 教育经历列表
     */
    List<Education> getEducations(Long userId);
    
    /**
     * 添加教育经历
     *
     * @param userId 用户ID
     * @param request 添加请求
     * @return 教育经历ID
     */
    Long addEducation(Long userId, AddEducationRequest request);
    
    /**
     * 更新教育经历
     *
     * @param educationId 教育经历ID
     * @param request 更新请求
     */
    void updateEducation(Long educationId, AddEducationRequest request);
    
    /**
     * 删除教育经历
     *
     * @param educationId 教育经历ID
     */
    void deleteEducation(Long educationId);
    
    // ==================== 工作经历 ====================
    
    /**
     * 获取工作经历列表
     *
     * @param userId 用户ID
     * @return 工作经历列表
     */
    List<WorkExperience> getWorkExperiences(Long userId);
    
    /**
     * 添加工作经历
     *
     * @param userId 用户ID
     * @param request 添加请求
     * @return 工作经历ID
     */
    Long addWorkExperience(Long userId, AddWorkExperienceRequest request);
    
    /**
     * 更新工作经历
     *
     * @param experienceId 工作经历ID
     * @param request 更新请求
     */
    void updateWorkExperience(Long experienceId, AddWorkExperienceRequest request);
    
    /**
     * 删除工作经历
     *
     * @param experienceId 工作经历ID
     */
    void deleteWorkExperience(Long experienceId);
    
    // ==================== 企业档案 ====================
    
    /**
     * 获取企业档案
     *
     * @param userId 用户ID
     * @return 企业档案
     */
    EnterpriseProfile getEnterpriseProfile(Long userId);
    
    /**
     * 更新企业档案
     *
     * @param userId 用户ID
     * @param request 更新请求
     */
    void updateEnterpriseProfile(Long userId, UpdateEnterpriseProfileRequest request);
}
