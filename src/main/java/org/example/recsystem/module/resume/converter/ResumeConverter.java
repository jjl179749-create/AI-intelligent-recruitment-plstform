package org.example.recsystem.module.resume.converter;

import org.example.recsystem.module.resume.dto.request.CreateResumeRequest;
import org.example.recsystem.module.resume.dto.response.ResumeDetailVO;
import org.example.recsystem.module.resume.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 简历对象转换器
 */
@Component
public class ResumeConverter {
    
    /**
     * CreateResumeRequest → Resume
     */
    public Resume toResume(CreateResumeRequest request, Long userId) {
        if (request == null) {
            return null;
        }
        
        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setName(request.getName());
        resume.setRealName(request.getRealName());
        resume.setPhone(request.getPhone());
        resume.setEmail(request.getEmail());
        resume.setGender(request.getGender());
        resume.setAge(request.getAge());
        resume.setBirthday(request.getBirthday());
        resume.setCity(request.getCity());
        resume.setAddress(request.getAddress());
        resume.setWorkYears(request.getWorkYears());
        resume.setEducationLevel(request.getEducationLevel());
        resume.setExpectedSalaryMin(request.getExpectedSalaryMin());
        resume.setExpectedSalaryMax(request.getExpectedSalaryMax());
        resume.setExpectedCity(request.getExpectedCity());
        resume.setExpectedPosition(request.getExpectedPosition());
        resume.setSelfIntroduction(request.getSelfIntroduction());
        resume.setTemplateId(request.getTemplateId() != null ? request.getTemplateId() : 1);
        resume.setIsDefault(0); // 默认不是默认简历
        resume.setCompletenessScore(0); // 初始完整度为0
        resume.setStatus(0); // 初始状态为草稿
        
        return resume;
    }
    
    /**
     * Resume → ResumeDetailVO
     */
    public ResumeDetailVO toDetailVO(Resume resume) {
        if (resume == null) {
            return null;
        }
        
        return ResumeDetailVO.builder()
                .id(resume.getId())
                .name(resume.getName())
                .realName(resume.getRealName())
                .phone(resume.getPhone())
                .email(resume.getEmail())
                .gender(resume.getGender())
                .age(resume.getAge())
                .birthday(resume.getBirthday())
                .city(resume.getCity())
                .address(resume.getAddress())
                .workYears(resume.getWorkYears())
                .educationLevel(resume.getEducationLevel())
                .expectedSalaryMin(resume.getExpectedSalaryMin())
                .expectedSalaryMax(resume.getExpectedSalaryMax())
                .expectedCity(resume.getExpectedCity())
                .expectedPosition(resume.getExpectedPosition())
                .selfIntroduction(resume.getSelfIntroduction())
                .avatar(resume.getAvatar())
                .attachmentUrl(resume.getAttachmentUrl())
                .templateId(resume.getTemplateId())
                .isDefault(resume.getIsDefault())
                .completenessScore(resume.getCompletenessScore())
                .build();
    }
    
