package org.example.recsystem.module.ai.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.ai.dto.request.ParseResumeRequest;
import org.example.recsystem.module.ai.dto.response.ParseResultVO;
import org.example.recsystem.module.ai.service.AiParseService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;

/**
 * AI解析控制器
 */
@Tag(name = "AI简历解析", description = "AI简历解析相关接口")
@RestController
@RequestMapping("/api/ai/parse")
@RequiredArgsConstructor
public class AiParseController {
    
    private final AiParseService aiParseService;
    
    @Operation(summary = "异步解析简历")
    @PostMapping("/async")
    public Result<Long> parseResumeAsync(@Validated @RequestBody ParseResumeRequest request,
                                         @RequestParam Long userId) {
        CompletableFuture<Long> future = aiParseService.parseResumeAsync(request.getResumeId(), userId);
        // 立即返回日志ID，实际解析在后台进行
        return Result.success(future.join());
    }
    
    @Operation(summary = "同步解析简历文件")
    @PostMapping("/sync")
    public Result<ParseResultVO> parseResumeSync(@RequestParam("file") MultipartFile file,
                                                  @RequestParam Long userId) {
        ParseResultVO result = aiParseService.parseResumeSync(file, userId);
        return Result.success(result);
    }
    
    @Operation(summary = "获取解析结果")
    @GetMapping("/result/{logId}")
    public Result<ParseResultVO> getParseResult(@PathVariable Long logId) {
        ParseResultVO result = aiParseService.getParseResult(logId);
        return Result.success(result);
    }
    
    @Operation(summary = "重新解析简历")
    @PostMapping("/reparse")
    public Result<Long> reparseResume(@Validated @RequestBody ParseResumeRequest request,
                                      @RequestParam Long userId) {
        CompletableFuture<Long> future = aiParseService.reparseResume(request.getResumeId(), userId);
        return Result.success(future.join());
    }
}
