package org.example.recsystem.module.ai.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.ai.service.ResumeKnowledgeService;
import org.example.recsystem.module.resume.entity.Resume;
import org.example.recsystem.module.resume.entity.ResumeEducation;
import org.example.recsystem.module.resume.entity.ResumeProject;
import org.example.recsystem.module.resume.entity.ResumeSkill;
import org.example.recsystem.module.resume.entity.ResumeWorkExperience;
import org.example.recsystem.module.resume.mapper.ResumeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 简历知识库服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeKnowledgeServiceImpl implements ResumeKnowledgeService {
    
    private final ResumeMapper resumeMapper;
    
    @Override
    public List<Resume> getUserResumes(Long userId) {
        return resumeMapper.selectByUserId(userId);
    }
    
    @Override
    public String getResumeSummary(Long userId) {
        List<Resume> resumes = getUserResumes(userId);
        
        if (resumes == null || resumes.isEmpty()) {
            return "用户暂无简历";
        }
        
        // 取最新的一份简历
        Resume resume = resumes.get(0);
        
        StringBuilder summary = new StringBuilder();
        summary.append("【基本信息】\n");
        if (resume.getRealName() != null) summary.append("- 姓名：").append(resume.getRealName()).append("\n");
        if (resume.getCity() != null) summary.append("- 城市：").append(resume.getCity()).append("\n");
        if (resume.getEducationLevel() != null) summary.append("- 学历：").append(resume.getEducationLevel()).append("\n");
        if (resume.getWorkYears() != null) summary.append("- 工作年限：").append(resume.getWorkYears()).append("年\n");
        if (resume.getExpectedPosition() != null) summary.append("- 期望职位：").append(resume.getExpectedPosition()).append("\n");
        
        // 教育经历
        if (resume.getEducations() != null && !resume.getEducations().isEmpty()) {
            summary.append("\n【教育背景】\n");
            for (ResumeEducation edu : resume.getEducations()) {
                summary.append("- ").append(edu.getSchool());
                if (edu.getMajor() != null) summary.append(" ").append(edu.getMajor());
                if (edu.getDegree() != null) summary.append(" ").append(edu.getDegree());
                summary.append("\n");
            }
        }
        
        // 工作经历
        if (resume.getWorkExperiences() != null && !resume.getWorkExperiences().isEmpty()) {
            summary.append("\n【工作经历】\n");
            for (ResumeWorkExperience work : resume.getWorkExperiences()) {
                summary.append("- ").append(work.getCompany());
                if (work.getPosition() != null) summary.append(" - ").append(work.getPosition());
                summary.append("\n");
            }
        }
        
        // 技能清单
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            summary.append("\n【技能特长】\n");
            for (ResumeSkill skill : resume.getSkills()) {
                summary.append("- ").append(skill.getSkillName());
                if (skill.getProficiency() != null) summary.append(" (熟练度:").append(skill.getProficiency()).append("%)");
                summary.append("\n");
            }
        }
        
        // 项目经历
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            summary.append("\n【项目经验】\n");
            for (ResumeProject project : resume.getProjects()) {
                summary.append("- ").append(project.getProjectName());
                if (project.getRole() != null) summary.append(" - ").append(project.getRole());
                summary.append("\n");
            }
        }
        
        return summary.toString();
    }
    
    @Override
    public String analyzeResumeCompleteness(Long userId) {
        List<Resume> resumes = getUserResumes(userId);
        
        if (resumes == null || resumes.isEmpty()) {
            return "您还没有创建简历，建议先创建一份完整的简历。";
        }
        
        Resume resume = resumes.get(0);
        StringBuilder analysis = new StringBuilder();
        
        int completenessScore = 0;
        int totalItems = 0;
        
        // 检查基本信息
        totalItems += 5;
        if (resume.getRealName() != null) completenessScore++;
        if (resume.getPhone() != null) completenessScore++;
        if (resume.getEmail() != null) completenessScore++;
        if (resume.getCity() != null) completenessScore++;
        if (resume.getEducationLevel() != null) completenessScore++;
        
        // 检查教育经历
        totalItems++;
        if (resume.getEducations() != null && !resume.getEducations().isEmpty()) {
            completenessScore++;
        }
        
        // 检查工作经历
        totalItems++;
        if (resume.getWorkExperiences() != null && !resume.getWorkExperiences().isEmpty()) {
            completenessScore++;
        }
        
        // 检查技能清单
        totalItems++;
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            completenessScore++;
        }
        
        // 检查项目经历
        totalItems++;
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            completenessScore++;
        }
        
        // 检查自我介绍
        totalItems++;
        if (resume.getSelfIntroduction() != null && !resume.getSelfIntroduction().isEmpty()) {
            completenessScore++;
        }
        
        double completenessRate = (double) completenessScore / totalItems * 100;
        
        analysis.append(String.format("您的简历完整度为 %.0f%% (%d/%d)。\n\n", completenessRate, completenessScore, totalItems));
        
        if (completenessRate < 60) {
            analysis.append("⚠️ 建议补充以下内容：\n");
            if (resume.getRealName() == null) analysis.append("- 真实姓名\n");
            if (resume.getPhone() == null) analysis.append("- 联系电话\n");
            if (resume.getEmail() == null) analysis.append("- 邮箱地址\n");
            if (resume.getEducations() == null || resume.getEducations().isEmpty()) {
                analysis.append("- 教育经历（至少添加一条）\n");
            }
            if (resume.getWorkExperiences() == null || resume.getWorkExperiences().isEmpty()) {
                analysis.append("- 工作经历（至少添加一条）\n");
            }
            if (resume.getSkills() == null || resume.getSkills().isEmpty()) {
                analysis.append("- 技能清单（至少添加3个技能）\n");
            }
        } else if (completenessRate < 80) {
            analysis.append("✅ 简历基本完整，可以继续优化：\n");
            if (resume.getProjects() == null || resume.getProjects().isEmpty()) {
                analysis.append("- 添加项目经历可以展示实战能力\n");
            }
            if (resume.getSelfIntroduction() == null || resume.getSelfIntroduction().isEmpty()) {
                analysis.append("- 添加自我介绍可以让HR更好地了解你\n");
            }
        } else {
            analysis.append("🎉 您的简历非常完整！可以考虑针对性优化内容质量。");
        }
        
        return analysis.toString();
    }
}