    /**
     * Resume + 子表数据 → ResumeDetailVO（完整版）
     */
    public ResumeDetailVO toFullDetailVO(Resume resume, 
                                         List<ResumeEducation> educations,
                                         List<ResumeWorkExperience> workExperiences,
                                         List<ResumeProject> projects,
                                         List<ResumeSkill> skills,
                                         List<ResumeCertificate> certificates) {
        if (resume == null) {
            return null;
        }
        
        ResumeDetailVO.ResumeDetailVOBuilder builder = ResumeDetailVO.builder()
                .id(resume.getId())
                .name(resume.getName())
                .realName(resume.getRealName())
                .phone(resume.getPhone())
                .email(resume.getEmail())
                .gender(resume.getGender())
                .age(resume.getAge())
                .birthday(resume.getBirthday())
                .city(resume.getCity())
                .address(resume.getAddress())
                .workYears(resume.getWorkYears())
                .educationLevel(resume.getEducationLevel())
                .expectedSalaryMin(resume.getExpectedSalaryMin())
                .expectedSalaryMax(resume.getExpectedSalaryMax())
                .expectedCity(resume.getExpectedCity())
                .expectedPosition(resume.getExpectedPosition())
                .selfIntroduction(resume.getSelfIntroduction())
                .avatar(resume.getAvatar())
                .attachmentUrl(resume.getAttachmentUrl())
                .templateId(resume.getTemplateId())
                .isDefault(resume.getIsDefault())
                .completenessScore(resume.getCompletenessScore());
        
        // 转换教育经历
        if (educations != null && !educations.isEmpty()) {
            builder.educations(educations.stream()
                    .map(this::toEducationVO)
                    .collect(Collectors.toList()));
        }
        
        // 转换工作经历
        if (workExperiences != null && !workExperiences.isEmpty()) {
            builder.workExperiences(workExperiences.stream()
                    .map(this::toWorkExperienceVO)
                    .collect(Collectors.toList()));
        }
        
        // 转换项目经历
        if (projects != null && !projects.isEmpty()) {
            builder.projects(projects.stream()
                    .map(this::toProjectVO)
                    .collect(Collectors.toList()));
        }
        
        // 转换技能
        if (skills != null && !skills.isEmpty()) {
            builder.skills(skills.stream()
                    .map(this::toSkillVO)
                    .collect(Collectors.toList()));
        }
        
        // 转换证书
        if (certificates != null && !certificates.isEmpty()) {
            builder.certificates(certificates.stream()
                    .map(this::toCertificateVO)
                    .collect(Collectors.toList()));
        }
        
        return builder.build();
    }
    
    /**
     * ResumeEducation → EducationVO
     */
    private ResumeDetailVO.EducationVO toEducationVO(ResumeEducation education) {
        if (education == null) {
            return null;
        }
        
        return ResumeDetailVO.EducationVO.builder()
                .id(education.getId())
                .school(education.getSchool())
                .major(education.getMajor())
                .degree(education.getDegree())
                .startDate(education.getStartDate())
                .endDate(education.getEndDate())
                .gpa(education.getGpa())
                .description(education.getDescription())
                .build();
    }
    
    /**
     * ResumeWorkExperience → WorkExperienceVO
     */
    private ResumeDetailVO.WorkExperienceVO toWorkExperienceVO(ResumeWorkExperience experience) {
        if (experience == null) {
            return null;
        }
        
        return ResumeDetailVO.WorkExperienceVO.builder()
                .id(experience.getId())
                .company(experience.getCompany())
                .position(experience.getPosition())
                .department(experience.getDepartment())
                .startDate(experience.getStartDate())
                .endDate(experience.getEndDate())
                .isCurrent(experience.getIsCurrent())
                .description(experience.getDescription())
                .achievements(experience.getAchievements())
                .build();
    }
    
    /**
     * ResumeProject → ProjectVO
     */
    private ResumeDetailVO.ProjectVO toProjectVO(ResumeProject project) {
        if (project == null) {
            return null;
        }
        
        return ResumeDetailVO.ProjectVO.builder()
                .id(project.getId())
                .projectName(project.getProjectName())
                .role(project.getRole())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .techStack(project.getTechStack())
                .description(project.getDescription())
                .responsibilities(project.getResponsibilities())
                .achievements(project.getAchievements())
                .build();
    }
    
    /**
     * ResumeSkill → SkillVO
     */
    private ResumeDetailVO.SkillVO toSkillVO(ResumeSkill skill) {
        if (skill == null) {
            return null;
        }
        
        return ResumeDetailVO.SkillVO.builder()
                .id(skill.getId())
                .skillName(skill.getSkillName())
                .proficiency(skill.getProficiency())
                .category(skill.getCategory())
                .build();
    }
    
