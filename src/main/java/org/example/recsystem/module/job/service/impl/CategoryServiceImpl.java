package org.example.recsystem.module.job.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.job.entity.JobCategory;
import org.example.recsystem.module.job.mapper.JobCategoryMapper;
import org.example.recsystem.module.job.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 岗位分类服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    
    private final JobCategoryMapper jobCategoryMapper;
    
    @Override
    public List<JobCategory> getAllCategories() {
        log.info("获取所有启用的分类");
        return jobCategoryMapper.selectActiveCategories();
    }
    
    @Override
    public List<JobCategory> getChildrenByParentId(Long parentId) {
        log.info("获取子分类，parentId: {}", parentId);
        return jobCategoryMapper.selectByParentId(parentId);
    }
    
    @Override
    public List<CategoryTreeVO> getCategoryTree() {
        log.info("获取分类树");
        
        // 1. 获取所有启用的分类
        List<JobCategory> allCategories = jobCategoryMapper.selectActiveCategories();
        
        // 2. 转换为VO
        List<CategoryTreeVO> allVOs = allCategories.stream()
                .map(this::convertToTreeVO)
                .collect(Collectors.toList());
        
        // 3. 构建树结构
        Map<Long, List<CategoryTreeVO>> parentMap = allVOs.stream()
                .collect(Collectors.groupingBy(CategoryTreeVO::getParentId));
        
        // 4. 设置子节点
        allVOs.forEach(vo -> {
            List<CategoryTreeVO> children = parentMap.get(vo.getId());
            vo.setChildren(children != null ? children : new ArrayList<>());
        });
        
        // 5. 返回一级分类（parentId=0）
        return parentMap.getOrDefault(0L, new ArrayList<>());
    }
    
    /**
     * 转换为树VO
     */
    private CategoryTreeVO convertToTreeVO(JobCategory category) {
        CategoryTreeVO vo = new CategoryTreeVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setParentId(category.getParentId());
        vo.setLevel(category.getLevel());
        return vo;
    }
}
