package org.example.recsystem.module.ai.service;

import org.example.recsystem.module.ai.dto.response.MatchAnalysisVO;

/**
 * 匹配分析服务接口
 */
public interface MatchAnalysisService {
    
    /**
     * 分析人岗匹配度
     */
    MatchAnalysisVO analyzeMatch(Long jobId, Long resumeId, Long userId);
    
    /**
     * 获取匹配分析结果
     */
    MatchAnalysisVO getMatchAnalysis(Long applicationId);
}
