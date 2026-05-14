package org.example.recsystem.module.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.user.dto.request.AddEducationRequest;
import org.example.recsystem.module.user.dto.request.AddWorkExperienceRequest;
import org.example.recsystem.module.user.dto.request.UpdateEnterpriseProfileRequest;
import org.example.recsystem.module.user.dto.request.UpdateJobSeekerProfileRequest;
import org.example.recsystem.module.user.dto.response.ProfileVO;
import org.example.recsystem.module.user.dto.response.UserInfoVO;
import org.example.recsystem.module.user.entity.Education;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.entity.JobSeekerProfile;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.entity.WorkExperience;
import org.example.recsystem.module.user.service.ProfileService;
import org.example.recsystem.module.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 档案控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "档案管理", description = "求职者档案、教育经历、工作经历、企业档案管理")
public class ProfileController {
    
    private final ProfileService profileService;
    private final UserService userService;
    
    // ==================== 求职者档案相关 ====================
    
    /**
     * 获取求职者档案（包含教育和工作经历）
     *
     * @param token JWT Token
     * @return 档案信息VO
     */
    @GetMapping("/seeker")
    @Operation(summary = "获取求职者档案", description = "包含用户信息、档案信息、教育经历、工作经历")
    public Result<ProfileVO> getJobSeekerProfile(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取求职者档案");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        // 获取用户基本信息
        User user = userService.getUserById(userId);
        UserInfoVO userInfoVO = convertToUserInfoVO(user);
        
        // 获取求职者档案
        JobSeekerProfile profile = profileService.getJobSeekerProfile(userId);
        
        // 获取教育经历列表
        List<Education> educations = profileService.getEducations(userId);
        
        // 获取工作经历列表
        List<WorkExperience> workExperiences = profileService.getWorkExperiences(userId);
        
        // 组装VO
        ProfileVO profileVO = ProfileVO.builder()
                .userInfo(userInfoVO)
                .jobSeekerProfile(profile)
                .educations(educations)
                .workExperiences(workExperiences)
                .build();
        
        return Result.success(profileVO);
    }
    
    /**
     * 更新求职者档案
     *
     * @param token JWT Token
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/seeker")
    @Operation(summary = "更新求职者档案", description = "更新求职者基本信息")
    public Result<Void> updateJobSeekerProfile(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody UpdateJobSeekerProfileRequest request) {
        log.info("更新求职者档案");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        profileService.updateJobSeekerProfile(userId, request);
        return Result.success("档案更新成功", null);
    }
    
    // ==================== 教育经历相关 ====================
    
    /**
     * 获取教育经历列表
     *
     * @param token JWT Token
     * @return 教育经历列表
     */
    @GetMapping("/educations")
    @Operation(summary = "获取教育经历列表", description = "按排序字段返回教育经历")
    public Result<List<Education>> getEducations(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取教育经历列表");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        List<Education> educations = profileService.getEducations(userId);
        return Result.success(educations);
    }
    
    /**
     * 添加教育经历
     *
     * @param token JWT Token
     * @param request 添加请求
     * @return 教育经历ID
     */
    @PostMapping("/education")
    @Operation(summary = "添加教育经历", description = "添加一条新的教育经历")
    public Result<Long> addEducation(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody AddEducationRequest request) {
        log.info("添加教育经历");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        Long educationId = profileService.addEducation(userId, request);
        return Result.success("教育经历添加成功", educationId);
    }
    
    /**
     * 更新教育经历
     *
     * @param id 教育经历ID
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/education/{id}")
    @Operation(summary = "更新教育经历", description = "根据ID更新教育经历")
    public Result<Void> updateEducation(
            @Parameter(description = "教育经历ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AddEducationRequest request) {
        log.info("更新教育经历，ID：{}", id);
        
        profileService.updateEducation(id, request);
        return Result.success("教育经历更新成功", null);
    }
    
    /**
     * 删除教育经历
     *
     * @param id 教育经历ID
     * @return 操作结果
     */
    @DeleteMapping("/education/{id}")
    @Operation(summary = "删除教育经历", description = "根据ID删除教育经历")
    public Result<Void> deleteEducation(
            @Parameter(description = "教育经历ID", required = true)
            @PathVariable Long id) {
        log.info("删除教育经历，ID：{}", id);
        
        profileService.deleteEducation(id);
        return Result.success("教育经历删除成功", null);
    }
    
