package org.example.recsystem.module.chat.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.chat.constant.ChatConstant;
import org.example.recsystem.module.chat.dto.response.SessionVO;
import org.example.recsystem.module.chat.entity.ChatSession;
import org.example.recsystem.module.chat.manager.SessionManager;
import org.example.recsystem.module.chat.mapper.ChatSessionMapper;
import org.example.recsystem.module.chat.service.ChatSessionService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 聊天会话服务实现类
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatSessionServiceImpl implements ChatSessionService {
    
    private final ChatSessionMapper chatSessionMapper;
    private final SessionManager sessionManager;
    private final RedisTemplate<String, Object> redisTemplate;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String getOrCreateSession(Long jobSeekerId, Long hrId, Long jobId, Long applicationId) {
        // 1. 查询是否存在会话
        ChatSession existingSession = chatSessionMapper.selectByUsersAndJob(jobSeekerId, hrId, jobId);
        
        if (existingSession != null) {
            log.info("会话已存在: sessionId={}", existingSession.getSessionId());
            return existingSession.getSessionId();
        }
        
        // 2. 不存在则创建新会话
        ChatSession newSession = new ChatSession();
        newSession.setSessionId(UUID.randomUUID().toString().replace("-", ""));
        newSession.setJobSeekerId(jobSeekerId);
        newSession.setHrId(hrId);
        newSession.setJobId(jobId);
        newSession.setApplicationId(applicationId);
        newSession.setStatus(ChatConstant.SESSION_STATUS_ACTIVE);
        newSession.setSeekerUnreadCount(0);
        newSession.setHrUnreadCount(0);
        newSession.setCreatedAt(LocalDateTime.now());
        newSession.setUpdatedAt(LocalDateTime.now());
        
        // 3. 插入数据库
        chatSessionMapper.insert(newSession);
        
        log.info("创建新会话: sessionId={}, jobSeekerId={}, hrId={}", 
                newSession.getSessionId(), jobSeekerId, hrId);
        
        return newSession.getSessionId();
    }
    
    @Override
    public List<SessionVO> getUserSessions(Long userId, Integer pageNum, Integer pageSize) {
        // 1. 手动分页计算
        int offset = (pageNum - 1) * pageSize;
        
        // 2. 查询会话列表
        List<ChatSession> sessions = chatSessionMapper.selectByUserId(userId, offset, pageSize);
        
        // 3. 转换为SessionVO
        return sessions.stream().map(session -> {
            SessionVO vo = new SessionVO();
            vo.setSessionId(session.getSessionId());
            vo.setLastMessage(session.getLastMessage());
            vo.setLastMessageTime(session.getLastMessageTime());
            
            // 计算当前用户的未读数
            if (userId.equals(session.getJobSeekerId())) {
                vo.setUnreadCount(session.getSeekerUnreadCount());
                vo.setOtherUserId(session.getHrId());
            } else {
                vo.setUnreadCount(session.getHrUnreadCount());
                vo.setOtherUserId(session.getJobSeekerId());
            }
            
            // 从关联查询获取对方用户信息
            vo.setOtherUserName(session.getOtherUserName());
            vo.setOtherUserAvatar(session.getOtherUserAvatar());
            vo.setJobTitle(session.getJobTitle());
            
            // 从Redis查询对方在线状态
            vo.setIsOnline(sessionManager.isUserOnline(vo.getOtherUserId()));
            
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public SessionVO getSessionDetail(String sessionId, Long userId) {
        // 1. 查询会话信息（含用户和岗位信息）
        ChatSession session = chatSessionMapper.selectBySessionIdWithUserInfo(sessionId, userId);
        if (session == null) {
            throw new RuntimeException("会话不存在");
        }
        
        // 2. 权限验证（仅参与者可访问）
        if (!userId.equals(session.getJobSeekerId()) && !userId.equals(session.getHrId())) {
            throw new RuntimeException("无权访问此会话");
        }
        
        // 3. 转换为SessionVO
        SessionVO vo = new SessionVO();
        vo.setSessionId(session.getSessionId());
        vo.setLastMessage(session.getLastMessage());
        vo.setLastMessageTime(session.getLastMessageTime());
        
        // 设置对方用户信息
        if (userId.equals(session.getJobSeekerId())) {
            vo.setOtherUserId(session.getHrId());
            vo.setUnreadCount(session.getSeekerUnreadCount());
        } else {
            vo.setOtherUserId(session.getJobSeekerId());
            vo.setUnreadCount(session.getHrUnreadCount());
        }
        
        // 从关联查询获取对方用户信息和岗位信息
        vo.setOtherUserName(session.getOtherUserName());
        vo.setOtherUserAvatar(session.getOtherUserAvatar());
        vo.setJobTitle(session.getJobTitle());
        
        // 查询在线状态
        vo.setIsOnline(sessionManager.isUserOnline(vo.getOtherUserId()));
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeSession(String sessionId) {
        ChatSession session = chatSessionMapper.selectBySessionId(sessionId);
        if (session == null) {
            throw new RuntimeException("会话不存在");
        }
        
        // 更新状态为CLOSED
        chatSessionMapper.updateStatus(sessionId, ChatConstant.SESSION_STATUS_CLOSED);
        
        log.info("会话已关闭: sessionId={}", sessionId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetUnreadCount(String sessionId, Long userId) {
        // 将当前用户的未读数清零
        chatSessionMapper.resetUnreadCount(sessionId, userId);
        log.debug("未读数已重置: sessionId={}, userId={}", sessionId, userId);
    }
    
    @Override
    public Map<String, Integer> getUnreadCounts(Long userId) {
        // 查询用户的所有会话
        List<ChatSession> sessions = chatSessionMapper.selectByUserId(userId, 0, 1000);
        
        // 构建sessionId -> unreadCount的映射
        return sessions.stream()
                .filter(s -> s.getSeekerUnreadCount() > 0 || s.getHrUnreadCount() > 0)
                .collect(Collectors.toMap(
                        ChatSession::getSessionId,
                        s -> userId.equals(s.getJobSeekerId()) ? 
                                s.getSeekerUnreadCount() : s.getHrUnreadCount()
                ));
    }
}
