package org.example.recsystem.module.job.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.common.constant.ResultCode;
import org.example.recsystem.module.job.converter.JobConverter;
import org.example.recsystem.module.job.dto.request.CreateJobRequest;
import org.example.recsystem.module.job.dto.request.JobSearchRequest;
import org.example.recsystem.module.job.dto.request.UpdateJobRequest;
import org.example.recsystem.module.job.dto.response.JobDetailVO;
import org.example.recsystem.module.job.dto.response.JobVO;
import org.example.recsystem.module.job.entity.Job;
import org.example.recsystem.module.job.entity.JobSkillTag;
import org.example.recsystem.module.job.entity.JobViewLog;
import org.example.recsystem.module.job.mapper.JobMapper;
import org.example.recsystem.module.job.mapper.JobSkillTagMapper;
import org.example.recsystem.module.job.mapper.JobViewLogMapper;
import org.example.recsystem.module.job.service.JobService;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.mapper.EnterpriseProfileMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 岗位服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {
    
    private final JobMapper jobMapper;
    private final JobSkillTagMapper jobSkillTagMapper;
    private final JobViewLogMapper jobViewLogMapper;
    private final JobConverter jobConverter;
    private final RedisTemplate<String, Object> redisTemplate;
    private final EnterpriseProfileMapper enterpriseProfileMapper;
    
    private static final String JOB_CACHE_KEY = "job:detail:";
    private static final String HOT_JOBS_CACHE_KEY = "job:hot:";
    private static final long CACHE_EXPIRE_TIME = 3600; // 1小时
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createJob(CreateJobRequest request, Long userId) {
        log.info("创建岗位，userId: {}, title: {}", userId, request.getTitle());
        
        // 1. 获取企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "企业档案不存在，请先完善企业信息");
        }
        
        // 2. 转换并保存岗位
        Job job = jobConverter.toJob(request);
        job.setCompanyId(profile.getId()); // 设置为企业档案ID，不是用户ID
        job.setCreatedBy(userId);
        job.setStatus(1); // 直接设为招聘中
        job.setViewCount(0);
        job.setApplyCount(0);
        job.setRefreshTime(LocalDateTime.now());
        
        jobMapper.insert(job);
        
        // 2. 保存技能标签
        if (request.getSkillTags() != null && !request.getSkillTags().isEmpty()) {
            saveSkillTags(job.getId(), request.getSkillTags());
        }
        
        log.info("岗位创建成功，jobId: {}", job.getId());
        return job.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(Long jobId, UpdateJobRequest request, Long userId) {
        log.info("更新岗位，jobId: {}, userId: {}", jobId, userId);
        
        // 1. 验证岗位归属（通过企业档案ID）
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        
        // 获取当前用户的企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null || !job.getCompanyId().equals(profile.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此岗位");
        }
        
        // 2. 更新岗位信息
        Job updateJob = jobConverter.toJob(request);
        updateJob.setId(jobId);
        jobMapper.updateById(updateJob);
        
        // 3. 更新技能标签
        if (request.getSkillTags() != null) {
            // 删除旧标签
            jobSkillTagMapper.deleteByJobId(jobId);
            // 添加新标签
            saveSkillTags(jobId, request.getSkillTags());
        }
        
        // 4. 清除缓存
        redisTemplate.delete(JOB_CACHE_KEY + jobId);
        
        log.info("岗位更新成功，jobId: {}", jobId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJob(Long jobId, Long userId) {
        log.info("删除岗位，jobId: {}, userId: {}", jobId, userId);
        
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        
        // 获取当前用户的企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null || !job.getCompanyId().equals(profile.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此岗位");
        }
        
        // 逻辑删除
        jobMapper.deleteById(jobId);
        
        // 清除缓存
        redisTemplate.delete(JOB_CACHE_KEY + jobId);
        
        log.info("岗位删除成功，jobId: {}", jobId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlineJob(Long jobId, Long userId) {
        log.info("下架岗位，jobId: {}, userId: {}", jobId, userId);
        
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        
        // 获取当前用户的企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null || !job.getCompanyId().equals(profile.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此岗位");
        }
        
        job.setStatus(2); // 已下架
        jobMapper.updateById(job);
        
        // 清除缓存
        redisTemplate.delete(JOB_CACHE_KEY + jobId);
        
        log.info("岗位下架成功，jobId: {}", jobId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshJob(Long jobId, Long userId) {
        log.info("刷新岗位，jobId: {}, userId: {}", jobId, userId);
        
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        
        // 获取当前用户的企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null || !job.getCompanyId().equals(profile.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作此岗位");
        }
        
        job.setRefreshTime(LocalDateTime.now());
        jobMapper.updateById(job);
        
        // 清除缓存
        redisTemplate.delete(JOB_CACHE_KEY + jobId);
        
        log.info("岗位刷新成功，jobId: {}", jobId);
    }
    
    @Override
    public JobDetailVO getJobDetail(Long jobId, Long viewerId) {
        log.info("获取岗位详情，jobId: {}, viewerId: {}", jobId, viewerId);
        
        // 1. 先从缓存获取
        String cacheKey = JOB_CACHE_KEY + jobId;
        JobDetailVO cachedJob = (JobDetailVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedJob != null) {
            // 异步增加浏览量
            incrementViewCountAsync(jobId, viewerId);
            return cachedJob;
        }
        
        // 2. 从数据库查询
        Job job = jobMapper.selectById(jobId);
        if (job == null || job.getStatus() != 1) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        
        // 3. 转换为VO
        JobDetailVO jobDetailVO = jobConverter.toJobDetailVO(job);
        
        // 4. 获取技能标签
        List<JobSkillTag> skillTags = jobSkillTagMapper.selectByJobId(jobId);
        jobDetailVO.setSkillTags(skillTags.stream()
                .map(JobSkillTag::getSkillName)
                .collect(Collectors.toList()));
        
        // 5. 计算匹配度（如果有查看者）
        if (viewerId != null) {
            Double matchScore = calculateMatchScore(jobId, viewerId);
            jobDetailVO.setMatchScore(matchScore);
        }
        
        // 6. 缓存到Redis
        redisTemplate.opsForValue().set(cacheKey, jobDetailVO, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        
        // 7. 异步增加浏览量
        incrementViewCountAsync(jobId, viewerId);
        
        return jobDetailVO;
    }
    
    @Override
    public List<JobVO> searchJobs(JobSearchRequest request, Long userId) {
        log.info("搜索岗位，keyword: {}, city: {}", request.getKeyword(), request.getCity());
        
        List<Job> jobs = jobMapper.searchJobs(request, request.getOffset(), request.getPageSize());
        
        // 转换为VO并计算匹配度
        return jobs.stream()
                .map(job -> {
                    JobVO vo = jobConverter.toJobVO(job);
                    // 计算匹配度
                    if (userId != null) {
                        vo.setMatchScore(calculateMatchScore(job.getId(), userId));
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public long countSearchJobs(JobSearchRequest request) {
        return jobMapper.countSearchJobs(request);
    }
    
    @Override
    public List<JobVO> getHotJobs(Integer limit) {
        log.info("获取热门岗位，limit: {}", limit);
        
        // 从缓存获取
        String cacheKey = HOT_JOBS_CACHE_KEY + limit;
        List<JobVO> cachedJobs = (List<JobVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedJobs != null) {
            return cachedJobs;
        }
        
        // 从数据库查询
        List<Job> jobs = jobMapper.getHotJobs(limit);
        List<JobVO> jobVOs = jobConverter.toJobVOList(jobs);
        
        // 缓存
        redisTemplate.opsForValue().set(cacheKey, jobVOs, 1800, TimeUnit.SECONDS); // 30分钟
        
        return jobVOs;
    }
    
    @Override
    public List<JobVO> getCompanyJobs(Long companyId, Integer pageNum, Integer pageSize) {
        log.info("获取企业岗位列表，companyId: {}", companyId);
        
        int offset = (pageNum - 1) * pageSize;
        List<Job> jobs = jobMapper.selectByCompanyId(companyId, offset, pageSize);
        
        return jobConverter.toJobVOList(jobs);
    }
    
    @Override
    public long countCompanyJobs(Long companyId) {
        return jobMapper.countByCompanyId(companyId);
    }
    
    @Override
    public List<JobVO> recommendJobsBySkills(List<String> skills, Long userId, Integer limit) {
        log.info("根据技能推荐岗位，skills: {}", skills);
        
        List<Job> jobs = jobMapper.searchBySkills(skills, limit);
        
        return jobs.stream()
                .map(job -> {
                    JobVO vo = jobConverter.toJobVO(job);
                    if (userId != null) {
                        vo.setMatchScore(calculateMatchScore(job.getId(), userId));
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 保存技能标签
     */
    private void saveSkillTags(Long jobId, List<String> skillNames) {
        List<JobSkillTag> tags = new ArrayList<>();
        for (String skillName : skillNames) {
            JobSkillTag tag = new JobSkillTag();
            tag.setJobId(jobId);
            tag.setSkillName(skillName);
            tag.setImportance(1);
            tags.add(tag);
        }
        if (!tags.isEmpty()) {
            jobSkillTagMapper.batchInsert(tags);
        }
    }
    
    /**
     * 异步增加浏览量
     */
    private void incrementViewCountAsync(Long jobId, Long userId) {
        if (userId == null) {
            // 未登录用户也记录浏览，但不去重
            jobMapper.incrementViewCount(jobId);
            return;
        }
        
        try {
            // 检查今天是否已浏览
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            long count = jobViewLogMapper.countByJobUserAndDate(jobId, userId, todayStart);
            
            if (count == 0) {
                // 插入浏览记录
                JobViewLog viewLog = new JobViewLog();
                viewLog.setJobId(jobId);
                viewLog.setUserId(userId);
                viewLog.setViewTime(LocalDateTime.now());
                viewLog.setDuration(0);
                jobViewLogMapper.insert(viewLog);
                
                // 增加浏览量
                jobMapper.incrementViewCount(jobId);
            }
        } catch (Exception e) {
            log.error("记录浏览日志失败", e);
        }
    }
    
    /**
     * 计算匹配度（简化版，实际应使用Spring AI）
     */
    private Double calculateMatchScore(Long jobId, Long userId) {
        // TODO: 集成Spring AI进行智能匹配
        // 这里返回随机值作为示例
        return Math.random() * 100;
    }
}
