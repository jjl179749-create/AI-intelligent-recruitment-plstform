package org.example.recsystem.module.ai.service;

import org.example.recsystem.module.ai.dto.response.OptimizationSuggestionVO;

/**
 * 简历优化服务接口
 */
public interface ResumeOptimizationService {
    
    /**
     * 优化简历内容
     */
    OptimizationSuggestionVO optimizeResume(Long resumeId, String optimizationType, String content, Long userId);
    
    /**
     * 获取优化记录
     */
    OptimizationSuggestionVO getOptimization(Long optimizationId);
    
    /**
     * 采纳优化建议
     */
    void acceptOptimization(Long optimizationId, Long userId);
}
