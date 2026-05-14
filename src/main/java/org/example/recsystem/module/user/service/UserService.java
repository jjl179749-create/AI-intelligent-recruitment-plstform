package org.example.recsystem.module.user.service;

import org.example.recsystem.module.user.dto.request.ChangePasswordRequest;
import org.example.recsystem.module.user.dto.request.LoginRequest;
import org.example.recsystem.module.user.dto.request.RegisterRequest;
import org.example.recsystem.module.user.dto.request.UpdateUserInfoRequest;
import org.example.recsystem.module.user.dto.response.LoginResponse;
import org.example.recsystem.module.user.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户注册
     *
     * @param request 注册请求
     * @return 用户ID
     */
    Long register(RegisterRequest request);
    
    /**
     * 用户登录
     *
     * @param request 登录请求
     * @param ip 客户端IP
     * @return 登录响应
     */
    LoginResponse login(LoginRequest request, String ip);
    
    /**
     * 根据ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象
     */
    User getUserById(Long userId);
    
    /**
     * 根据Token获取用户
     *
     * @param token JWT Token
     * @return 用户对象
     */
    User getUserByToken(String token);
    
    /**
     * 退出登录
     *
     * @param token JWT Token
     */
    void logout(String token);
    
    /**
     * 刷新Token
     *
     * @param token 原Token
     * @return 新Token
     */
    String refreshToken(String token);
    
    /**
     * 修改密码
     *
     * @param userId 用户ID
     * @param request 修改密码请求
     */
    void changePassword(Long userId, ChangePasswordRequest request);
    
    /**
     * 更新用户基本信息
     *
     * @param userId 用户ID
     * @param request 更新请求
     */
    void updateUserInfo(Long userId, UpdateUserInfoRequest request);
}
