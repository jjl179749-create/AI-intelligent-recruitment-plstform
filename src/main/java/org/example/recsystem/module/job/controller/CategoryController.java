package org.example.recsystem.module.job.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.result.Result;
import org.example.recsystem.module.job.entity.JobCategory;
import org.example.recsystem.module.job.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 岗位分类控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
@Tag(name = "岗位分类管理", description = "岗位分类查询接口")
public class CategoryController {
    
    private final CategoryService categoryService;
    
    /**
     * 获取所有分类列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取分类列表", description = "获取所有启用的岗位分类")
    public Result<List<JobCategory>> getCategoryList() {
        log.info("获取分类列表");
        
        List<JobCategory> categories = categoryService.getAllCategories();
        
        return Result.success(categories);
    }
    
    /**
     * 获取分类树
     */
    @GetMapping("/tree")
    @Operation(summary = "获取分类树", description = "获取层级结构的分类树")
    public Result<List<CategoryService.CategoryTreeVO>> getCategoryTree() {
        log.info("获取分类树");
        
        List<CategoryService.CategoryTreeVO> tree = categoryService.getCategoryTree();
        
        return Result.success(tree);
    }
    
    /**
     * 根据父ID获取子分类
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "获取子分类", description = "根据父分类ID获取子分类列表")
    public Result<List<JobCategory>> getChildren(
            @PathVariable Long parentId) {
        log.info("获取子分类，parentId: {}", parentId);
        
        List<JobCategory> children = categoryService.getChildrenByParentId(parentId);
        
        return Result.success(children);
    }
}
