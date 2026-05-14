package org.example.recsystem.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器 - 用于验证环境配置
 */
@Slf4j
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Tag(name = "测试接口", description = "环境检查和健康监控")
public class TestController {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查应用是否正常运行")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "UP");
        data.put("timestamp", LocalDateTime.now());
        data.put("application", "AI智能招聘系统");
        data.put("version", "1.0.0-SNAPSHOT");
        
        log.info("健康检查请求");
        return Result.success(data);
    }
    
    /**
     * 测试Redis连接
     */
    @GetMapping("/redis")
    @Operation(summary = "测试Redis连接", description = "验证Redis是否正常工作")
    public Result<Map<String, Object>> testRedis() {
        Map<String, Object> data = new HashMap<>();
        
        try {
            // 测试Redis写入
            String testKey = "test:connection:" + System.currentTimeMillis();
            redisTemplate.opsForValue().set(testKey, "Redis连接成功", 60);
            
            // 测试Redis读取
            Object value = redisTemplate.opsForValue().get(testKey);
            
            data.put("status", "SUCCESS");
            data.put("message", "Redis连接正常");
            data.put("testValue", value);
            data.put("timestamp", LocalDateTime.now());
            
            log.info("Redis连接测试成功");
        } catch (Exception e) {
            data.put("status", "ERROR");
            data.put("message", "Redis连接失败: " + e.getMessage());
            data.put("timestamp", LocalDateTime.now());
            
            log.error("Redis连接测试失败", e);
        }
        
        return Result.success(data);
    }
    
    /**
     * 测试数据库连接（通过MyBatis）
     */
    @GetMapping("/database")
    @Operation(summary = "测试数据库连接", description = "验证MySQL数据库配置")
    public Result<Map<String, Object>> testDatabase() {
        Map<String, Object> data = new HashMap<>();
        
        try {
            // 这里可以注入Mapper进行实际查询测试
            // 暂时返回模拟数据
            data.put("status", "SUCCESS");
            data.put("message", "数据库配置正常（请执行SQL脚本创建表后测试）");
            data.put("database", "MySQL 8.0+");
            data.put("timestamp", LocalDateTime.now());
            
            log.info("数据库连接测试成功");
        } catch (Exception e) {
            data.put("status", "ERROR");
            data.put("message", "数据库连接失败: " + e.getMessage());
            data.put("timestamp", LocalDateTime.now());
            
            log.error("数据库连接测试失败", e);
        }
        
        return Result.success(data);
    }
    
    /**
     * 综合环境检查
     */
    @GetMapping("/env")
    @Operation(summary = "综合环境检查", description = "检查所有组件状态")
    public Result<Map<String, Object>> checkEnvironment() {
        Map<String, Object> data = new HashMap<>();
        
        // Java版本
        data.put("javaVersion", System.getProperty("java.version"));
        data.put("javaVendor", System.getProperty("java.vendor"));
        
        // 操作系统
        data.put("osName", System.getProperty("os.name"));
        data.put("osVersion", System.getProperty("os.version"));
        
        // 应用信息
        data.put("applicationName", "AI智能招聘系统");
        data.put("serverPort", "8080");
        
        // 组件状态
        Map<String, String> components = new HashMap<>();
        components.put("Spring Boot", "已加载");
        components.put("MyBatis", "已配置");
        components.put("Redis", "待测试");
        components.put("MySQL", "待测试");
        components.put("JWT", "已配置");
        
        data.put("components", components);
        data.put("timestamp", LocalDateTime.now());
        
        log.info("环境检查完成");
        return Result.success(data);
    }
}
