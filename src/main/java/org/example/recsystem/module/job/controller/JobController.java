package org.example.recsystem.module.job.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.job.dto.request.CreateJobRequest;
import org.example.recsystem.module.job.dto.request.JobSearchRequest;
import org.example.recsystem.module.job.dto.request.UpdateJobRequest;
import org.example.recsystem.module.job.dto.response.JobDetailVO;
import org.example.recsystem.module.job.dto.response.JobVO;
import org.example.recsystem.module.job.service.JobService;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.mapper.EnterpriseProfileMapper;
import org.example.recsystem.module.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 岗位控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/job")
@RequiredArgsConstructor
@Tag(name = "岗位管理", description = "岗位发布、搜索、详情等接口")
public class JobController {
    
    private final JobService jobService;
    private final UserService userService;
    private final EnterpriseProfileMapper enterpriseProfileMapper;
    
    /**
     * 创建岗位
     */
    @PostMapping
    @Operation(summary = "创建岗位", description = "企业HR发布新岗位")
    public Result<Long> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("创建岗位，title: {}", request.getTitle());
        
        Long userId = getUserIdFromToken(token);
        Long jobId = jobService.createJob(request, userId);
        
        return Result.success("岗位创建成功", jobId);
    }
    
    /**
     * 更新岗位
     */
    @PutMapping("/{jobId}")
    @Operation(summary = "更新岗位", description = "修改岗位信息")
    public Result<Void> updateJob(
            @Parameter(description = "岗位ID", required = true)
            @PathVariable Long jobId,
            @Valid @RequestBody UpdateJobRequest request,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("更新岗位，jobId: {}", jobId);
        
        Long userId = getUserIdFromToken(token);
        jobService.updateJob(jobId, request, userId);
        
        return Result.success("岗位更新成功", null);
    }
    
    /**
     * 删除岗位
     */
    @DeleteMapping("/{jobId}")
    @Operation(summary = "删除岗位", description = "逻辑删除岗位")
    public Result<Void> deleteJob(
            @Parameter(description = "岗位ID", required = true)
            @PathVariable Long jobId,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("删除岗位，jobId: {}", jobId);
        
        Long userId = getUserIdFromToken(token);
        jobService.deleteJob(jobId, userId);
        
        return Result.success("岗位删除成功", null);
    }
    
    /**
     * 下架岗位
     */
    @PutMapping("/{jobId}/offline")
    @Operation(summary = "下架岗位", description = "将岗位状态改为已下架")
    public Result<Void> offlineJob(
            @Parameter(description = "岗位ID", required = true)
            @PathVariable Long jobId,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("下架岗位，jobId: {}", jobId);
        
        Long userId = getUserIdFromToken(token);
        jobService.offlineJob(jobId, userId);
        
        return Result.success("岗位下架成功", null);
    }
    
    /**
     * 刷新岗位
     */
    @PutMapping("/{jobId}/refresh")
    @Operation(summary = "刷新岗位", description = "更新岗位刷新时间，提升排名")
    public Result<Void> refreshJob(
            @Parameter(description = "岗位ID", required = true)
            @PathVariable Long jobId,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("刷新岗位，jobId: {}", jobId);
        
        Long userId = getUserIdFromToken(token);
        jobService.refreshJob(jobId, userId);
        
        return Result.success("岗位刷新成功", null);
    }
    
    /**
     * 获取岗位详情
     */
    @GetMapping("/{jobId}")
    @Operation(summary = "获取岗位详情", description = "包含技能标签和匹配度")
    public Result<JobDetailVO> getJobDetail(
            @Parameter(description = "岗位ID", required = true)
            @PathVariable Long jobId,
            @Parameter(description = "JWT Token（可选）")
            @RequestHeader(value = "Authorization", required = false) String token) {
        log.info("获取岗位详情，jobId: {}", jobId);
        
        Long userId = token != null ? getUserIdFromToken(token) : null;
        JobDetailVO detail = jobService.getJobDetail(jobId, userId);
        
        return Result.success(detail);
    }
    
    /**
     * 搜索岗位
     */
    @GetMapping("/search")
    @Operation(summary = "搜索岗位", description = "支持多条件筛选和分页")
    public Result<Map<String, Object>> searchJobs(
            JobSearchRequest request,
            @Parameter(description = "JWT Token（可选）")
            @RequestHeader(value = "Authorization", required = false) String token) {
        log.info("搜索岗位，keyword: {}, city: {}", request.getKeyword(), request.getCity());
        
        Long userId = token != null ? getUserIdFromToken(token) : null;
        List<JobVO> jobs = jobService.searchJobs(request, userId);
        long total = jobService.countSearchJobs(request);
        
        // 构造分页响应
        Map<String, Object> result = new HashMap<>();
        result.put("records", jobs);
        result.put("total", total);
        result.put("pageNum", request.getPageNum());
        result.put("pageSize", request.getPageSize());
        
        return Result.success(result);
    }
    
    /**
     * 获取热门岗位
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门岗位", description = "按浏览量和投递数排序")
    public Result<List<JobVO>> getHotJobs(
            @Parameter(description = "数量限制")
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("获取热门岗位，limit: {}", limit);
        
        List<JobVO> jobs = jobService.getHotJobs(limit);
        
        return Result.success(jobs);
    }
    
    /**
     * 获取企业发布的岗位
     */
    @GetMapping("/company/{companyId}")
    @Operation(summary = "获取企业岗位列表", description = "查询某企业发布的所有岗位（companyId可以是用户ID或企业档案ID）")
    public Result<Map<String, Object>> getCompanyJobs(
            @Parameter(description = "企业ID或用户ID", required = true)
            @PathVariable Long companyId,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("获取企业岗位列表，companyId: {}", companyId);
        
        // 如果传入的是用户ID，需要先查询企业档案ID
        Long actualCompanyId = companyId;
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(companyId);
        if (profile != null) {
            // 如果找到企业档案，使用企业档案ID
            actualCompanyId = profile.getId();
            log.info("用户ID {} 对应的企业档案ID为 {}", companyId, actualCompanyId);
        } else {
            log.warn("未找到用户ID {} 对应的企业档案，尝试直接使用作为企业档案ID", companyId);
        }
        
        List<JobVO> jobs = jobService.getCompanyJobs(actualCompanyId, pageNum, pageSize);
        long total = jobService.countCompanyJobs(actualCompanyId);
        
        // 构造分页响应
        Map<String, Object> result = new HashMap<>();
        result.put("records", jobs);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.success(result);
    }
    
    /**
     * 根据技能推荐岗位
     */
    @GetMapping("/recommend")
    @Operation(summary = "技能推荐岗位", description = "根据技能标签推荐相关岗位")
    public Result<List<JobVO>> recommendJobs(
            @Parameter(description = "技能列表", required = true)
            @RequestParam List<String> skills,
            @Parameter(description = "JWT Token（可选）")
            @RequestHeader(value = "Authorization", required = false) String token,
            @Parameter(description = "数量限制")
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("根据技能推荐岗位，skills: {}", skills);
        
        Long userId = token != null ? getUserIdFromToken(token) : null;
        List<JobVO> jobs = jobService.recommendJobsBySkills(skills, userId, limit);
        
        return Result.success(jobs);
    }
    
    /**
     * 从Token中获取用户ID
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
}
