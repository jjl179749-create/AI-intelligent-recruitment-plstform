package org.example.recsystem.module.ai.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.ai.service.JobKnowledgeService;
import org.example.recsystem.module.job.dto.request.JobSearchRequest;
import org.example.recsystem.module.job.dto.response.JobVO;
import org.example.recsystem.module.job.service.JobService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 岗位知识库服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobKnowledgeServiceImpl implements JobKnowledgeService {
    
    private final JobService jobService;
    
    @Override
    public List<JobVO> getHotJobs(int limit) {
        return jobService.getHotJobs(limit);
    }
    
    @Override
    public List<JobVO> recommendJobsBySkills(String skills, int limit) {
        if (skills == null || skills.trim().isEmpty()) {
            return getHotJobs(limit);
        }
        
        // 将技能关键词转换为搜索请求
        JobSearchRequest request = new JobSearchRequest();
        request.setKeyword(skills);
        request.setPageNum(1);
        request.setPageSize(limit);
        
        return jobService.searchJobs(request, null);
    }
    
    @Override
    public List<JobVO> searchJobs(String keyword, String city, int limit) {
        JobSearchRequest request = new JobSearchRequest();
        request.setKeyword(keyword);
        request.setCity(city);
        request.setPageNum(1);
        request.setPageSize(limit);
        
        return jobService.searchJobs(request, null);
    }
    
    @Override
    public String getJobsSummary(List<JobVO> jobs) {
        if (jobs == null || jobs.isEmpty()) {
            return "暂无相关岗位";
        }
        
        StringBuilder summary = new StringBuilder();
        summary.append(String.format("找到 %d 个相关岗位：\n\n", jobs.size()));
        
        for (int i = 0; i < Math.min(jobs.size(), 5); i++) {
            JobVO job = jobs.get(i);
            summary.append(String.format("%d. %s\n", i + 1, job.getTitle()));
            if (job.getCompanyName() != null) {
                summary.append("   公司：").append(job.getCompanyName()).append("\n");
            }
            if (job.getCity() != null) {
                summary.append("   地点：").append(job.getCity()).append("\n");
            }
            if (job.getSalaryMin() != null && job.getSalaryMax() != null) {
                summary.append("   薪资：").append(job.getSalaryMin())
                      .append("-").append(job.getSalaryMax()).append("元\n");
            }
            if (job.getExperienceRequired() != null) {
                summary.append("   经验：").append(job.getExperienceRequired()).append("\n");
            }
            if (job.getEducationRequired() != null) {
                summary.append("   学历：").append(job.getEducationRequired()).append("\n");
            }
            summary.append("\n");
        }
        
        if (jobs.size() > 5) {
            summary.append(String.format("...还有 %d 个岗位\n", jobs.size() - 5));
        }
        
        return summary.toString();
    }
}
