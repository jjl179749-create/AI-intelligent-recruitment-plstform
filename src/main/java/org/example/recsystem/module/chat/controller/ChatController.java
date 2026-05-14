package org.example.recsystem.module.chat.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.chat.dto.response.MessageVO;
import org.example.recsystem.module.chat.dto.response.SessionVO;
import org.example.recsystem.module.chat.service.ChatMessageService;
import org.example.recsystem.module.chat.service.ChatSessionService;
import org.example.recsystem.module.common.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 聊天控制器
 * 提供会话管理和消息查询的HTTP接口
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "聊天管理", description = "实时聊天相关接口")
public class ChatController {
    
    private final ChatSessionService chatSessionService;
    private final ChatMessageService chatMessageService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取会话列表
     * 
     * @param token JWT Token
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认20）
     * @return 会话列表
     */
    @GetMapping("/sessions")
    @Operation(summary = "获取会话列表", description = "分页获取当前用户的会话列表")
    public Result<List<SessionVO>> getSessions(
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token,
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量", example = "20") @RequestParam(defaultValue = "20") Integer pageSize) {
        
        Long userId = getUserIdFromToken(token);
        log.info("获取会话列表: userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);
        
        List<SessionVO> sessions = chatSessionService.getUserSessions(userId, pageNum, pageSize);
        return Result.success(sessions);
    }
    
    /**
     * 获取会话详情
     * 
     * @param sessionId 会话ID
     * @param token JWT Token
     * @return 会话详情
     */
    @GetMapping("/session/{sessionId}")
    @Operation(summary = "获取会话详情", description = "根据会话ID获取详细信息")
    public Result<SessionVO> getSessionDetail(
            @Parameter(description = "会话ID", required = true) @PathVariable String sessionId,
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long userId = getUserIdFromToken(token);
        log.info("获取会话详情: sessionId={}, userId={}", sessionId, userId);
        
        SessionVO session = chatSessionService.getSessionDetail(sessionId, userId);
        return Result.success(session);
    }
    
    /**
     * 创建或获取会话
     * 
     * @param hrId HR ID
     * @param jobId 岗位ID（可选）
     * @param applicationId 投递ID（可选）
     * @param token JWT Token
     * @return 会话ID
     */
    @PostMapping("/session")
    @Operation(summary = "创建或获取会话", description = "求职者与HR创建或获取已有会话")
    public Result<String> createOrGetSession(
            @Parameter(description = "HR ID", required = true) @RequestParam Long hrId,
            @Parameter(description = "岗位ID") @RequestParam(required = false) Long jobId,
            @Parameter(description = "投递ID") @RequestParam(required = false) Long applicationId,
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long jobSeekerId = getUserIdFromToken(token);
        log.info("创建/获取会话: jobSeekerId={}, hrId={}, jobId={}, applicationId={}", 
                jobSeekerId, hrId, jobId, applicationId);
        
        String sessionId = chatSessionService.getOrCreateSession(jobSeekerId, hrId, jobId, applicationId);
        return Result.success(sessionId);
    }
    
    /**
     * 获取消息历史
     * 
     * @param sessionId 会话ID
     * @param lastMessageId 最后一条消息ID（可选，用于分页）
     * @param limit 查询数量（默认20）
     * @param token JWT Token
     * @return 消息列表
     */
    @GetMapping("/messages/{sessionId}")
    @Operation(summary = "获取消息历史", description = "分页获取会话的消息历史记录")
    public Result<List<MessageVO>> getMessageHistory(
            @Parameter(description = "会话ID", required = true) @PathVariable String sessionId,
            @Parameter(description = "最后一条消息ID") @RequestParam(required = false) Long lastMessageId,
            @Parameter(description = "查询数量", example = "20") @RequestParam(defaultValue = "20") Integer limit,
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long userId = getUserIdFromToken(token);
        log.info("获取消息历史: sessionId={}, lastMessageId={}, limit={}, userId={}", 
                sessionId, lastMessageId, limit, userId);
        
        List<MessageVO> messages = chatMessageService.getMessageHistory(sessionId, lastMessageId, limit);
        return Result.success(messages);
    }
    
    /**
     * 撤回消息
     * 
     * @param messageId 消息ID
     * @param token JWT Token
     * @return 操作结果
     */
    @DeleteMapping("/message/{messageId}")
    @Operation(summary = "撤回消息", description = "撤回已发送的消息（2分钟内）")
    public Result<Void> recallMessage(
            @Parameter(description = "消息ID", required = true) @PathVariable Long messageId,
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long userId = getUserIdFromToken(token);
        log.info("撤回消息: messageId={}, userId={}", messageId, userId);
        
        chatMessageService.recallMessage(messageId, userId);
        return Result.success();
    }
    
    /**
     * 标记消息已读
     * 
     * @param messageId 消息ID
     * @param token JWT Token
     * @return 操作结果
     */
    @PutMapping("/message/{messageId}/read")
    @Operation(summary = "标记消息已读", description = "将消息标记为已读状态")
    public Result<Void> markAsRead(
            @Parameter(description = "消息ID", required = true) @PathVariable Long messageId,
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long userId = getUserIdFromToken(token);
        log.info("标记消息已读: messageId={}, userId={}", messageId, userId);
        
        chatMessageService.markAsRead(messageId);
        return Result.success();
    }
    
    /**
     * 获取未读消息总数
     * 
     * @param token JWT Token
     * @return 各会话未读数映射
     */
    @GetMapping("/unread/count")
    @Operation(summary = "获取未读消息数", description = "获取当前用户所有会话的未读消息数量")
    public Result<Map<String, Integer>> getUnreadCount(
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long userId = getUserIdFromToken(token);
        log.info("获取未读消息数: userId={}", userId);
        
        Map<String, Integer> unreadCounts = chatSessionService.getUnreadCounts(userId);
        return Result.success(unreadCounts);
    }
    
    /**
     * 重置未读数
     * 
     * @param sessionId 会话ID
     * @param token JWT Token
     * @return 操作结果
     */
    @PutMapping("/session/{sessionId}/unread/reset")
    @Operation(summary = "重置未读数", description = "进入会话时调用，将该会话未读数清零")
    public Result<Void> resetUnreadCount(
            @Parameter(description = "会话ID", required = true) @PathVariable String sessionId,
            @Parameter(description = "JWT Token", required = true) @RequestHeader("Authorization") String token) {
        
        Long userId = getUserIdFromToken(token);
        log.info("重置未读数: sessionId={}, userId={}", sessionId, userId);
        
        chatSessionService.resetUnreadCount(sessionId, userId);
        return Result.success();
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 从Token中解析用户ID
     * 
     * @param token JWT Token（可能包含Bearer前缀）
     * @return 用户ID
     */
    private Long getUserIdFromToken(String token) {
        // 移除Bearer前缀（如果存在）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            throw new RuntimeException("无效的Token");
        }
        
        return userId;
    }
}
