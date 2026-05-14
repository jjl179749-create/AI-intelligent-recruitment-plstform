package org.example.recsystem.module.job.service;

import org.example.recsystem.module.job.entity.JobCategory;

import java.util.List;

/**
 * 岗位分类服务接口
 */
public interface CategoryService {
    
    /**
     * 获取所有启用的分类列表
     *
     * @return 分类列表
     */
    List<JobCategory> getAllCategories();
    
    /**
     * 根据父ID获取子分类
     *
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<JobCategory> getChildrenByParentId(Long parentId);
    
    /**
     * 获取分类树结构
     *
     * @return 分类树
     */
    List<CategoryTreeVO> getCategoryTree();
    
    /**
     * 分类树VO
     */
    class CategoryTreeVO {
        private Long id;
        private String name;
        private Long parentId;
        private Integer level;
        private List<CategoryTreeVO> children;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Long getParentId() { return parentId; }
        public void setParentId(Long parentId) { this.parentId = parentId; }
        public Integer getLevel() { return level; }
        public void setLevel(Integer level) { this.level = level; }
        public List<CategoryTreeVO> getChildren() { return children; }
        public void setChildren(List<CategoryTreeVO> children) { this.children = children; }
    }
}
