package org.example.recsystem.module.resume.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.resume.dto.request.CreateResumeRequest;
import org.example.recsystem.module.resume.dto.request.UpdateResumeRequest;
import org.example.recsystem.module.resume.dto.response.ResumeDetailVO;
import org.example.recsystem.module.resume.entity.Resume;
import org.example.recsystem.module.resume.service.ResumeService;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 简历控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
@Tag(name = "简历管理", description = "简历的创建、编辑、删除、查询等接口")
public class ResumeController {
    
    private final ResumeService resumeService;
    private final UserService userService;
    private final org.example.recsystem.module.resume.storage.FileStorageService fileStorageService;
    private final java.util.Map<String, org.example.recsystem.module.resume.parser.ResumeParser> parserMap;
    
    /**
     * 创建简历
     *
     * @param token JWT Token
     * @param request 创建请求
     * @return 简历ID
     */
    @PostMapping
    @Operation(summary = "创建简历", description = "创建一份新的简历，支持基本信息和子表数据")
    public Result<Long> createResume(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CreateResumeRequest request) {
        log.info("创建简历请求");
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        Long resumeId = resumeService.createResume(user.getId(), request);
        return Result.success("简历创建成功", resumeId);
    }
    
    /**
     * 更新简历
     *
     * @param token JWT Token
     * @param resumeId 简历ID
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新简历", description = "更新简历信息，子表采用先删后增策略")
    public Result<Void> updateResume(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "简历ID", required = true)
            @PathVariable("id") Long resumeId,
            @Valid @RequestBody UpdateResumeRequest request) {
        log.info("更新简历请求，resumeId: {}", resumeId);
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        resumeService.updateResume(resumeId, user.getId(), request);
        return Result.success("简历更新成功", null);
    }
    
    /**
     * 删除简历
     *
     * @param token JWT Token
     * @param resumeId 简历ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除简历", description = "逻辑删除简历及其子表数据")
    public Result<Void> deleteResume(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "简历ID", required = true)
            @PathVariable("id") Long resumeId) {
        log.info("删除简历请求，resumeId: {}", resumeId);
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        resumeService.deleteResume(resumeId, user.getId());
        return Result.success("简历删除成功", null);
    }
    
    /**
     * 设置默认简历
     *
     * @param token JWT Token
     * @param resumeId 简历ID
     * @return 操作结果
     */
    @PutMapping("/{id}/default")
    @Operation(summary = "设置默认简历", description = "将指定简历设置为默认简历")
    public Result<Void> setDefaultResume(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "简历ID", required = true)
            @PathVariable("id") Long resumeId) {
        log.info("设置默认简历请求，resumeId: {}", resumeId);
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        resumeService.setDefaultResume(resumeId, user.getId());
        return Result.success("默认简历设置成功", null);
    }
    
    /**
     * 获取简历详情
     *
     * @param token JWT Token
     * @param resumeId 简历ID
     * @return 简历详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取简历详情", description = "获取简历完整信息，包含所有子表数据，支持Redis缓存")
    public Result<ResumeDetailVO> getResumeDetail(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "简历ID", required = true)
            @PathVariable("id") Long resumeId) {
        log.info("获取简历详情请求，resumeId: {}", resumeId);
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        ResumeDetailVO detailVO = resumeService.getResumeDetail(resumeId, user.getId());
        return Result.success(detailVO);
    }
    
    /**
     * 获取用户的简历列表
     *
     * @param token JWT Token
     * @return 简历列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取简历列表", description = "获取当前用户的所有简历，按创建时间倒序")
    public Result<List<Resume>> getUserResumes(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取用户简历列表请求");
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        List<Resume> resumes = resumeService.getUserResumes(user.getId());
        return Result.success(resumes);
    }
    
    /**
     * 获取默认简历
     *
     * @param token JWT Token
     * @return 默认简历
     */
    @GetMapping("/default")
    @Operation(summary = "获取默认简历", description = "获取当前用户的默认简历")
    public Result<Resume> getDefaultResume(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取默认简历请求");
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        Resume defaultResume = resumeService.getDefaultResume(user.getId());
        return Result.success(defaultResume);
    }
    
    /**
     * 上传简历文件
     *
     * @param token JWT Token
     * @param file 简历文件（PDF/Word）
     * @return 文件URL
     */
    @PostMapping("/upload")
    @Operation(summary = "上传简历文件", description = "上传PDF或Word格式的简历文件，自动解析基本信息")
    public Result<String> uploadResume(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "简历文件", required = true)
            @RequestParam("file") MultipartFile file) {
        log.info("上传简历文件请求，文件名: {}", file.getOriginalFilename());
        
        try {
            // 1. 上传文件
            String fileUrl = fileStorageService.uploadFile(file);
            log.info("文件上传成功: {}", fileUrl);
            
            // 2. 解析文件（根据文件类型选择解析器）
            String contentType = file.getContentType();
            org.example.recsystem.module.resume.parser.ResumeParser parser = null;
            
            if ("application/pdf".equals(contentType)) {
                parser = parserMap.get("pdfResumeParser");
            } else if ("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(contentType)
                    || "application/msword".equals(contentType)) {
                parser = parserMap.get("wordResumeParser");
            }
            
            if (parser != null) {
                // 解析文本
                String text = parser.parseText(file.getInputStream());
                
                // 提取基本信息
                String phone = parser.extractPhone(text);
                String email = parser.extractEmail(text);
                
                log.info("简历解析完成 - 手机号: {}, 邮箱: {}", phone, email);
                
                // TODO: 这里可以返回解析结果，让前端确认后再创建简历
                // 或者自动创建简历草稿
                return Result.success("文件上传并解析成功", fileUrl);
            } else {
                return Result.success("文件上传成功，但暂不支持自动解析", fileUrl);
            }
            
        } catch (Exception e) {
            log.error("文件上传或解析失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取简历完整度
     *
     * @param token JWT Token
     * @param resumeId 简历ID
     * @return 完整度评分
     */
    @GetMapping("/{id}/completeness")
    @Operation(summary = "获取简历完整度", description = "计算并返回简历的完整度评分（0-100）")
    public Result<Integer> getCompleteness(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Parameter(description = "简历ID", required = true)
            @PathVariable("id") Long resumeId) {
        log.info("获取简历完整度请求，resumeId: {}", resumeId);
        
        // 从Token中获取用户ID
        User user = getUserFromToken(token);
        
        // 权限校验
        Resume resume = resumeService.getDefaultResume(user.getId());
        if (resume == null || !resume.getUserId().equals(user.getId())) {
            // 如果不是默认简历，需要额外查询
            List<Resume> resumes = resumeService.getUserResumes(user.getId());
            boolean hasPermission = resumes.stream()
                    .anyMatch(r -> r.getId().equals(resumeId));
            if (!hasPermission) {
                return Result.error("无权访问此简历");
            }
        }
        
        Integer completeness = resumeService.calculateCompleteness(resumeId);
        return Result.success(completeness);
    }
    
    /**
     * 从Token中获取用户
     *
     * @param authHeader Authorization头
     * @return 用户对象
     */
    private User getUserFromToken(String authHeader) {
        String actualToken = extractToken(authHeader);
        return userService.getUserByToken(actualToken);
    }
    
    /**
     * 从Authorization头中提取Token
     *
     * @param authHeader Authorization头
     * @return 实际Token
     */
    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return authHeader;
    }
}
