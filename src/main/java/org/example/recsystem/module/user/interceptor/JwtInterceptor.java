package org.example.recsystem.module.user.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.common.util.JwtUtil;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * JWT拦截器
 * 用于验证用户Token，实现身份认证
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {
    
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 预处理方法 - 在Controller执行前调用
     *
     * @param request HTTP请求
     * @param response HTTP响应
     * @param handler 处理器
     * @return true-放行，false-拦截
     * @throws Exception 异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // 1. 跳过OPTIONS请求（CORS预检）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        // 2. 从请求头获取Authorization
        String authHeader = request.getHeader("Authorization");
        
        // 3. 验证Token是否存在
        if (authHeader == null || authHeader.isEmpty()) {
            log.warn("未授权访问：{}", request.getRequestURI());
            sendErrorResponse(response, 401, "未授权访问，请先登录");
            return false;
        }
        
        // 4. 验证并提取Token
        String token;
        if (authHeader.startsWith("Bearer ")) {
            // 标准格式：Bearer <token>
            token = authHeader.substring(7);
        } else if (authHeader.startsWith("bearer ")) {
            // 兼容小写：bearer <token>
            token = authHeader.substring(7);
        } else {
            // 直接使用（兼容不带前缀的情况）
            token = authHeader;
            log.debug("Token未包含Bearer前缀，直接使用");
        }
        
        // 5. 验证Token是否为空
        if (token.isEmpty()) {
            log.warn("Token为空：{}", request.getRequestURI());
            sendErrorResponse(response, 401, "Token不能为空");
            return false;
        }
        
        // 6. 验证Token有效性
        try {
            // 解析并验证Token
            if (!jwtUtil.validateToken(token)) {
                log.warn("Token无效或已过期：{}", request.getRequestURI());
                sendErrorResponse(response, 401, "Token无效或已过期");
                return false;
            }
            
            // 7. 从Token中获取用户ID并存入request属性
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
            
            log.debug("Token验证成功，用户ID：{}，访问：{}", userId, request.getRequestURI());
            return true;
            
        } catch (ExpiredJwtException e) {
            log.warn("Token已过期：{}", e.getMessage());
            sendErrorResponse(response, 401, "Token已过期，请重新登录");
            return false;
            
        } catch (MalformedJwtException e) {
            log.warn("Token格式错误：{}", e.getMessage());
            sendErrorResponse(response, 401, "Token格式错误");
            return false;
            
        } catch (SignatureException e) {
            log.warn("Token签名验证失败：{}", e.getMessage());
            sendErrorResponse(response, 401, "Token签名验证失败");
            return false;
            
        } catch (Exception e) {
            log.error("Token验证异常：{}", e.getMessage(), e);
            sendErrorResponse(response, 401, "Token验证失败");
            return false;
        }
    }
    
    /**
     * 发送错误响应
     *
     * @param response HTTP响应
     * @param status 状态码
     * @param message 错误消息
     */
    private void sendErrorResponse(HttpServletResponse response, int status, String message) {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        
        try {
            Result<Void> result = Result.error(status, message);
            String json = objectMapper.writeValueAsString(result);
            response.getWriter().write(json);
        } catch (Exception e) {
            log.error("写入响应失败", e);
        }
    }
}
