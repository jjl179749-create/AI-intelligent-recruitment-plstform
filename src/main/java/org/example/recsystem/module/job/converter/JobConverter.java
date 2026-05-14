package org.example.recsystem.module.job.converter;

import org.example.recsystem.module.job.dto.request.CreateJobRequest;
import org.example.recsystem.module.job.dto.request.UpdateJobRequest;
import org.example.recsystem.module.job.dto.response.JobDetailVO;
import org.example.recsystem.module.job.dto.response.JobVO;
import org.example.recsystem.module.job.entity.Job;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 岗位对象转换器
 */
@Component
public class JobConverter {
    
    /**
     * CreateJobRequest 转 Job
     */
    public Job toJob(CreateJobRequest request) {
        if (request == null) {
            return null;
        }
        
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSalaryUnit(request.getSalaryUnit());
        job.setCity(request.getCity());
        job.setAddress(request.getAddress());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setEducationRequired(request.getEducationRequired());
        job.setRecruitNumber(request.getRecruitNumber());
        job.setJobType(request.getJobType());
        job.setWelfare(request.getWelfare());
        job.setTags(request.getTags());
        job.setCategoryId(request.getCategoryId());
        job.setDeadline(request.getDeadline());
        
        return job;
    }
    
    /**
     * UpdateJobRequest 转 Job
     */
    public Job toJob(UpdateJobRequest request) {
        if (request == null) {
            return null;
        }
        
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setSalaryUnit(request.getSalaryUnit());
        job.setCity(request.getCity());
        job.setAddress(request.getAddress());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setEducationRequired(request.getEducationRequired());
        job.setRecruitNumber(request.getRecruitNumber());
        job.setJobType(request.getJobType());
        job.setWelfare(request.getWelfare());
        job.setTags(request.getTags());
        job.setCategoryId(request.getCategoryId());
        job.setDeadline(request.getDeadline());
        
        return job;
    }
    
    /**
     * Job 转 JobVO
     */
    public JobVO toJobVO(Job job) {
        if (job == null) {
            return null;
        }
        
        return JobVO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .companyName(job.getCompanyName()) // 添加公司名称
                .city(job.getCity())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryUnit(job.getSalaryUnit())
                .experienceRequired(job.getExperienceRequired())
                .educationRequired(job.getEducationRequired())
                .tags(job.getTags())
                .viewCount(job.getViewCount())
                .applyCount(job.getApplyCount())
                .refreshTime(job.getRefreshTime())
                .deadline(job.getDeadline())
                .matchScore(job.getMatchScore())
                .build();
    }
    
    /**
     * Job 转 JobDetailVO
     */
    public JobDetailVO toJobDetailVO(Job job) {
        if (job == null) {
            return null;
        }
        
        return JobDetailVO.builder()
                .id(job.getId())
                .companyId(job.getCompanyId())
                .hrId(job.getCreatedBy())  // HR ID即创建人ID
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryUnit(job.getSalaryUnit())
                .city(job.getCity())
                .address(job.getAddress())
                .experienceRequired(job.getExperienceRequired())
                .educationRequired(job.getEducationRequired())
                .recruitNumber(job.getRecruitNumber())
                .jobType(job.getJobType())
                .welfare(job.getWelfare())
                .tags(job.getTags())
                .categoryId(job.getCategoryId())
                .categoryName(job.getCategoryName())
                .status(job.getStatus())
                .refreshTime(job.getRefreshTime())
                .viewCount(job.getViewCount())
                .applyCount(job.getApplyCount())
                .deadline(job.getDeadline())
                .createdAt(job.getCreatedAt())
                .matchScore(job.getMatchScore())
                .build();
    }
    
    /**
     * Job列表 转 JobVO列表
     */
    public List<JobVO> toJobVOList(List<Job> jobs) {
        if (jobs == null) {
            return new ArrayList<>();
        }
        
        return jobs.stream()
                .map(this::toJobVO)
                .collect(Collectors.toList());
    }
}
