package org.example.recsystem.module.resume.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.recsystem.module.resume.entity.ResumeCertificate;

import java.util.List;

/**
 * 简历证书Mapper接口
 */
@Mapper
public interface ResumeCertificateMapper {
    
    /**
     * 插入证书
     */
    int insert(ResumeCertificate certificate);
    
    /**
     * 批量插入证书
     */
    int batchInsert(@Param("certificates") List<ResumeCertificate> certificates);
    
    /**
     * 根据简历ID查询证书
     */
    List<ResumeCertificate> selectByResumeId(@Param("resumeId") Long resumeId);
    
    /**
     * 根据ID查询证书
     */
    ResumeCertificate selectById(@Param("id") Long id);
    
    /**
     * 更新证书
     */
    int updateById(ResumeCertificate certificate);
    
    /**
     * 删除证书
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 删除简历的所有证书
     */
    int deleteByResumeId(@Param("resumeId") Long resumeId);
}
