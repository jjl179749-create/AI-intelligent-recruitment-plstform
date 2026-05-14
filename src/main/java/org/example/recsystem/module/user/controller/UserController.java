package org.example.recsystem.module.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.user.dto.request.ChangePasswordRequest;
import org.example.recsystem.module.user.dto.request.LoginRequest;
import org.example.recsystem.module.user.dto.request.RegisterRequest;
import org.example.recsystem.module.user.dto.request.UpdateUserInfoRequest;
import org.example.recsystem.module.user.dto.response.LoginResponse;
import org.example.recsystem.module.user.dto.response.UserInfoVO;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.service.UserService;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户注册、登录、退出等接口")
public class UserController {
    
    private final UserService userService;
    
    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 用户ID
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "支持求职者和企业HR注册")
    public Result<Long> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求，用户名：{}", request.getUsername());
        Long userId = userService.register(request);
        return Result.success("注册成功", userId);
    }
    
    /**
     * 用户登录
     *
     * @param request 登录请求
     * @param httpRequest HTTP请求（用于获取IP）
     * @return 登录响应
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "登录成功后返回JWT Token")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request, 
                                       HttpServletRequest httpRequest) {
        log.info("用户登录请求，用户名：{}", request.getUsername());
        
        // 获取客户端IP
        String ip = getClientIp(httpRequest);
        
        LoginResponse response = userService.login(request, ip);
        return Result.success("登录成功", response);
    }
    
    /**
     * 退出登录
     *
     * @param token JWT Token
     * @return 操作结果
     */
    @PostMapping("/logout")
    @Operation(summary = "退出登录", description = "使Token失效")
    public Result<Void> logout(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("用户退出登录");
        
        // 去除Bearer前缀
        String actualToken = extractToken(token);
        userService.logout(actualToken);
        
        return Result.success("退出成功", null);
    }
    
    /**
     * 获取当前用户信息
     *
     * @param token JWT Token
     * @return 用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取用户信息", description = "根据Token获取当前登录用户信息")
    public Result<UserInfoVO> getUserInfo(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("获取用户信息");
        
        // 去除Bearer前缀
        String actualToken = extractToken(token);
        
        // 根据Token获取用户
        User user = userService.getUserByToken(actualToken);
        
        // 转换为VO（不包含敏感信息）
        UserInfoVO userInfoVO = UserInfoVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .userType(user.getUserType())
                .status(user.getStatus())
                .avatar(user.getAvatar())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
        
        return Result.success(userInfoVO);
    }
    
    /**
     * 刷新Token
     *
     * @param token JWT Token
     * @return 新Token
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "刷新Token", description = "使用旧Token换取新Token")
    public Result<String> refreshToken(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token) {
        log.info("刷新Token");
        
        // 去除Bearer前缀
        String actualToken = extractToken(token);
        
        String newToken = userService.refreshToken(actualToken);
        return Result.success("Token刷新成功", newToken);
    }
    
    /**
     * 修改密码
     *
     * @param token JWT Token
     * @param request 修改密码请求
     * @return 操作结果
     */
    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "验证旧密码后设置新密码，成功后强制重新登录")
    public Result<Void> changePassword(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody ChangePasswordRequest request) {
        log.info("修改密码请求");
        
        // 从Token中获取用户ID
        String actualToken = extractToken(token);
        User user = userService.getUserByToken(actualToken);
        
        // 修改密码
        userService.changePassword(user.getId(), request);
        
        return Result.success("密码修改成功，请重新登录", null);
    }
    
    /**
     * 更新用户基本信息
     *
     * @param token JWT Token
     * @param request 更新请求
     * @return 操作结果
     */
    @PutMapping("/profile")
    @Operation(summary = "更新用户信息", description = "更新昵称、头像、邮箱、手机号")
    public Result<Void> updateUserInfo(
            @Parameter(description = "JWT Token", required = true)
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody UpdateUserInfoRequest request) {
        log.info("更新用户信息请求");
        
        // 从Token中获取用户ID
        String actualToken = extractToken(token);
        User user = userService.getUserByToken(actualToken);
        
        // 更新用户信息
        userService.updateUserInfo(user.getId(), request);
        
        return Result.success("用户信息更新成功", null);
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
    
    /**
     * 获取客户端IP地址
     *
     * @param request HTTP请求
     * @return IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，第一个IP为真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
