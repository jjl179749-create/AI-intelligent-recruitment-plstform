package org.example.recsystem.module.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.ai.service.AiChatService;
import org.springframework.web.bind.annotation.*;

/**
 * AI智能助手控制器
 */
@Slf4j
@Tag(name = "AI智能助手", description = "AI对话助手相关接口")
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {
    
    private final AiChatService aiChatService;
    
    @Operation(summary = "与AI助手对话")
    @PostMapping("/chat")
    public Result<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("AI对话请求: {}", request.getMessage());
        
        String reply = aiChatService.chat(
            request.getMessage(), 
            request.getContext(), 
            request.getUserId()
        );
        
        return Result.success(new ChatResponse(reply));
    }
    
    /**
     * 对话请求DTO
     */
    @Data
    public static class ChatRequest {
        private String message;
        private String context;
        private Long userId;
    }
    
    /**
     * 对话响应DTO
     */
    @Data
    @lombok.AllArgsConstructor
    public static class ChatResponse {
        private String reply;
    }
}
