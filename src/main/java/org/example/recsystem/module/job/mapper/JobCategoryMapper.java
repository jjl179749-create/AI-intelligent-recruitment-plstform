package org.example.recsystem.module.job.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.job.entity.JobCategory;

import java.util.List;

/**
 * 岗位分类Mapper接口
 */
@Mapper
public interface JobCategoryMapper {
    
    /**
     * 查询所有启用的分类
     */
    List<JobCategory> selectActiveCategories();
    
    /**
     * 根据ID查询分类
     */
    JobCategory selectById(@Param("id") Long id);
    
    /**
     * 根据父ID查询子分类
     */
    List<JobCategory> selectByParentId(@Param("parentId") Long parentId);
}
