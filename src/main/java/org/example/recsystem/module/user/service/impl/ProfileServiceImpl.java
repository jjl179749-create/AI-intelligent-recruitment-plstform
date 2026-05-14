package org.example.recsystem.module.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.ResultCode;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.user.dto.request.AddEducationRequest;
import org.example.recsystem.module.user.dto.request.AddWorkExperienceRequest;
import org.example.recsystem.module.user.dto.request.UpdateEnterpriseProfileRequest;
import org.example.recsystem.module.user.dto.request.UpdateJobSeekerProfileRequest;
import org.example.recsystem.module.user.entity.Education;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.entity.JobSeekerProfile;
import org.example.recsystem.module.user.entity.WorkExperience;
import org.example.recsystem.module.user.mapper.EducationMapper;
import org.example.recsystem.module.user.mapper.EnterpriseProfileMapper;
import org.example.recsystem.module.user.mapper.JobSeekerProfileMapper;
import org.example.recsystem.module.user.mapper.WorkExperienceMapper;
import org.example.recsystem.module.user.service.ProfileService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 档案服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    
    private final JobSeekerProfileMapper jobSeekerProfileMapper;
    private final EducationMapper educationMapper;
    private final WorkExperienceMapper workExperienceMapper;
    private final EnterpriseProfileMapper enterpriseProfileMapper;
    private final StringRedisTemplate redisTemplate;
    
    @Override
    public JobSeekerProfile getJobSeekerProfile(Long userId) {
        JobSeekerProfile profile = jobSeekerProfileMapper.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "求职者档案不存在");
        }
        return profile;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJobSeekerProfile(Long userId, UpdateJobSeekerProfileRequest request) {
        log.info("更新求职者档案，用户ID：{}", userId);
        
        JobSeekerProfile profile = jobSeekerProfileMapper.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "求职者档案不存在");
        }
        
        // 更新档案信息
        if (request.getRealName() != null) profile.setRealName(request.getRealName());
        if (request.getGender() != null) profile.setGender(request.getGender());
        if (request.getAge() != null) profile.setAge(request.getAge());
        if (request.getCity() != null) profile.setCity(request.getCity());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        if (request.getExpectedSalaryMin() != null) profile.setExpectedSalaryMin(request.getExpectedSalaryMin());
        if (request.getExpectedSalaryMax() != null) profile.setExpectedSalaryMax(request.getExpectedSalaryMax());
        if (request.getExpectedCity() != null) profile.setExpectedCity(request.getExpectedCity());
        if (request.getExpectedPosition() != null) profile.setExpectedPosition(request.getExpectedPosition());
        if (request.getWorkYears() != null) profile.setWorkYears(request.getWorkYears());
        if (request.getEducationLevel() != null) profile.setEducationLevel(request.getEducationLevel());
        if (request.getSelfIntroduction() != null) profile.setSelfIntroduction(request.getSelfIntroduction());
        
        // 计算资料完整度
        int completenessScore = calculateSeekerCompleteness(profile);
        profile.setCompletenessScore(completenessScore);
        profile.setIsComplete(completenessScore >= 80 ? 1 : 0);
        profile.setUpdatedAt(LocalDateTime.now());
        
        jobSeekerProfileMapper.updateByUserId(profile);
        log.info("求职者档案更新成功，完整度：{}", completenessScore);
    }
    
    @Override
    public List<Education> getEducations(Long userId) {
        return educationMapper.selectByUserIdOrderBySort(userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addEducation(Long userId, AddEducationRequest request) {
        log.info("添加教育经历，用户ID：{}", userId);
        
        Education education = new Education();
        education.setUserId(userId);
        education.setSchool(request.getSchool());
        education.setMajor(request.getMajor());
        education.setDegree(request.getDegree());
        education.setStartDate(request.getStartDate());
        education.setEndDate(request.getEndDate());
        education.setGpa(request.getGpa());
        education.setDescription(request.getDescription());
        
        // 自动设置排序号
        List<Education> existingEducations = educationMapper.selectByUserIdOrderBySort(userId);
        int maxSortOrder = existingEducations.stream()
                .mapToInt(e -> e.getSortOrder() == null ? 0 : e.getSortOrder())
                .max()
                .orElse(0);
        education.setSortOrder(maxSortOrder + 1);
        
        education.setCreatedAt(LocalDateTime.now());
        education.setUpdatedAt(LocalDateTime.now());
        
        educationMapper.insert(education);
        log.info("教育经历添加成功，ID：{}", education.getId());
        
        return education.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEducation(Long educationId, AddEducationRequest request) {
        log.info("更新教育经历，ID：{}", educationId);
        
        Education education = educationMapper.selectById(educationId);
        if (education == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "教育经历不存在");
        }
        
        education.setSchool(request.getSchool());
        education.setMajor(request.getMajor());
        education.setDegree(request.getDegree());
        education.setStartDate(request.getStartDate());
        education.setEndDate(request.getEndDate());
        education.setGpa(request.getGpa());
        education.setDescription(request.getDescription());
        education.setUpdatedAt(LocalDateTime.now());
        
        educationMapper.updateById(education);
        log.info("教育经历更新成功");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEducation(Long educationId) {
        log.info("删除教育经历，ID：{}", educationId);
        
        Education education = educationMapper.selectById(educationId);
        if (education == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "教育经历不存在");
        }
        
        Long userId = education.getUserId();
        educationMapper.deleteById(educationId);
        log.info("教育经历删除成功");
    }
    
    @Override
    public List<WorkExperience> getWorkExperiences(Long userId) {
        return workExperienceMapper.selectByUserIdOrderBySort(userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addWorkExperience(Long userId, AddWorkExperienceRequest request) {
        log.info("添加工作经历，用户ID：{}", userId);
        
        WorkExperience workExperience = new WorkExperience();
        workExperience.setUserId(userId);
        workExperience.setCompany(request.getCompany());
        workExperience.setPosition(request.getPosition());
        workExperience.setDepartment(request.getDepartment());
        workExperience.setStartDate(request.getStartDate());
        workExperience.setEndDate(request.getEndDate());
        workExperience.setIsCurrent(request.getIsCurrent());
        workExperience.setDescription(request.getDescription());
        workExperience.setAchievements(request.getAchievements());
        
        // 自动设置排序号
        List<WorkExperience> existingExperiences = workExperienceMapper.selectByUserIdOrderBySort(userId);
        int maxSortOrder = existingExperiences.stream()
                .mapToInt(w -> w.getSortOrder() == null ? 0 : w.getSortOrder())
                .max()
                .orElse(0);
        workExperience.setSortOrder(maxSortOrder + 1);
        
        workExperience.setCreatedAt(LocalDateTime.now());
        workExperience.setUpdatedAt(LocalDateTime.now());
        
        workExperienceMapper.insert(workExperience);
        log.info("工作经历添加成功，ID：{}", workExperience.getId());
        
        return workExperience.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWorkExperience(Long experienceId, AddWorkExperienceRequest request) {
        log.info("更新工作经历，ID：{}", experienceId);
        
        WorkExperience workExperience = workExperienceMapper.selectById(experienceId);
        if (workExperience == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "工作经历不存在");
        }
        
        workExperience.setCompany(request.getCompany());
        workExperience.setPosition(request.getPosition());
        workExperience.setDepartment(request.getDepartment());
        workExperience.setStartDate(request.getStartDate());
        workExperience.setEndDate(request.getEndDate());
        workExperience.setIsCurrent(request.getIsCurrent());
        workExperience.setDescription(request.getDescription());
        workExperience.setAchievements(request.getAchievements());
        workExperience.setUpdatedAt(LocalDateTime.now());
        
        workExperienceMapper.updateById(workExperience);
        log.info("工作经历更新成功");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteWorkExperience(Long experienceId) {
        log.info("删除工作经历，ID：{}", experienceId);
        
        WorkExperience workExperience = workExperienceMapper.selectById(experienceId);
        if (workExperience == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "工作经历不存在");
        }
        
        workExperienceMapper.deleteById(experienceId);
        log.info("工作经历删除成功");
    }
    
    @Override
    public EnterpriseProfile getEnterpriseProfile(Long userId) {
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "企业档案不存在");
        }
        return profile;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEnterpriseProfile(Long userId, UpdateEnterpriseProfileRequest request) {
        log.info("更新企业档案，用户ID：{}", userId);
        
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "企业档案不存在");
        }
        
        // 更新档案信息
        if (request.getCompanyName() != null) profile.setCompanyName(request.getCompanyName());
        if (request.getCompanySize() != null) profile.setCompanySize(request.getCompanySize());
        if (request.getIndustry() != null) profile.setIndustry(request.getIndustry());
        if (request.getCompanyIntro() != null) profile.setCompanyIntro(request.getCompanyIntro());
        if (request.getWebsite() != null) profile.setWebsite(request.getWebsite());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        if (request.getHrName() != null) profile.setHrName(request.getHrName());
        if (request.getHrPosition() != null) profile.setHrPosition(request.getHrPosition());
        
        profile.setUpdatedAt(LocalDateTime.now());
        
        enterpriseProfileMapper.updateByUserId(profile);
        log.info("企业档案更新成功");
    }
    
    /**
     * 计算求职者资料完整度
     *
     * @param profile 求职者档案
     * @return 完整度分数（0-100）
     */
    private int calculateSeekerCompleteness(JobSeekerProfile profile) {
        int score = 0;
        int totalFields = 10; // 总字段数
        
        // 检查各个字段是否填写
        if (profile.getRealName() != null && !profile.getRealName().isEmpty()) score++;
        if (profile.getGender() != null) score++;
        if (profile.getAge() != null) score++;
        if (profile.getCity() != null && !profile.getCity().isEmpty()) score++;
        if (profile.getExpectedSalaryMin() != null) score++;
        if (profile.getExpectedPosition() != null && !profile.getExpectedPosition().isEmpty()) score++;
        if (profile.getWorkYears() != null) score++;
        if (profile.getEducationLevel() != null && !profile.getEducationLevel().isEmpty()) score++;
        if (profile.getSelfIntroduction() != null && !profile.getSelfIntroduction().isEmpty()) score++;
        if (profile.getExpectedCity() != null && !profile.getExpectedCity().isEmpty()) score++;
        
        // 计算百分比
        return (score * 100) / totalFields;
    }
}
