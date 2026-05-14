package org.example.recsystem.module.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.recsystem.module.user.entity.Education;
import org.example.recsystem.module.user.entity.JobSeekerProfile;
import org.example.recsystem.module.user.entity.WorkExperience;

import java.io.Serializable;
import java.util.List;

/**
 * 档案信息VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户基本信息
     */
    private UserInfoVO userInfo;
    
    /**
     * 求职者档案
     */
    private JobSeekerProfile jobSeekerProfile;
    
    /**
     * 教育经历列表
     */
    private List<Education> educations;
    
    /**
     * 工作经历列表
     */
    private List<WorkExperience> workExperiences;
}
