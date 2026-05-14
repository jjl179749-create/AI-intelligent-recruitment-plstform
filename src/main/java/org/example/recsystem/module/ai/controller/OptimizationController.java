package org.example.recsystem.module.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.ai.dto.request.OptimizeResumeRequest;
import org.example.recsystem.module.ai.dto.response.OptimizationSuggestionVO;
import org.example.recsystem.module.ai.service.ResumeOptimizationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 简历优化控制器
 */
@Tag(name = "简历优化建议", description = "AI简历优化建议相关接口")
@RestController
@RequestMapping("/api/ai/optimize")
@RequiredArgsConstructor
public class OptimizationController {
    
    private final ResumeOptimizationService optimizationService;
    
    @Operation(summary = "优化简历内容")
    @PostMapping
    public Result<OptimizationSuggestionVO> optimizeResume(
            @Validated @RequestBody OptimizeResumeRequest request,
            @RequestParam Long userId) {
        OptimizationSuggestionVO result = optimizationService.optimizeResume(
            request.getResumeId(), 
            request.getOptimizationType(), 
            request.getContent(), 
            userId);
        return Result.success(result);
    }
    
    @Operation(summary = "获取优化记录")
    @GetMapping("/{optimizationId}")
    public Result<OptimizationSuggestionVO> getOptimization(@PathVariable Long optimizationId) {
        OptimizationSuggestionVO result = optimizationService.getOptimization(optimizationId);
        return Result.success(result);
    }
    
    @Operation(summary = "采纳优化建议")
    @PostMapping("/accept/{optimizationId}")
    public Result<Void> acceptOptimization(@PathVariable Long optimizationId,
                                           @RequestParam Long userId) {
        optimizationService.acceptOptimization(optimizationId, userId);
        return Result.success();
    }
}
