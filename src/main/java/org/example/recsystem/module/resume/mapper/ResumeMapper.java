package org.example.recsystem.module.resume.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.resume.entity.Resume;

import java.util.List;

/**
 * 简历Mapper接口
 */
@Mapper
public interface ResumeMapper {
    
    /**
     * 插入简历
     */
    int insert(Resume resume);
    
    /**
     * 根据ID查询简历
     */
    Resume selectById(@Param("id") Long id);
    
    /**
     * 更新简历
     */
    int updateById(Resume resume);
    
    /**
     * 删除简历（逻辑删除）
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 获取用户的默认简历
     */
    Resume selectDefaultByUserId(@Param("userId") Long userId);
    
    /**
     * 获取用户的简历列表
     */
    List<Resume> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 取消其他简历的默认状态
     */
    int cancelDefaultStatus(@Param("userId") Long userId);
    
    /**
     * 根据ID查询完整简历（包含教育、工作、项目、技能等）
     */
    Resume selectFullById(@Param("id") Long id);
}
