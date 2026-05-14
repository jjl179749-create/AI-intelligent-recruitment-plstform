package org.example.recsystem.module.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.ai.dto.request.AnalyzeMatchRequest;
import org.example.recsystem.module.ai.dto.response.MatchAnalysisVO;
import org.example.recsystem.module.ai.service.MatchAnalysisService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 匹配分析控制器
 */
@Tag(name = "人岗匹配分析", description = "AI人岗匹配分析相关接口")
@RestController
@RequestMapping("/api/ai/match")
@RequiredArgsConstructor
public class MatchController {
    
    private final MatchAnalysisService matchAnalysisService;
    
    @Operation(summary = "分析人岗匹配度")
    @PostMapping("/analyze")
    public Result<MatchAnalysisVO> analyzeMatch(@Validated @RequestBody AnalyzeMatchRequest request,
                                                @RequestParam Long userId) {
        MatchAnalysisVO result = matchAnalysisService.analyzeMatch(
            request.getJobId(), request.getResumeId(), userId);
        return Result.success(result);
    }
    
    @Operation(summary = "获取匹配分析结果")
    @GetMapping("/{applicationId}")
    public Result<MatchAnalysisVO> getMatchAnalysis(@PathVariable Long applicationId) {
        MatchAnalysisVO result = matchAnalysisService.getMatchAnalysis(applicationId);
        return Result.success(result);
    }
}
