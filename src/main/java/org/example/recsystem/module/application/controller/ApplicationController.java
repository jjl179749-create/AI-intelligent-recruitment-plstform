package org.example.recsystem.module.application.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.application.dto.request.ApplyJobRequest;
import org.example.recsystem.module.application.dto.request.UpdateStatusRequest;
import org.example.recsystem.module.application.dto.response.ApplicationDetailVO;
import org.example.recsystem.module.application.dto.response.ApplicationVO;
import org.example.recsystem.module.application.service.ApplicationService;
import org.example.recsystem.module.common.util.JwtUtil;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.mapper.EnterpriseProfileMapper;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 投递控制器
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Slf4j
@RestController
@RequestMapping("/api/application")
@RequiredArgsConstructor
@Tag(name = "投递管理", description = "岗位投递、状态管理、查询等接口")
public class ApplicationController {
    
    private final ApplicationService applicationService;
    private final EnterpriseProfileMapper enterpriseProfileMapper;
    private final JwtUtil jwtUtil;
    
    /**
     * 投递简历
     */
    @PostMapping
    @Operation(summary = "投递简历", description = "求职者向岗位投递简历")
    public Result<Long> applyJob(
            @Valid @RequestBody ApplyJobRequest request,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("投递简历，jobId: {}, resumeId: {}", request.getJobId(), request.getResumeId());
        
        Long userId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        // 验证用户类型（必须是求职者）
        if (userType != 1) {
            return Result.error("只有求职者可以投递简历");
        }
        
        Long applicationId = applicationService.applyJob(request, userId);
        
        return Result.success("投递成功", applicationId);
    }
    
    /**
     * 撤回投递
     */
    @PutMapping("/{applicationId}/withdraw")
    @Operation(summary = "撤回投递", description = "求职者撤回已投递的岗位（仅限已投递和已查看状态）")
    public Result<Void> withdrawApplication(
            @Parameter(description = "投递ID", required = true)
            @PathVariable Long applicationId,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("撤回投递，applicationId: {}", applicationId);
        
        Long userId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        // 验证用户类型（必须是求职者）
        if (userType != 1) {
            return Result.error("只有求职者可以撤回投递");
        }
        
        applicationService.withdrawApplication(applicationId, userId);
        
        return Result.success("撤回成功", null);
    }
    
    /**
     * 更新投递状态
     */
    @PutMapping("/{applicationId}/status")
    @Operation(summary = "更新投递状态", description = "HR更新投递状态（查看、待面试、面试中、通过、拒绝）")
    public Result<Void> updateStatus(
            @Parameter(description = "投递ID", required = true)
            @PathVariable Long applicationId,
            @Valid @RequestBody UpdateStatusRequest request,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("更新投递状态，applicationId: {}, newStatus: {}", applicationId, request.getStatus());
        
        Long hrId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        // 验证用户类型（必须是HR）
        if (userType != 2) {
            return Result.error("只有HR可以更新投递状态");
        }
        
        applicationService.updateStatus(applicationId, request, hrId);
        
        return Result.success("状态更新成功", null);
    }
    
    /**
     * 获取投递详情
     */
    @GetMapping("/{applicationId}")
    @Operation(summary = "获取投递详情", description = "包含状态历史记录")
    public Result<ApplicationDetailVO> getApplicationDetail(
            @Parameter(description = "投递ID", required = true)
            @PathVariable Long applicationId,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取投递详情，applicationId: {}", applicationId);
        
        Long userId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        ApplicationDetailVO detail = applicationService.getApplicationDetail(applicationId, userId, userType);
        
        return Result.success(detail);
    }
    
    /**
     * 获取用户的投递列表
     */
    @GetMapping("/user/list")
    @Operation(summary = "获取用户投递列表", description = "求职者查看自己的投递记录")
    public Result<Map<String, Object>> getUserApplications(
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取用户投递列表，pageNum: {}, pageSize: {}", pageNum, pageSize);
        
        Long userId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        // 验证用户类型（必须是求职者）
        if (userType != 1) {
            return Result.error("只有求职者可以查看投递列表");
        }
        
        List<ApplicationVO> applications = applicationService.getUserApplications(userId, pageNum, pageSize);
        long total = applicationService.countUserApplications(userId);
        
        // 构造分页响应
        Map<String, Object> result = new HashMap<>();
        result.put("records", applications);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.success(result);
    }
    
    /**
     * 获取企业收到的投递列表
     */
    @GetMapping("/company/list")
    @Operation(summary = "获取企业投递列表", description = "HR查看企业收到的投递记录")
    public Result<Map<String, Object>> getCompanyApplications(
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取企业投递列表，pageNum: {}, pageSize: {}", pageNum, pageSize);
        
        Long userId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        // 验证用户类型（必须是HR）
        if (userType != 2) {
            return Result.error("只有HR可以查看企业投递列表");
        }
        
        // ⚠️ 关键修复：将用户ID转换为企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null) {
            return Result.error("企业档案不存在，请先完善企业信息");
        }
        
        List<ApplicationVO> applications = applicationService.getCompanyApplications(profile.getId(), pageNum, pageSize);
        long total = applicationService.countCompanyApplications(profile.getId());
        
        // 构造分页响应
        Map<String, Object> result = new HashMap<>();
        result.put("records", applications);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.success(result);
    }
    
    /**
     * 获取岗位的投递列表
     */
    @GetMapping("/job/{jobId}/list")
    @Operation(summary = "获取岗位投递列表", description = "查看某岗位收到的所有投递")
    public Result<Map<String, Object>> getJobApplications(
            @Parameter(description = "岗位ID", required = true)
            @PathVariable Long jobId,
            @Parameter(description = "页码")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "JWT Token（可选）")
            @RequestHeader(value = "Authorization", required = false) String token) {
        log.info("获取岗位投递列表，jobId: {}, pageNum: {}, pageSize: {}", jobId, pageNum, pageSize);
        
        List<ApplicationVO> applications = applicationService.getJobApplications(jobId, pageNum, pageSize);
        long total = applicationService.countJobApplications(jobId);
        
        // 构造分页响应
        Map<String, Object> result = new HashMap<>();
        result.put("records", applications);
        result.put("total", total);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        
        return Result.success(result);
    }
    
    /**
     * 获取投递统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取投递统计", description = "HR查看各状态的投递数量统计")
    public Result<Map<Integer, Long>> getApplicationStatistics(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取投递统计");
        
        Long userId = getUserIdFromToken(token);
        Integer userType = getUserTypeFromToken(token);
        
        // 验证用户类型（必须是HR）
        if (userType != 2) {
            return Result.error("只有HR可以查看统计数据");
        }
        
        // ⚠️ 关键修复：将用户ID转换为企业档案ID
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
        if (profile == null) {
            return Result.error("企业档案不存在，请先完善企业信息");
        }
        
        Map<Integer, Long> statistics = applicationService.getApplicationStatistics(profile.getId());
        
        return Result.success(statistics);
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 从Token解析用户ID
     */
    private Long getUserIdFromToken(String token) {
        // 去除Bearer前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }
    
    /**
     * 从Token解析用户类型
     */
    private Integer getUserTypeFromToken(String token) {
        // 去除Bearer前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserTypeFromToken(token);
    }
}
