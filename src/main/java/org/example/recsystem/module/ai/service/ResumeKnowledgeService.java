package org.example.recsystem.module.ai.service;

import org.example.recsystem.module.resume.entity.Resume;

import java.util.List;

/**
 * 简历知识库服务
 */
public interface ResumeKnowledgeService {
    
    /**
     * 获取用户简历信息
     * @param userId 用户ID
     * @return 简历列表
     */
    List<Resume> getUserResumes(Long userId);
    
    /**
     * 获取简历摘要信息（用于AI上下文）
     * @param userId 用户ID
     * @return 简历摘要文本
     */
    String getResumeSummary(Long userId);
    
    /**
     * 分析简历完整性
     * @param userId 用户ID
     * @return 完整性分析报告
     */
    String analyzeResumeCompleteness(Long userId);
}