    /**
     * ResumeCertificate → CertificateVO
     */
    private ResumeDetailVO.CertificateVO toCertificateVO(ResumeCertificate certificate) {
        if (certificate == null) {
            return null;
        }
        
        return ResumeDetailVO.CertificateVO.builder()
                .id(certificate.getId())
                .certificateName(certificate.getCertificateName())
                .issuer(certificate.getIssuer())
                .issueDate(certificate.getIssueDate())
                .certificateNo(certificate.getCertificateNo())
                .build();
    }
    
    /**
     * EducationDTO → ResumeEducation
     */
    public ResumeEducation toResumeEducation(CreateResumeRequest.EducationDTO dto, Long resumeId, int sortOrder) {
        if (dto == null) {
            return null;
        }
        
        ResumeEducation education = new ResumeEducation();
        education.setResumeId(resumeId);
        education.setSchool(dto.getSchool());
        education.setMajor(dto.getMajor());
        education.setDegree(dto.getDegree());
        education.setStartDate(dto.getStartDate());
        education.setEndDate(dto.getEndDate());
        education.setGpa(dto.getGpa());
        education.setDescription(dto.getDescription());
        education.setSortOrder(sortOrder);
        
        return education;
    }
    
    /**
     * WorkExperienceDTO → ResumeWorkExperience
     */
    public ResumeWorkExperience toResumeWorkExperience(CreateResumeRequest.WorkExperienceDTO dto, Long resumeId, int sortOrder) {
        if (dto == null) {
            return null;
        }
        
        ResumeWorkExperience experience = new ResumeWorkExperience();
        experience.setResumeId(resumeId);
        experience.setCompany(dto.getCompany());
        experience.setPosition(dto.getPosition());
        experience.setDepartment(dto.getDepartment());
        experience.setStartDate(dto.getStartDate());
        experience.setEndDate(dto.getEndDate());
        experience.setIsCurrent(dto.getIsCurrent());
        experience.setDescription(dto.getDescription());
        experience.setAchievements(dto.getAchievements());
        experience.setSortOrder(sortOrder);
        
        return experience;
    }
    
    /**
     * ProjectDTO → ResumeProject
     */
    public ResumeProject toResumeProject(CreateResumeRequest.ProjectDTO dto, Long resumeId, int sortOrder) {
        if (dto == null) {
            return null;
        }
        
        ResumeProject project = new ResumeProject();
        project.setResumeId(resumeId);
        project.setProjectName(dto.getProjectName());
        project.setRole(dto.getRole());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        project.setTechStack(dto.getTechStack());
        project.setDescription(dto.getDescription());
        project.setResponsibilities(dto.getResponsibilities());
        project.setAchievements(dto.getAchievements());
        project.setSortOrder(sortOrder);
        
        return project;
    }
    
    /**
     * SkillDTO → ResumeSkill
     */
    public ResumeSkill toResumeSkill(CreateResumeRequest.SkillDTO dto, Long resumeId, int sortOrder) {
        if (dto == null) {
            return null;
        }
        
        ResumeSkill skill = new ResumeSkill();
        skill.setResumeId(resumeId);
        skill.setSkillName(dto.getSkillName());
        skill.setProficiency(dto.getProficiency());
        skill.setCategory(dto.getCategory());
        skill.setSortOrder(sortOrder);
        
        return skill;
    }
    
    /**
     * CertificateDTO → ResumeCertificate
     */
    public ResumeCertificate toResumeCertificate(CreateResumeRequest.CertificateDTO dto, Long resumeId, int sortOrder) {
        if (dto == null) {
            return null;
        }
        
        ResumeCertificate certificate = new ResumeCertificate();
        certificate.setResumeId(resumeId);
        certificate.setCertificateName(dto.getCertificateName());
        certificate.setIssuer(dto.getIssuer());
        certificate.setIssueDate(dto.getIssueDate());
        certificate.setCertificateNo(dto.getCertificateNo());
        certificate.setSortOrder(sortOrder);
        
        return certificate;
    }
}
