package org.example.recsystem.module.resume.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.resume.converter.ResumeConverter;
import org.example.recsystem.module.resume.dto.request.CreateResumeRequest;
import org.example.recsystem.module.resume.dto.request.UpdateResumeRequest;
import org.example.recsystem.module.resume.dto.response.ResumeDetailVO;
import org.example.recsystem.module.resume.entity.*;
import org.example.recsystem.module.resume.mapper.*;
import org.example.recsystem.module.resume.service.ResumeService;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.mapper.UserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 简历服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {
    
    private final ResumeMapper resumeMapper;
    private final ResumeEducationMapper educationMapper;
    private final ResumeWorkExperienceMapper workExperienceMapper;
    private final ResumeProjectMapper projectMapper;
    private final ResumeSkillMapper skillMapper;
    private final ResumeCertificateMapper certificateMapper;
    private final ResumeConverter resumeConverter;
    private final RedisTemplate<String, Object> redisTemplate;
    private final UserMapper userMapper;
    
    private static final String RESUME_CACHE_KEY = "resume:detail:";
    private static final long CACHE_EXPIRE_HOURS = 2; // 缓存2小时
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createResume(Long userId, CreateResumeRequest request) {
        log.info("开始创建简历，userId: {}, resumeName: {}", userId, request.getName());
        
        // 1. 转换并保存简历主表
        Resume resume = resumeConverter.toResume(request, userId);
        resumeMapper.insert(resume);
        Long resumeId = resume.getId();
        
        log.info("简历主表创建成功，resumeId: {}", resumeId);
        
        // 2. 保存教育经历
        if (request.getEducations() != null && !request.getEducations().isEmpty()) {
            List<ResumeEducation> educations = new ArrayList<>();
            for (int i = 0; i < request.getEducations().size(); i++) {
                ResumeEducation education = resumeConverter.toResumeEducation(
                        request.getEducations().get(i), resumeId, i);
                educations.add(education);
            }
            educationMapper.batchInsert(educations);
            log.info("保存了 {} 条教育经历", educations.size());
        }
        
        // 3. 保存工作经历
        if (request.getWorkExperiences() != null && !request.getWorkExperiences().isEmpty()) {
            List<ResumeWorkExperience> experiences = new ArrayList<>();
            for (int i = 0; i < request.getWorkExperiences().size(); i++) {
                ResumeWorkExperience experience = resumeConverter.toResumeWorkExperience(
                        request.getWorkExperiences().get(i), resumeId, i);
                experiences.add(experience);
            }
            workExperienceMapper.batchInsert(experiences);
            log.info("保存了 {} 条工作经历", experiences.size());
        }
        
        // 4. 保存项目经历
        if (request.getProjects() != null && !request.getProjects().isEmpty()) {
            List<ResumeProject> projects = new ArrayList<>();
            for (int i = 0; i < request.getProjects().size(); i++) {
                ResumeProject project = resumeConverter.toResumeProject(
                        request.getProjects().get(i), resumeId, i);
                projects.add(project);
            }
            projectMapper.batchInsert(projects);
            log.info("保存了 {} 条项目经历", projects.size());
        }
        
        // 5. 保存技能
        if (request.getSkills() != null && !request.getSkills().isEmpty()) {
            List<ResumeSkill> skills = new ArrayList<>();
            for (int i = 0; i < request.getSkills().size(); i++) {
                ResumeSkill skill = resumeConverter.toResumeSkill(
                        request.getSkills().get(i), resumeId, i);
                skills.add(skill);
            }
            skillMapper.batchInsert(skills);
            log.info("保存了 {} 个技能", skills.size());
        }
        
        // 6. 保存证书
        if (request.getCertificates() != null && !request.getCertificates().isEmpty()) {
            List<ResumeCertificate> certificates = new ArrayList<>();
            for (int i = 0; i < request.getCertificates().size(); i++) {
                ResumeCertificate certificate = resumeConverter.toResumeCertificate(
                        request.getCertificates().get(i), resumeId, i);
                certificates.add(certificate);
            }
            certificateMapper.batchInsert(certificates);
            log.info("保存了 {} 个证书", certificates.size());
        }
        
        // 7. 计算完整度
        Integer completeness = calculateCompleteness(resumeId);
        resume.setCompletenessScore(completeness);
        resumeMapper.updateById(resume);
        
        log.info("简历创建完成，resumeId: {}, 完整度: {}", resumeId, completeness);
        return resumeId;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResume(Long resumeId, Long userId, UpdateResumeRequest request) {
        log.info("开始更新简历，resumeId: {}, userId: {}", resumeId, userId);
        
        // 1. 权限校验
        Resume existResume = resumeMapper.selectById(resumeId);
        if (existResume == null) {
            throw new BusinessException("简历不存在");
        }
        if (!existResume.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此简历");
        }
        
        // 2. 更新简历主表
        Resume updateResume = new Resume();
        updateResume.setId(resumeId);
        updateResume.setName(request.getName());
        updateResume.setRealName(request.getRealName());
        updateResume.setPhone(request.getPhone());
        updateResume.setEmail(request.getEmail());
        updateResume.setGender(request.getGender());
        updateResume.setAge(request.getAge());
        updateResume.setBirthday(request.getBirthday());
        updateResume.setCity(request.getCity());
        updateResume.setAddress(request.getAddress());
        updateResume.setWorkYears(request.getWorkYears());
        updateResume.setEducationLevel(request.getEducationLevel());
        updateResume.setExpectedSalaryMin(request.getExpectedSalaryMin());
        updateResume.setExpectedSalaryMax(request.getExpectedSalaryMax());
        updateResume.setExpectedCity(request.getExpectedCity());
        updateResume.setExpectedPosition(request.getExpectedPosition());
        updateResume.setSelfIntroduction(request.getSelfIntroduction());
        updateResume.setTemplateId(request.getTemplateId());
        resumeMapper.updateById(updateResume);
        
        // 3. 更新子表（先删后增）
        if (request.getEducations() != null) {
            educationMapper.deleteByResumeId(resumeId);
            if (!request.getEducations().isEmpty()) {
                List<ResumeEducation> educations = new ArrayList<>();
                for (int i = 0; i < request.getEducations().size(); i++) {
                    ResumeEducation education = resumeConverter.toResumeEducation(
                            request.getEducations().get(i), resumeId, i);
                    educations.add(education);
                }
                educationMapper.batchInsert(educations);
            }
        }
        
        if (request.getWorkExperiences() != null) {
            workExperienceMapper.deleteByResumeId(resumeId);
            if (!request.getWorkExperiences().isEmpty()) {
                List<ResumeWorkExperience> experiences = new ArrayList<>();
                for (int i = 0; i < request.getWorkExperiences().size(); i++) {
                    ResumeWorkExperience experience = resumeConverter.toResumeWorkExperience(
                            request.getWorkExperiences().get(i), resumeId, i);
                    experiences.add(experience);
                }
                workExperienceMapper.batchInsert(experiences);
            }
        }
        
        if (request.getProjects() != null) {
            projectMapper.deleteByResumeId(resumeId);
            if (!request.getProjects().isEmpty()) {
                List<ResumeProject> projects = new ArrayList<>();
                for (int i = 0; i < request.getProjects().size(); i++) {
                    ResumeProject project = resumeConverter.toResumeProject(
                            request.getProjects().get(i), resumeId, i);
                    projects.add(project);
                }
                projectMapper.batchInsert(projects);
            }
        }
        
        if (request.getSkills() != null) {
            skillMapper.deleteByResumeId(resumeId);
            if (!request.getSkills().isEmpty()) {
                List<ResumeSkill> skills = new ArrayList<>();
                for (int i = 0; i < request.getSkills().size(); i++) {
                    ResumeSkill skill = resumeConverter.toResumeSkill(
                            request.getSkills().get(i), resumeId, i);
                    skills.add(skill);
                }
                skillMapper.batchInsert(skills);
            }
        }
        
        if (request.getCertificates() != null) {
            certificateMapper.deleteByResumeId(resumeId);
            if (!request.getCertificates().isEmpty()) {
                List<ResumeCertificate> certificates = new ArrayList<>();
                for (int i = 0; i < request.getCertificates().size(); i++) {
                    ResumeCertificate certificate = resumeConverter.toResumeCertificate(
                            request.getCertificates().get(i), resumeId, i);
                    certificates.add(certificate);
                }
                certificateMapper.batchInsert(certificates);
            }
        }
        
        // 4. 重新计算完整度
        Integer completeness = calculateCompleteness(resumeId);
        updateResume.setCompletenessScore(completeness);
        resumeMapper.updateById(updateResume);
        
        // 5. 清除缓存
        clearCache(resumeId);
        
        log.info("简历更新完成，resumeId: {}, 完整度: {}", resumeId, completeness);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResume(Long resumeId, Long userId) {
        log.info("开始删除简历，resumeId: {}, userId: {}", resumeId, userId);
        
        // 1. 权限校验
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此简历");
        }
        
        // 2. 逻辑删除简历
        resumeMapper.deleteById(resumeId);
        
        // 3. 物理删除子表数据
        educationMapper.deleteByResumeId(resumeId);
        workExperienceMapper.deleteByResumeId(resumeId);
        projectMapper.deleteByResumeId(resumeId);
        skillMapper.deleteByResumeId(resumeId);
        certificateMapper.deleteByResumeId(resumeId);
        
        // 4. 清除缓存
        clearCache(resumeId);
        
        log.info("简历删除成功，resumeId: {}", resumeId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultResume(Long resumeId, Long userId) {
        log.info("开始设置默认简历，resumeId: {}, userId: {}", resumeId, userId);
        
        // 1. 权限校验
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此简历");
        }
        
        // 2. 取消该用户所有简历的默认状态
        resumeMapper.cancelDefaultStatus(userId);
        
        // 3. 设置当前简历为默认
        Resume updateResume = new Resume();
        updateResume.setId(resumeId);
        updateResume.setIsDefault(1);
        resumeMapper.updateById(updateResume);
        
        // 4. 清除缓存
        clearCache(resumeId);
        
        log.info("默认简历设置成功，resumeId: {}", resumeId);
    }
    
    @Override
    public ResumeDetailVO getResumeDetail(Long resumeId, Long userId) {
        log.info("获取简历详情，resumeId: {}, userId: {}", resumeId, userId);
        
        // 1. 尝试从缓存获取
        String cacheKey = RESUME_CACHE_KEY + resumeId;
        ResumeDetailVO cachedVO = (ResumeDetailVO) redisTemplate.opsForValue().get(cacheKey);
        if (cachedVO != null) {
            log.info("从缓存获取简历详情，resumeId: {}", resumeId);
            return cachedVO;
        }
        
        // 2. 从数据库查询
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        // 3. 权限校验（允许简历所有者或HR查看）
        if (!resume.getUserId().equals(userId)) {
            // 检查是否为HR用户且正在查看投递相关的简历
            User currentUser = userMapper.selectById(userId);
            if (currentUser == null || currentUser.getUserType() != 2) {
                // 不是HR用户，拒绝访问
                throw new BusinessException("无权查看此简历");
            }
            // HR用户可以查看，但需要记录日志
            log.info("HR用户查看求职者简历，hrUserId: {}, resumeOwnerId: {}, resumeId: {}", 
                    userId, resume.getUserId(), resumeId);
        }
        
        // 4. 查询子表数据
        List<ResumeEducation> educations = educationMapper.selectByResumeId(resumeId);
        List<ResumeWorkExperience> workExperiences = workExperienceMapper.selectByResumeId(resumeId);
        List<ResumeProject> projects = projectMapper.selectByResumeId(resumeId);
        List<ResumeSkill> skills = skillMapper.selectByResumeId(resumeId);
        List<ResumeCertificate> certificates = certificateMapper.selectByResumeId(resumeId);
        
        // 5. 转换为VO
        ResumeDetailVO detailVO = resumeConverter.toFullDetailVO(
                resume, educations, workExperiences, projects, skills, certificates);
        
        // 6. 存入缓存
        redisTemplate.opsForValue().set(cacheKey, detailVO, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        log.info("简历详情已缓存，resumeId: {}", resumeId);
        
        return detailVO;
    }
    
    @Override
    public List<Resume> getUserResumes(Long userId) {
        log.info("获取用户简历列表，userId: {}", userId);
        return resumeMapper.selectByUserId(userId);
    }
    
    @Override
    public Resume getDefaultResume(Long userId) {
        log.info("获取用户默认简历，userId: {}", userId);
        return resumeMapper.selectDefaultByUserId(userId);
    }
    
    @Override
    public Integer calculateCompleteness(Long resumeId) {
        log.info("计算简历完整度，resumeId: {}", resumeId);
        
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        
        int score = 0;
        int maxScore = 100;
        
        // 基本信息（40分）
        if (resume.getRealName() != null && !resume.getRealName().isEmpty()) score += 5;
        if (resume.getPhone() != null && !resume.getPhone().isEmpty()) score += 5;
        if (resume.getEmail() != null && !resume.getEmail().isEmpty()) score += 5;
        if (resume.getGender() != null) score += 3;
        if (resume.getAge() != null) score += 2;
        if (resume.getCity() != null && !resume.getCity().isEmpty()) score += 5;
        if (resume.getWorkYears() != null) score += 5;
        if (resume.getEducationLevel() != null && !resume.getEducationLevel().isEmpty()) score += 5;
        if (resume.getExpectedPosition() != null && !resume.getExpectedPosition().isEmpty()) score += 5;
        
        // 教育经历（15分）
        List<ResumeEducation> educations = educationMapper.selectByResumeId(resumeId);
        if (educations != null && !educations.isEmpty()) {
            score += 15;
        }
        
        // 工作经历（20分）
        List<ResumeWorkExperience> experiences = workExperienceMapper.selectByResumeId(resumeId);
        if (experiences != null && !experiences.isEmpty()) {
            score += 20;
        }
        
        // 项目经历（10分）
        List<ResumeProject> projects = projectMapper.selectByResumeId(resumeId);
        if (projects != null && !projects.isEmpty()) {
            score += 10;
        }
        
        // 技能（10分）
        List<ResumeSkill> skills = skillMapper.selectByResumeId(resumeId);
        if (skills != null && !skills.isEmpty()) {
            score += 10;
        }
        
        // 自我介绍（5分）
        if (resume.getSelfIntroduction() != null && !resume.getSelfIntroduction().isEmpty()) {
            score += 5;
        }
        
        // 确保不超过100分
        score = Math.min(score, maxScore);
        
        log.info("简历完整度计算完成，resumeId: {}, score: {}", resumeId, score);
        return score;
    }
    
    /**
     * 清除缓存
     */
    private void clearCache(Long resumeId) {
        String cacheKey = RESUME_CACHE_KEY + resumeId;
        redisTemplate.delete(cacheKey);
        log.info("缓存已清除，resumeId: {}", resumeId);
    }
}
