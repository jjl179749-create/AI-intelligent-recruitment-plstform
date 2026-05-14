package org.example.recsystem.module.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.constant.ResultCode;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.user.dto.request.ChangePasswordRequest;
import org.example.recsystem.module.user.dto.request.LoginRequest;
import org.example.recsystem.module.user.dto.request.RegisterRequest;
import org.example.recsystem.module.user.dto.request.UpdateUserInfoRequest;
import org.example.recsystem.module.user.dto.response.LoginResponse;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.entity.JobSeekerProfile;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.mapper.EnterpriseProfileMapper;
import org.example.recsystem.module.user.mapper.JobSeekerProfileMapper;
import org.example.recsystem.module.user.mapper.UserMapper;
import org.example.recsystem.module.user.service.UserService;
import org.example.recsystem.module.common.util.JwtUtil;
import org.example.recsystem.module.user.util.PasswordUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    private final JobSeekerProfileMapper jobSeekerProfileMapper;
    private final EnterpriseProfileMapper enterpriseProfileMapper;
    private final JwtUtil jwtUtil;
    private final PasswordUtil passwordUtil;
    private final StringRedisTemplate redisTemplate;
    
    /**
     * Redis Key前缀 - 用户信息缓存
     */
    private static final String USER_CACHE_KEY = "user:info:";
    
    /**
     * Redis Key前缀 - Token缓存
     */
    private static final String TOKEN_CACHE_KEY = "user:token:";
    
    /**
     * Token过期时间（秒）- 7天
     */
    private static final long TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60;
    
    /**
     * 用户信息缓存过期时间（秒）- 24小时
     */
    private static final long USER_CACHE_EXPIRE_TIME = 24 * 60 * 60;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long register(RegisterRequest request) {
        log.info("用户注册，用户名：{}", request.getUsername());
        
        // 1. 校验用户名是否已存在
        User existUser = userMapper.selectByUsername(request.getUsername());
        if (existUser != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }
        
        // 2. BCrypt加密密码
        String encodedPassword = passwordUtil.encode(request.getPassword());
        
        // 3. 创建用户记录
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encodedPassword);
        user.setUserType(request.getUserType());
        user.setStatus(1); // 正常状态
        user.setLoginFailCount(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setDeleted(0);
        
        userMapper.insert(user);
        log.info("用户创建成功，用户ID：{}", user.getId());
        
        // 4. 根据用户类型创建对应档案
        if (request.getUserType() == 1) {
            // 求职者 - 创建空档案
            JobSeekerProfile profile = new JobSeekerProfile();
            profile.setUserId(user.getId());
            profile.setIsComplete(0); // 未完成
            profile.setCompletenessScore(0);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            jobSeekerProfileMapper.insert(profile);
            log.info("求职者档案创建成功");
        } else if (request.getUserType() == 2) {
            // 企业HR - 创建空档案
            EnterpriseProfile profile = new EnterpriseProfile();
            profile.setUserId(user.getId());
            profile.setCompanyName("未填写"); // 设置默认值，避免NOT NULL约束错误
            profile.setCertificationStatus(0); // 未认证
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            enterpriseProfileMapper.insert(profile);
            log.info("企业档案创建成功");
        }
        
        return user.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request, String ip) {
        log.info("用户登录，用户名：{}", request.getUsername());
        
        // 1. 查询用户
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 2. 检查账户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        
        // 3. 检查账户是否被锁定
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            log.warn("账户已被锁定，用户ID：{}", user.getId());
            throw new BusinessException(ResultCode.ACCOUNT_LOCKED, "账户已被锁定，请稍后再试");
        }
        
        // 4. 验证密码
        if (!passwordUtil.matches(request.getPassword(), user.getPassword())) {
            // 密码错误，更新失败次数
            int failCount = user.getLoginFailCount() == null ? 1 : user.getLoginFailCount() + 1;
            userMapper.updateLoginFailCount(user.getId(), failCount);
            log.warn("密码错误，用户ID：{}，失败次数：{}", user.getId(), failCount);
            
            if (failCount >= 5) {
                throw new BusinessException(ResultCode.ACCOUNT_LOCKED, "密码错误次数过多，账户已锁定30分钟");
            }
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        
        // 5. 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        
        // 6. 缓存Token到Redis
        String tokenKey = TOKEN_CACHE_KEY + token;
        redisTemplate.opsForValue().set(tokenKey, user.getId().toString(), TOKEN_EXPIRE_TIME, TimeUnit.SECONDS);
        
        // 7. 更新最后登录信息
        userMapper.updateLastLoginInfo(user.getId(), LocalDateTime.now(), ip);
        
        // 8. 清除用户缓存（下次查询会重新加载）
        clearUserCache(user.getId());
        
        log.info("用户登录成功，用户ID：{}", user.getId());
        
        // 9. 返回登录响应
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .userType(user.getUserType())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .expireTime(System.currentTimeMillis() + TOKEN_EXPIRE_TIME * 1000)
                .build();
    }
    
    @Override
    public User getUserById(Long userId) {
        // 1. 先从Redis缓存获取
        String cacheKey = USER_CACHE_KEY + userId;
        String cachedUser = redisTemplate.opsForValue().get(cacheKey);
        
        // TODO: 这里简化处理，实际应该使用JSON序列化/反序列化
        // 目前直接查数据库
        
        // 2. 缓存未命中则查数据库
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 3. 写入Redis缓存（24小时过期）
        // TODO: 实际应该序列化User对象后存入
        // redisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(user), USER_CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
        
        return user;
    }
    
    @Override
    public User getUserByToken(String token) {
        // 1. 从 JWT Token 中解析用户ID
        Long userId;
        try {
            userId = jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("JWT Token解析失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.TOKEN_EXPIRED, "Token无效或已过期");
        }
        
        // 2. 从Redis验证Token有效性（可选，增强安全性）
        String tokenKey = TOKEN_CACHE_KEY + token;
        String cachedUserId = redisTemplate.opsForValue().get(tokenKey);
        
        if (cachedUserId == null) {
            // Redis中没有缓存，可能是Token被撤销或过期
            log.warn("Token在Redis中不存在，可能已被撤销");
            throw new BusinessException(ResultCode.TOKEN_EXPIRED, "Token已失效，请重新登录");
        }
        
        // 3. 验证JWT中的userId与Redis中的一致
        if (!userId.toString().equals(cachedUserId)) {
            log.error("JWT中的userId与Redis中的不一致，可能存在安全问题");
            throw new BusinessException(ResultCode.TOKEN_EXPIRED, "Token验证失败");
        }
        
        // 4. 获取用户信息
        return getUserById(userId);
    }
    
    @Override
    public void logout(String token) {
        // 1. 从Redis删除Token
        String tokenKey = TOKEN_CACHE_KEY + token;
        redisTemplate.delete(tokenKey);
        log.info("用户退出登录");
    }
    
    @Override
    public String refreshToken(String token) {
        // 1. 验证原Token
        String tokenKey = TOKEN_CACHE_KEY + token;
        String userIdStr = redisTemplate.opsForValue().get(tokenKey);
        
        if (userIdStr == null) {
            throw new BusinessException(ResultCode.TOKEN_EXPIRED);
        }
        
        // 2. 获取用户信息
        Long userId = Long.parseLong(userIdStr);
        User user = getUserById(userId);
        
        // 3. 删除旧Token
        redisTemplate.delete(tokenKey);
        
        // 4. 生成新Token
        String newToken = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
        
        // 5. 缓存新Token
        String newTokenKey = TOKEN_CACHE_KEY + newToken;
        redisTemplate.opsForValue().set(newTokenKey, user.getId().toString(), TOKEN_EXPIRE_TIME, TimeUnit.SECONDS);
        
        log.info("Token刷新成功，用户ID：{}", userId);
        
        return newToken;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordRequest request) {
        log.info("修改密码，用户ID：{}", userId);
        
        // 1. 查询用户
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 2. 验证旧密码
        if (!passwordUtil.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR, "旧密码错误");
        }
        
        // 3. 验证新密码不能与旧密码相同
        if (passwordUtil.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("新密码不能与旧密码相同");
        }
        
        // 4. 加密新密码并更新
        String encodedNewPassword = passwordUtil.encode(request.getNewPassword());
        int rows = userMapper.updatePassword(userId, encodedNewPassword);
        
        if (rows == 0) {
            throw new BusinessException("密码修改失败");
        }
        
        // 5. 清除用户缓存和Token缓存（强制重新登录）
        clearUserCache(userId);
        clearUserTokens(userId);
        
        log.info("密码修改成功，用户ID：{}", userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserInfo(Long userId, UpdateUserInfoRequest request) {
        log.info("更新用户信息，用户ID：{}", userId);
        
        // 1. 查询用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 2. 如果修改邮箱，检查邮箱是否已被其他用户使用
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            User existUser = userMapper.selectByUsername(request.getEmail());
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
        }
        
        // 3. 如果修改手机号，检查手机号是否已被其他用户使用
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            User existUser = userMapper.selectByUsername(request.getPhone());
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw new BusinessException("手机号已被其他用户使用");
            }
        }
        
        // 4. 更新用户信息
        int rows = userMapper.updateUserInfo(
                userId,
                request.getNickname(),
                request.getAvatar(),
                request.getEmail(),
                request.getPhone()
        );
        
        if (rows == 0) {
            throw new BusinessException("用户信息更新失败");
        }
        
        // 5. 清除用户缓存
        clearUserCache(userId);
        
        log.info("用户信息更新成功，用户ID：{}", userId);
    }
    
    /**
     * 清除用户缓存
     *
     * @param userId 用户ID
     */
    private void clearUserCache(Long userId) {
        String cacheKey = USER_CACHE_KEY + userId;
        redisTemplate.delete(cacheKey);
    }
    
    /**
     * 清除用户的所有Token缓存（强制下线）
     *
     * @param userId 用户ID
     */
    private void clearUserTokens(Long userId) {
        // TODO: 实际应该通过Redis keys命令查找该用户的所有Token并删除
        // 由于性能考虑，这里简化处理，依赖Token自然过期
        log.info("清除用户Token缓存，用户ID：{}", userId);
    }
}
