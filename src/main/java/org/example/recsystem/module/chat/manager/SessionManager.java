package org.example.recsystem.module.chat.manager;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 会话管理器
 * 管理WebSocket会话和在线状态
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@Component
public class SessionManager {
    
    /**
     * 用户ID到WebSocketSession的映射（内存中）
     * 使用ConcurrentHashMap保证线程安全
     */
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    
    /**
     * Redis操作模板
     */
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * Redis key前缀
     */
    private static final String ONLINE_KEY_PREFIX = "chat:online:";
    
    /**
     * 在线状态过期时间（5分钟）
     */
    private static final long ONLINE_EXPIRE_TIME = 5;
    
    public SessionManager(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    
    /**
     * 注册用户会话
     * 
     * @param userId 用户ID
     * @param session WebSocket会话
     */
    public void registerUser(Long userId, WebSocketSession session) {
        // 如果已有会话，先关闭旧会话
        WebSocketSession oldSession = userSessions.get(userId);
        if (oldSession != null && oldSession.isOpen()) {
            try {
                oldSession.close();
                log.info("关闭用户{}的旧WebSocket连接", userId);
            } catch (Exception e) {
                log.warn("关闭旧连接失败", e);
            }
        }
        
        // 注册新会话
        userSessions.put(userId, session);
        
        // 更新Redis中的在线状态
        updateOnlineStatus(userId, true);
        
        log.info("用户{}注册WebSocket会话成功，当前在线人数: {}", userId, getOnlineCount());
    }
    
    /**
     * 注销用户会话
     * 
     * @param userId 用户ID
     * @param session WebSocket会话
     */
    public void unregisterUser(Long userId, WebSocketSession session) {
        // 只有当session是当前注册的session时才移除
        WebSocketSession currentSession = userSessions.get(userId);
        if (currentSession == session) {
            userSessions.remove(userId);
            
            // ✅ 直接更新为离线，不再检查（避免Redis中还有记录导致判断错误）
            updateOnlineStatus(userId, false);
            
            log.info("用户{}注销WebSocket会话，当前在线人数: {}", userId, getOnlineCount());
        }
    }
    
    /**
     * 获取用户的WebSocket会话
     * 
     * @param userId 用户ID
     * @return WebSocket会话，不存在则返回null
     */
    public WebSocketSession getSession(Long userId) {
        return userSessions.get(userId);
    }
    
    /**
     * 检查用户是否在线
     * 
     * @param userId 用户ID
     * @return true-在线，false-离线
     */
    public boolean isUserOnline(Long userId) {
        // 先检查内存中是否有活跃会话
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            return true;
        }
        
        // 再检查Redis中的在线状态
        String key = ONLINE_KEY_PREFIX + userId;
        Boolean isOnline = redisTemplate.hasKey(key);
        return Boolean.TRUE.equals(isOnline);
    }
    
    /**
     * 更新Redis中的在线状态
     * 
     * @param userId 用户ID
     * @param online true-在线，false-离线
     */
    public void updateOnlineStatus(Long userId, boolean online) {
        String key = ONLINE_KEY_PREFIX + userId;
        
        if (online) {
            // 设置在线状态，5分钟过期
            redisTemplate.opsForValue().set(key, System.currentTimeMillis(), 
                    ONLINE_EXPIRE_TIME, TimeUnit.MINUTES);
            log.debug("用户{}设置为在线状态", userId);
        } else {
            // 删除在线状态
            redisTemplate.delete(key);
            log.debug("用户{}设置为离线状态", userId);
        }
    }
    
    /**
     * 刷新在线状态（续期）
     * 
     * @param userId 用户ID
     */
    public void refreshOnlineStatus(Long userId) {
        if (isUserOnline(userId)) {
            updateOnlineStatus(userId, true);
            log.debug("用户{}在线状态已续期", userId);
        }
    }
    
    /**
     * 获取在线人数
     * 
     * @return 在线人数
     */
    public int getOnlineCount() {
        return userSessions.size();
    }
    
    /**
     * 获取所有在线用户ID
     * 
     * @return 在线用户ID集合
     */
    public java.util.Set<Long> getOnlineUserIds() {
        return userSessions.keySet();
    }
}
