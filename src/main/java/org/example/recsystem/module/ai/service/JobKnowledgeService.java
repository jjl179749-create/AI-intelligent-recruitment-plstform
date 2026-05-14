package org.example.recsystem.module.ai.service;

import org.example.recsystem.module.job.dto.response.JobVO;

import java.util.List;

/**
 * 岗位知识库服务
 */
public interface JobKnowledgeService {
    
    /**
     * 获取热门岗位
     * @param limit 数量限制
     * @return 热门岗位列表
     */
    List<JobVO> getHotJobs(int limit);
    
    /**
     * 根据技能推荐岗位
     * @param skills 技能关键词（逗号分隔）
     * @param limit 数量限制
     * @return 推荐岗位列表
     */
    List<JobVO> recommendJobsBySkills(String skills, int limit);
    
    /**
     * 搜索岗位
     * @param keyword 关键词
     * @param city 城市
     * @param limit 数量限制
     * @return 岗位列表
     */
    List<JobVO> searchJobs(String keyword, String city, int limit);
    
    /**
     * 获取岗位摘要信息（用于AI上下文）
     * @param jobs 岗位列表
     * @return 岗位摘要文本
     */
    String getJobsSummary(List<JobVO> jobs);
}
