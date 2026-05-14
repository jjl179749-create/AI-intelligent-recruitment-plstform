package org.example.recsystem.module.ai.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 解析结果VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)  // 忽略AI返回的未知字段（如_name等）
public class ParseResultVO {
    
    private Long logId;
    
    private Integer status;
    
    private String statusDesc;
    
    // 基本信息
    private String name;
    private String phone;
    private String email;
    private String city;
    
    // 教育经历
    @JsonProperty("educations")
    private List<EducationInfo> educations;
    
    // 工作经历
    @JsonProperty("work_experiences")
    private List<WorkExperienceInfo> workExperiences;
    
    // 项目经历
    @JsonProperty("projects")
    private List<ProjectInfo> projects;
    
    // 技能
    @JsonProperty("skills")
    private List<SkillInfo> skills;
    
    // 原始文本
    private String rawText;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EducationInfo {
        private String school;
        private String major;
        private String degree;
        
        @JsonProperty("start_date")
        private String startDate;
        
        @JsonProperty("end_date")
        private String endDate;
        
        private String gpa;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkExperienceInfo {
        private String company;
        private String position;
        private String department;
        
        @JsonProperty("start_date")
        private String startDate;
        
        @JsonProperty("end_date")
        private String endDate;
        
        @JsonProperty("work_content")
        private String description;
        
        private String achievements;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectInfo {
        @JsonProperty("project_name")
        private String projectName;
        
        private String role;
        
        @JsonProperty("tech_stack")
        private String techStack;
        
        private String description;
        private String achievements;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillInfo {
        @JsonProperty("skill_name")
        private String skillName;
        
        private String category;
        private Integer proficiency;
    }
}
