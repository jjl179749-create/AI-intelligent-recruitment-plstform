package org.example.recsystem.module.resume.service;

import org.example.recsystem.module.resume.dto.request.CreateResumeRequest;
import org.example.recsystem.module.resume.dto.request.UpdateResumeRequest;
import org.example.recsystem.module.resume.dto.response.ResumeDetailVO;
import org.example.recsystem.module.resume.entity.Resume;

import java.util.List;

/**
 * 简历服务接口
 */
public interface ResumeService {
    
    /**
     * 创建简历
     *
     * @param userId 用户ID
     * @param request 创建请求
     * @return 简历ID
     */
    Long createResume(Long userId, CreateResumeRequest request);
    
    /**
     * 更新简历
     *
     * @param resumeId 简历ID
     * @param userId 用户ID（用于权限校验）
     * @param request 更新请求
     */
    void updateResume(Long resumeId, Long userId, UpdateResumeRequest request);
    
    /**
     * 删除简历
     *
     * @param resumeId 简历ID
     * @param userId 用户ID（用于权限校验）
     */
    void deleteResume(Long resumeId, Long userId);
    
    /**
     * 设置默认简历
     *
     * @param resumeId 简历ID
     * @param userId 用户ID（用于权限校验）
     */
    void setDefaultResume(Long resumeId, Long userId);
    
    /**
     * 获取简历详情
     *
     * @param resumeId 简历ID
     * @param userId 用户ID（用于权限校验）
     * @return 简历详情
     */
    ResumeDetailVO getResumeDetail(Long resumeId, Long userId);
    
    /**
     * 获取用户的简历列表
     *
     * @param userId 用户ID
     * @return 简历列表
     */
    List<Resume> getUserResumes(Long userId);
    
    /**
     * 获取用户的默认简历
     *
     * @param userId 用户ID
     * @return 默认简历
     */
    Resume getDefaultResume(Long userId);
    
    /**
     * 计算简历完整度
     *
     * @param resumeId 简历ID
     * @return 完整度评分（0-100）
     */
    Integer calculateCompleteness(Long resumeId);
}
