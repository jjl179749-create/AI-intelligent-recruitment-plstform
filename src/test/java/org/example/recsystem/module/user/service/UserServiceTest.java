package org.example.recsystem.module.user.service;

import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.user.dto.request.LoginRequest;
import org.example.recsystem.module.user.dto.request.RegisterRequest;
import org.example.recsystem.module.user.dto.response.LoginResponse;
import org.example.recsystem.module.user.entity.User;
import org.example.recsystem.module.user.mapper.UserMapper;
import org.example.recsystem.module.user.service.impl.UserServiceImpl;
import org.example.recsystem.module.common.util.JwtUtil;
import org.example.recsystem.module.user.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * UserService单元测试
 */
@DisplayName("UserService单元测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordUtil passwordUtil;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 模拟redisTemplate.opsForValue()返回valueOperations
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("测试正常注册-求职者")
    void testRegister_JobSeeker_Success() {
        // 准备测试数据
        RegisterRequest request = new RegisterRequest();
        request.setUsername("test@example.com");
        request.setPassword("Password123");
        request.setUserType(1); // 求职者

        // 模拟用户名不存在
        when(userMapper.selectByUsername("test@example.com")).thenReturn(null);
        
        // 模拟密码加密
        when(passwordUtil.encode("Password123")).thenReturn("$2a$10$encodedPassword");
        
        // 模拟插入用户
        when(userMapper.insert(any(User.class))).thenReturn(1);

        // 执行测试
        Long userId = userService.register(request);

        // 验证结果
        assertNotNull(userId);
        verify(userMapper, times(1)).insert(any(User.class));
    }

    @Test
    @DisplayName("测试重复用户名注册")
    void testRegister_DuplicateUsername() {
        // 准备测试数据
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existing@example.com");
        request.setPassword("Password123");
        request.setUserType(1);

        // 模拟用户名已存在
        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setUsername("existing@example.com");
        when(userMapper.selectByUsername("existing@example.com")).thenReturn(existingUser);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.register(request);
        });

        assertEquals("用户已存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试登录成功")
    void testLogin_Success() {
        // 准备测试数据
        LoginRequest request = new LoginRequest();
        request.setUsername("test@example.com");
        request.setPassword("Password123");
        String ip = "127.0.0.1";

        // 模拟用户存在
        User user = new User();
        user.setId(1L);
        user.setUsername("test@example.com");
        user.setPassword("$2a$10$encodedPassword");
        user.setUserType(1);
        user.setStatus(1);
        when(userMapper.selectByUsername("test@example.com")).thenReturn(user);

        // 模拟密码匹配
        when(passwordUtil.matches("Password123", "$2a$10$encodedPassword")).thenReturn(true);

        // 模拟生成Token
        String token = "mock.jwt.token";
        when(jwtUtil.generateToken(1L, "test@example.com", 1)).thenReturn(token);

        // 模拟Redis操作
        doNothing().when(valueOperations).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));

        // 执行测试
        LoginResponse response = userService.login(request, ip);

        // 验证结果
        assertNotNull(response);
        assertEquals(token, response.getToken());
        assertEquals(1L, response.getUserId());
        verify(userMapper, times(1)).updateLastLoginInfo(eq(1L), any(LocalDateTime.class), eq(ip));
    }

    @Test
    @DisplayName("测试登录-密码错误")
    void testLogin_WrongPassword() {
        // 准备测试数据
        LoginRequest request = new LoginRequest();
        request.setUsername("test@example.com");
        request.setPassword("WrongPassword");
        String ip = "127.0.0.1";

        // 模拟用户存在
        User user = new User();
        user.setId(1L);
        user.setUsername("test@example.com");
        user.setPassword("$2a$10$encodedPassword");
        user.setStatus(1);
        user.setLoginFailCount(0);
        when(userMapper.selectByUsername("test@example.com")).thenReturn(user);

        // 模拟密码不匹配
        when(passwordUtil.matches("WrongPassword", "$2a$10$encodedPassword")).thenReturn(false);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.login(request, ip);
        });

        assertEquals("密码错误", exception.getMessage());
        verify(userMapper, times(1)).updateLoginFailCount(eq(1L), eq(1));
    }

    @Test
    @DisplayName("测试登录-账户被禁用")
    void testLogin_DisabledAccount() {
        // 准备测试数据
        LoginRequest request = new LoginRequest();
        request.setUsername("test@example.com");
        request.setPassword("Password123");
        String ip = "127.0.0.1";

        // 模拟禁用的用户
        User user = new User();
        user.setId(1L);
        user.setUsername("test@example.com");
        user.setStatus(0); // 禁用状态
        when(userMapper.selectByUsername("test@example.com")).thenReturn(user);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.login(request, ip);
        });

        assertEquals("账户已被禁用，请联系管理员", exception.getMessage());
    }

    @Test
    @DisplayName("测试登录-账户被锁定")
    void testLogin_LockedAccount() {
        // 准备测试数据
        LoginRequest request = new LoginRequest();
        request.setUsername("test@example.com");
        request.setPassword("Password123");
        String ip = "127.0.0.1";

        // 模拟被锁定的用户
        User user = new User();
        user.setId(1L);
        user.setUsername("test@example.com");
        user.setStatus(1);
        user.setLockedUntil(LocalDateTime.now().plusMinutes(10)); // 锁定10分钟
        when(userMapper.selectByUsername("test@example.com")).thenReturn(user);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.login(request, ip);
        });

        assertTrue(exception.getMessage().contains("账户已被锁定"));
    }

    @Test
    @DisplayName("测试根据ID查询用户-缓存命中")
    void testGetUserById_CacheHit() {
        // 准备测试数据
        Long userId = 1L;
        String cacheKey = "user:info:" + userId;
        String cachedJson = "{\"id\":1,\"username\":\"test@example.com\",\"userType\":1}";

        // 模拟Redis缓存命中
        when(valueOperations.get(cacheKey)).thenReturn(cachedJson);

        // 执行测试
        User user = userService.getUserById(userId);

        // 验证结果（这里简化处理，实际应该反序列化JSON）
        verify(valueOperations, times(1)).get(cacheKey);
        verify(userMapper, never()).selectById(userId); // 不应查询数据库
    }

    @Test
    @DisplayName("测试退出登录")
    void testLogout() {
        // 准备测试数据
        String token = "mock.jwt.token";

        // 模拟从Token获取用户ID
        when(jwtUtil.getUserIdFromToken(token)).thenReturn(1L);

        // 执行测试
        userService.logout(token);

        // 验证Redis删除操作
        verify(valueOperations, times(1)).getAndDelete("user:token:1");
    }

    @Test
    @DisplayName("测试刷新Token")
    void testRefreshToken() {
        // 准备测试数据
        String oldToken = "old.jwt.token";
        String newToken = "new.jwt.token";

        // 模拟用户存在
        User user = new User();
        user.setId(1L);
        user.setUsername("test@example.com");
        user.setUserType(1);

        // 模拟从旧Token获取用户
        when(jwtUtil.getUserIdFromToken(oldToken)).thenReturn(1L);
        when(valueOperations.get("user:token:1")).thenReturn(oldToken);
        when(userMapper.selectById(1L)).thenReturn(user);

        // 模拟生成新Token
        when(jwtUtil.generateToken(1L, "test@example.com", 1)).thenReturn(newToken);

        // 执行测试
        String result = userService.refreshToken(oldToken);

        // 验证结果
        assertEquals(newToken, result);
        verify(valueOperations, times(1)).getAndDelete("user:token:1");
        verify(valueOperations, times(1)).set(eq("user:token:1"), eq(newToken), anyLong(), any(TimeUnit.class));
    }
}
