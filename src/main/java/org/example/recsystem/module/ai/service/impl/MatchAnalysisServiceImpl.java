package org.example.recsystem.module.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.dto.response.MatchAnalysisVO;
import org.example.recsystem.module.ai.entity.MatchAnalysis;
import org.example.recsystem.module.ai.mapper.MatchAnalysisMapper;
import org.example.recsystem.module.ai.processor.MatchAnalyzer;
import org.example.recsystem.module.ai.quota.QuotaManager;
import org.example.recsystem.module.ai.service.MatchAnalysisService;
import org.example.recsystem.module.job.entity.Job;
import org.example.recsystem.module.job.mapper.JobMapper;
import org.example.recsystem.module.resume.entity.Resume;
import org.example.recsystem.module.resume.mapper.ResumeMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 匹配分析服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatchAnalysisServiceImpl implements MatchAnalysisService {
    
    private final MatchAnalysisMapper matchAnalysisMapper;
    private final MatchAnalyzer matchAnalyzer;
    private final LlmClientFactory llmClientFactory;
    private final QuotaManager quotaManager;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final JobMapper jobMapper;
    private final ResumeMapper resumeMapper;
    
    private static final String MATCH_CACHE_KEY = "ai:match:";
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MatchAnalysisVO analyzeMatch(Long jobId, Long resumeId, Long userId) {
        try {
            LlmClient llmClient = llmClientFactory.getClient();
            
            // 2. 获取岗位和简历内容
            Job job = jobMapper.selectById(jobId);
            if (job == null) {
                throw new BusinessException("岗位不存在");
            }
            
            Resume resume = resumeMapper.selectFullById(resumeId);
            if (resume == null) {
                throw new BusinessException("简历不存在");
            }
            
            // 构建岗位描述文本
            String jobDescription = buildJobDescription(job);
            
            // 构建简历内容文本
            String resumeContent = buildResumeContent(resume);
            
            // 3. 执行匹配分析
            MatchAnalysisVO result = matchAnalyzer.analyzeMatch(jobDescription, resumeContent);
            
            // 4. 保存分析结果
            MatchAnalysis matchAnalysis = new MatchAnalysis();
            matchAnalysis.setJobId(jobId);
            matchAnalysis.setResumeId(resumeId);
            matchAnalysis.setApplicationId(0L);
            matchAnalysis.setOverallScore(result.getOverallScore());
            matchAnalysis.setSkillScore(result.getSkillScore());
            matchAnalysis.setExperienceScore(result.getExperienceScore());
            matchAnalysis.setEducationScore(result.getEducationScore());
            matchAnalysis.setIndustryScore(result.getIndustryScore());
            
            try {
                matchAnalysis.setAdvantages(objectMapper.writeValueAsString(result.getAdvantages()));
                matchAnalysis.setDisadvantages(objectMapper.writeValueAsString(result.getDisadvantages()));
                matchAnalysis.setSuggestions(objectMapper.writeValueAsString(result.getSuggestions()));
            } catch (Exception e) {
                log.error("序列化匹配结果失败", e);
            }
            
            matchAnalysis.setCreatedAt(LocalDateTime.now());
            matchAnalysisMapper.insert(matchAnalysis);
            
            // 5. 缓存结果
            String cacheKey = MATCH_CACHE_KEY + jobId + ":" + resumeId;
            redisTemplate.opsForValue().set(cacheKey, result, 7, TimeUnit.DAYS);
            
            // 6. 更新配额（已禁用）
            // quotaManager.incrementUsage(userId, "match");
            
            return result;
            
        } catch (Exception e) {
            log.error("匹配分析失败", e);
            throw new BusinessException("匹配分析失败: " + e.getMessage());
        }
    }
    
    @Override
    public MatchAnalysisVO getMatchAnalysis(Long applicationId) {
        // 从数据库查询
        MatchAnalysis matchAnalysis = matchAnalysisMapper.selectByApplicationId(applicationId);
        if (matchAnalysis == null) {
            throw new BusinessException("未找到匹配分析记录");
        }
        
        // 转换为VO
        MatchAnalysisVO vo = new MatchAnalysisVO();
        vo.setId(matchAnalysis.getId());
        vo.setOverallScore(matchAnalysis.getOverallScore());
        vo.setSkillScore(matchAnalysis.getSkillScore());
        vo.setExperienceScore(matchAnalysis.getExperienceScore());
        vo.setEducationScore(matchAnalysis.getEducationScore());
        vo.setIndustryScore(matchAnalysis.getIndustryScore());
        
        try {
            if (matchAnalysis.getAdvantages() != null) {
                vo.setAdvantages(objectMapper.readValue(matchAnalysis.getAdvantages(), 
                    objectMapper.getTypeFactory().constructCollectionType(java.util.List.class, String.class)));
            }
            if (matchAnalysis.getDisadvantages() != null) {
                vo.setDisadvantages(objectMapper.readValue(matchAnalysis.getDisadvantages(),
                    objectMapper.getTypeFactory().constructCollectionType(java.util.List.class, String.class)));
            }
            if (matchAnalysis.getSuggestions() != null) {
                vo.setSuggestions(objectMapper.readValue(matchAnalysis.getSuggestions(),
                    objectMapper.getTypeFactory().constructCollectionType(java.util.List.class, String.class)));
            }
        } catch (Exception e) {
            log.error("反序列化匹配结果失败", e);
        }
        
        return vo;
    }
    
    /**
     * 构建岗位描述文本
     */
    private String buildJobDescription(Job job) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("【岗位信息】\n");
        sb.append("职位名称：").append(job.getTitle()).append("\n");
        if (job.getCompanyName() != null) sb.append("公司名称：").append(job.getCompanyName()).append("\n");
        if (job.getCity() != null) sb.append("工作地点：").append(job.getCity()).append("\n");
        if (job.getSalaryMin() != null && job.getSalaryMax() != null) {
            sb.append("薪资范围：").append(job.getSalaryMin()).append("-").append(job.getSalaryMax()).append("元\n");
        }
        if (job.getExperienceRequired() != null) sb.append("经验要求：").append(job.getExperienceRequired()).append("\n");
        if (job.getEducationRequired() != null) sb.append("学历要求：").append(job.getEducationRequired()).append("\n");
        sb.append("\n");
        
        if (job.getDescription() != null && !job.getDescription().isEmpty()) {
            sb.append("【岗位职责】\n").append(job.getDescription()).append("\n\n");
        }
        
        if (job.getRequirements() != null && !job.getRequirements().isEmpty()) {
            sb.append("【任职要求】\n").append(job.getRequirements()).append("\n\n");
        }
        
        if (job.getWelfare() != null && !job.getWelfare().isEmpty()) {
            sb.append("【福利待遇】\n").append(job.getWelfare()).append("\n");
        }
        
        return sb.toString();
    }
    
    /**
     * 构建简历内容文本
     */
    private String buildResumeContent(Resume resume) {
        StringBuilder sb = new StringBuilder();
        
        // 基本信息
        sb.append("【基本信息】\n");
        if (resume.getRealName() != null) sb.append("姓名：").append(resume.getRealName()).append("\n");
        if (resume.getPhone() != null) sb.append("电话：").append(resume.getPhone()).append("\n");
        if (resume.getEmail() != null) sb.append("邮箱：").append(resume.getEmail()).append("\n");
        if (resume.getCity() != null) sb.append("城市：").append(resume.getCity()).append("\n");
        if (resume.getGender() != null) {
            String gender = resume.getGender() == 1 ? "男" : (resume.getGender() == 2 ? "女" : "未知");
            sb.append("性别：").append(gender).append("\n");
        }
        if (resume.getAge() != null) sb.append("年龄：").append(resume.getAge()).append("\n");
        if (resume.getWorkYears() != null) sb.append("工作年限：").append(resume.getWorkYears()).append("年\n");
        if (resume.getEducationLevel() != null) sb.append("学历：").append(resume.getEducationLevel()).append("\n");
        sb.append("\n");
        
        // 求职意向
        sb.append("【求职意向】\n");
        if (resume.getExpectedPosition() != null) sb.append("期望职位：").append(resume.getExpectedPosition()).append("\n");
        if (resume.getExpectedCity() != null) sb.append("期望城市：").append(resume.getExpectedCity()).append("\n");
        if (resume.getExpectedSalaryMin() != null && resume.getExpectedSalaryMax() != null) {
            sb.append("期望薪资：").append(resume.getExpectedSalaryMin())
              .append("-").append(resume.getExpectedSalaryMax()).append("元\n");
        }
        sb.append("\n");
        
        // 自我介绍
        if (resume.getSelfIntroduction() != null && !resume.getSelfIntroduction().isEmpty()) {
            sb.append("【自我介绍】\n").append(resume.getSelfIntroduction()).append("\n\n");
        }
        
        // 教育经历
        if (resume.getEducations() != null && !resume.getEducations().isEmpty()) {
            sb.append("【教育经历】\n");
            for (var edu : resume.getEducations()) {
                sb.append("- ").append(edu.getSchool());
                if (edu.getMajor() != null) sb.append(" ").append(edu.getMajor());
                if (edu.getDegree() != null) sb.append(" ").append(edu.getDegree());
                if (edu.getStartDate() != null) sb.append(" ").append(edu.getStartDate());
                if (edu.getEndDate() != null) sb.append(" 至 ").append(edu.getEndDate());
                else sb.append(" 至今");
                if (edu.getGpa() != null) sb.append(" GPA:").append(edu.getGpa());
                sb.append("\n");
            }
            sb.append("\n");
        }
        
        // 工作经历
        if (resume.getWorkExperiences() != null && !resume.getWorkExperiences().isEmpty()) {
            sb.append("【工作经历】\n");
            for (var work : resume.getWorkExperiences()) {
                sb.append("- ").append(work.getCompany());
                if (work.getPosition() != null) sb.append(" ").append(work.getPosition());
                if (work.getDepartment() != null) sb.append(" ").append(work.getDepartment());
                if (work.getStartDate() != null) sb.append(" ").append(work.getStartDate());
                if (work.getEndDate() != null) sb.append(" 至 ").append(work.getEndDate());
                else sb.append(" 至今");
                sb.append("\n");
                if (work.getDescription() != null && !work.getDescription().isEmpty()) {
                    sb.append("  工作内容：").append(work.getDescription()).append("\n");
                }
                if (work.getAchievements() != null && !work.getAchievements().isEmpty()) {
                    sb.append("  工作业绩：").append(work.getAchievements()).append("\n");
                }
            }
            sb.append("\n");
        }
        
        // 项目经历
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            sb.append("【项目经历】\n");
            for (var project : resume.getProjects()) {
                sb.append("- ").append(project.getProjectName());
                if (project.getRole() != null) sb.append(" - ").append(project.getRole());
                sb.append("\n");
                if (project.getTechStack() != null && !project.getTechStack().isEmpty()) {
                    sb.append("  技术栈：").append(project.getTechStack()).append("\n");
                }
                if (project.getDescription() != null && !project.getDescription().isEmpty()) {
                    sb.append("  项目描述：").append(project.getDescription()).append("\n");
                }
                if (project.getResponsibilities() != null && !project.getResponsibilities().isEmpty()) {
                    sb.append("  主要职责：").append(project.getResponsibilities()).append("\n");
                }
            }
            sb.append("\n");
        }
        
        // 技能清单
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            sb.append("【技能清单】\n");
            for (var skill : resume.getSkills()) {
                sb.append("- ").append(skill.getSkillName());
                if (skill.getProficiency() != null) sb.append(" (熟练度:").append(skill.getProficiency()).append("%)");
                sb.append("\n");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}
