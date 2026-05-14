package org.example.recsystem.module.chat.config;

import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.common.util.JwtUtil;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * WebSocket握手拦截器
 * 用于在握手阶段验证Token并提取用户信息
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@Component
public class WebSocketInterceptor implements HandshakeInterceptor {
    
    private final JwtUtil jwtUtil;
    
    public WebSocketInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
    
    /**
     * 握手前处理
     * 验证Token并提取用户信息
     * 
     * @param request HTTP请求
     * @param response HTTP响应
     * @param wsHandler WebSocket处理器
     * @param attributes 属性映射，用于存储用户信息
     * @return true允许握手，false拒绝握手
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                    WebSocketHandler wsHandler, Map<String, Object> attributes) {
        log.info("WebSocket握手请求: {}", request.getURI());
            
        // ✅ 安全地提取token参数
        try {
            Map<String, String> params = UriComponentsBuilder.fromUri(request.getURI())
                    .build()
                    .getQueryParams()
                    .toSingleValueMap();
                
            String token = params.get("token");
            if (token == null || token.trim().isEmpty()) {
                log.warn("WebSocket握手失败：Token参数为空");
                return false;
            }
                
            // 验证Token
            if (!jwtUtil.validateToken(token)) {
                log.warn("WebSocket握手失败：Token无效或已过期");
                return false;
            }
            
            log.info("Token验证通过，开始解析用户信息");
                
            // 解析用户信息
            Long userId = jwtUtil.getUserIdFromToken(token);
            log.info("解析userId: {}", userId);
            
            Integer userTypeInt = jwtUtil.getUserTypeFromToken(token);
            log.info("解析userType(Int): {}", userTypeInt);
            
            // 转换为String类型（统一使用String）
            String userType = userTypeInt != null ? String.valueOf(userTypeInt) : null;
            log.info("转换userType(String): {}", userType);
                
            if (userId == null || userType == null) {
                log.warn("WebSocket握手失败：无法解析用户信息, userId={}, userType={}", userId, userType);
                return false;
            }
                
            // 存入attributes供Handler使用
            attributes.put("userId", userId);
            attributes.put("userType", userType);
                
            log.info("WebSocket握手成功：userId={}, userType={}", userId, userType);
            return true;
        } catch (Exception e) {
            log.error("WebSocket握手异常", e);
            return false;
        }
    }
    
    /**
     * 握手后处理
     * 
     * @param request HTTP请求
     * @param response HTTP响应
     * @param wsHandler WebSocket处理器
     * @param exception 异常信息
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.error("WebSocket握手后异常", exception);
        }
    }
}