    // ==================== 工作经历相关 ====================
    
    /**
     * 获取工作经历列表
     *
     * @param token JWT Token
     * @return 工作经历列表
     */
    @GetMapping("/work-experiences")
    @Operation(summary = "获取工作经历列表", description = "按排序字段返回工作经历")
    public Result<List<WorkExperience>> getWorkExperiences(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取工作经历列表");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        List<WorkExperience> workExperiences = profileService.getWorkExperiences(userId);
        return Result.success(workExperiences);
    }
    
    /**
     * 添加工作经历
     *
     * @param token JWT Token
     * @param request 添加请求
     * @return 工作经历ID
     */
    @PostMapping("/work-experience")
    @Operation(summary = "添加工作经历", description = "添加一条新的工作经历")
    public Result<Long> addWorkExperience(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody AddWorkExperienceRequest request) {
        log.info("添加工作经历");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        Long experienceId = profileService.addWorkExperience(userId, request);
        return Result.success("工作经历添加成功", experienceId);
    }
    
    /**
     * 更新工作经历
     *
     * @param id 工作经历ID
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/work-experience/{id}")
    @Operation(summary = "更新工作经历", description = "根据ID更新工作经历")
    public Result<Void> updateWorkExperience(
            @Parameter(description = "工作经历ID", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AddWorkExperienceRequest request) {
        log.info("更新工作经历，ID：{}", id);
        
        profileService.updateWorkExperience(id, request);
        return Result.success("工作经历更新成功", null);
    }
    
    /**
     * 删除工作经历
     *
     * @param id 工作经历ID
     * @return 操作结果
     */
    @DeleteMapping("/work-experience/{id}")
    @Operation(summary = "删除工作经历", description = "根据ID删除工作经历")
    public Result<Void> deleteWorkExperience(
            @Parameter(description = "工作经历ID", required = true)
            @PathVariable Long id) {
        log.info("删除工作经历，ID：{}", id);
        
        profileService.deleteWorkExperience(id);
        return Result.success("工作经历删除成功", null);
    }
    
    // ==================== 企业档案相关 ====================
    
    /**
     * 获取企业档案
     *
     * @param token JWT Token
     * @return 企业档案
     */
    @GetMapping("/enterprise")
    @Operation(summary = "获取企业档案", description = "获取当前用户的企业档案信息")
    public Result<EnterpriseProfile> getEnterpriseProfile(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取企业档案");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        EnterpriseProfile profile = profileService.getEnterpriseProfile(userId);
        return Result.success(profile);
    }
    
    /**
     * 更新企业档案
     *
     * @param token JWT Token
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/enterprise")
    @Operation(summary = "更新企业档案", description = "更新企业基本信息和认证信息")
    public Result<Void> updateEnterpriseProfile(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody UpdateEnterpriseProfileRequest request) {
        log.info("更新企业档案");
        
        // 从Token获取用户ID
        Long userId = getUserIdFromToken(token);
        
        profileService.updateEnterpriseProfile(userId, request);
        return Result.success("企业档案更新成功", null);
    }
    
    // ==================== 私有方法 ====================
    
    /**
     * 从Token中提取用户ID
     *
     * @param authHeader Authorization头
     * @return 用户ID
     */
    private Long getUserIdFromToken(String authHeader) {
        // 去除Bearer前缀
        String token = authHeader;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }
        
        // 通过Token获取用户
        User user = userService.getUserByToken(token);
        return user.getId();
    }
    
    /**
     * 将User实体转换为UserInfoVO
     *
     * @param user 用户实体
     * @return UserInfoVO
     */
    private UserInfoVO convertToUserInfoVO(User user) {
        return UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .userType(user.getUserType())
                .status(user.getStatus())
                .avatar(user.getAvatar())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }
}
