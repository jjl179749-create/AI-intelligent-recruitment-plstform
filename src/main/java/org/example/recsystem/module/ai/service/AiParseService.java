package org.example.recsystem.module.ai.service;

import org.example.recsystem.module.ai.dto.response.ParseResultVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;

/**
 * AI解析服务接口
 */
public interface AiParseService {
    
    /**
     * 异步解析简历
     */
    CompletableFuture<Long> parseResumeAsync(Long resumeId, Long userId);
    
    /**
     * 同步解析简历
     */
    ParseResultVO parseResumeSync(MultipartFile file, Long userId);
    
    /**
     * 获取解析结果
     */
    ParseResultVO getParseResult(Long logId);
    
    /**
     * 重新解析
     */
    CompletableFuture<Long> reparseResume(Long resumeId, Long userId);
}
