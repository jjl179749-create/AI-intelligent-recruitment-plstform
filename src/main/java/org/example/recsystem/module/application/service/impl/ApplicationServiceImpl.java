package org.example.recsystem.module.application.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.common.constant.ResultCode;
import org.example.recsystem.module.application.converter.ApplicationConverter;
import org.example.recsystem.module.application.dto.request.ApplyJobRequest;
import org.example.recsystem.module.application.dto.request.UpdateStatusRequest;
import org.example.recsystem.module.application.dto.response.ApplicationDetailVO;
import org.example.recsystem.module.application.dto.response.ApplicationVO;
import org.example.recsystem.module.application.entity.Application;
import org.example.recsystem.module.application.entity.ApplicationStatusLog;
import org.example.recsystem.module.application.enums.ApplicationStatusEnum;
import org.example.recsystem.module.application.mapper.ApplicationMapper;
import org.example.recsystem.module.application.mapper.ApplicationStatusLogMapper;
import org.example.recsystem.module.application.service.ApplicationService;
import org.example.recsystem.module.application.notification.NotificationProducer;
import org.example.recsystem.module.job.entity.Job;
import org.example.recsystem.module.job.mapper.JobMapper;
import org.example.recsystem.module.resume.entity.Resume;
import org.example.recsystem.module.resume.mapper.ResumeMapper;
import org.example.recsystem.module.user.entity.EnterpriseProfile;
import org.example.recsystem.module.user.mapper.EnterpriseProfileMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投递服务实现类
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {
    
    private final ApplicationMapper applicationMapper;
    private final ApplicationStatusLogMapper statusLogMapper;
    private final JobMapper jobMapper;
    private final ResumeMapper resumeMapper;
    private final EnterpriseProfileMapper enterpriseProfileMapper;
    private final NotificationProducer notificationProducer;
    
    // ==================== 求职者操作 ====================
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyJob(ApplyJobRequest request, Long userId) {
        log.info("投递简历，userId: {}, jobId: {}", userId, request.getJobId());
        
        // 1. 检查是否已投递
        Application existingApplication = applicationMapper.selectByUserIdAndJobId(userId, request.getJobId());
        if (existingApplication != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "您已投递过该岗位，请勿重复投递");
        }
        
        // 2. 验证岗位是否存在且正在招聘
        Job job = jobMapper.selectById(request.getJobId());
        if (job == null) {
            throw new BusinessException(ResultCode.JOB_NOT_FOUND);
        }
        if (job.getStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该岗位不在招聘中");
        }
        
        // 3. 验证简历是否属于该用户
        Resume resume = resumeMapper.selectById(request.getResumeId());
        if (resume == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "简历不存在");
        }
        if (!resume.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权使用该简历");
        }
        
        // 4. 获取企业信息（从岗位表获取company_id）
        Long companyId = job.getCompanyId();
        if (companyId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "岗位所属企业不存在");
        }
        
        // 5. 创建投递记录
        Application application = new Application();
        application.setJobId(request.getJobId());
        application.setUserId(userId);
        application.setResumeId(request.getResumeId());
        application.setCompanyId(companyId);
        application.setStatus(ApplicationStatusEnum.APPLIED.getCode());
        application.setCoverLetter(request.getCoverLetter());
        application.setAppliedAt(LocalDateTime.now());
        application.setViewedAt(null);
        application.setDeleted(0);
        
        applicationMapper.insert(application);
        
        // 6. 记录状态日志
        saveStatusLog(application.getId(), null, ApplicationStatusEnum.APPLIED.getCode(), 
                     userId, 1, "投递简历");
        
        // 7. 增加岗位投递数
        jobMapper.incrementApplyCount(request.getJobId());
        
        // 8. 异步发送通知给HR
        sendNotificationToHR(companyId, application.getId(), job.getTitle(), 
                            resume.getName() != null ? resume.getName() : "未命名简历");
        
        log.info("投递成功，applicationId: {}", application.getId());
        return application.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawApplication(Long applicationId, Long userId) {
        log.info("撤回投递，applicationId: {}, userId: {}", applicationId, userId);
        
        // 1. 查询投递记录
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "投递记录不存在");
        }
        
        // 2. 验证权限（仅本人可撤回）
        if (!application.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权撤回该投递");
        }
        
        // 3. 验证状态（只有APPLIED和VIEWED可撤回）
        Integer currentStatus = application.getStatus();
        if (!currentStatus.equals(ApplicationStatusEnum.APPLIED.getCode()) && 
            !currentStatus.equals(ApplicationStatusEnum.VIEWED.getCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, 
                "当前状态不允许撤回，只有已投递和已查看状态可以撤回");
        }
        
        // 4. 更新状态为WITHDRAWN
        application.setStatus(ApplicationStatusEnum.WITHDRAWN.getCode());
        applicationMapper.updateById(application);
        
        // 5. 记录状态日志
        saveStatusLog(applicationId, currentStatus, ApplicationStatusEnum.WITHDRAWN.getCode(), 
                     userId, 1, "求职者撤回投递");
        
        log.info("撤回投递成功，applicationId: {}", applicationId);
    }
    
    // ==================== HR操作 ====================
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long applicationId, UpdateStatusRequest request, Long hrId) {
        log.info("更新投递状态，applicationId: {}, hrId: {}, newStatus: {}", 
                applicationId, hrId, request.getStatus());
        
        // 1. 查询投递记录
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "投递记录不存在");
        }
        
        // 2. 验证HR权限
        EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(hrId);
        if (profile == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是企业HR，无权操作");
        }
        if (!application.getCompanyId().equals(profile.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该投递记录");
        }
        
        // 3. 验证状态流转合法性
        validateStatusTransition(application.getStatus(), request.getStatus());
        
        // 4. 更新状态及相关字段
        Integer oldStatus = application.getStatus();
        application.setStatus(request.getStatus());
        
        // 如果是第一次查看，设置viewedAt
        if (request.getStatus().equals(ApplicationStatusEnum.VIEWED.getCode()) && 
            application.getViewedAt() == null) {
            application.setViewedAt(LocalDateTime.now());
        }
        
        // 设置拒绝原因
        if (request.getStatus().equals(ApplicationStatusEnum.REJECTED.getCode())) {
            application.setRejectReason(request.getRejectReason());
        }
        
        // 设置HR备注
        if (request.getRemark() != null) {
            application.setHrRemark(request.getRemark());
        }
        
        applicationMapper.updateById(application);
        
        // 5. 记录状态日志
        saveStatusLog(applicationId, oldStatus, request.getStatus(), 
                     hrId, 2, request.getRemark());
        
        // 6. 异步发送通知给求职者
        Job job = jobMapper.selectById(application.getJobId());
        String jobTitle = job != null ? job.getTitle() : "未知岗位";
        sendNotificationToApplicant(application.getUserId(), applicationId, 
                                   request.getStatus(), jobTitle);
        
        log.info("状态更新成功，applicationId: {}, oldStatus: {}, newStatus: {}", 
                applicationId, oldStatus, request.getStatus());
    }
    
    // ==================== 查询操作 ====================
    
    @Override
    public ApplicationDetailVO getApplicationDetail(Long applicationId, Long userId, Integer userType) {
        log.info("获取投递详情，applicationId: {}, userId: {}, userType: {}", 
                applicationId, userId, userType);
        
        // 1. 查询投递记录
        Application application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "投递记录不存在");
        }
        
        // 2. 权限验证
        if (userType == 1) {
            // 求职者：验证userId匹配
            if (!application.getUserId().equals(userId)) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该投递详情");
            }
        } else if (userType == 2) {
            // HR：需要转换为企业档案ID再比较
            EnterpriseProfile profile = enterpriseProfileMapper.selectByUserId(userId);
            if (profile == null || !application.getCompanyId().equals(profile.getId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该投递详情");
            }
        } else {
            throw new BusinessException(ResultCode.BAD_REQUEST, "无效的用户类型");
        }
        
        // 3. 转换为DetailVO
        ApplicationDetailVO detailVO = ApplicationConverter.toDetailVO(application);
        
        // 4. 加载状态历史
        List<ApplicationStatusLog> statusLogs = statusLogMapper.selectByApplicationId(applicationId);
        detailVO.setStatusHistory(ApplicationConverter.toStatusHistoryItemList(statusLogs));
        
        return detailVO;
    }
    
    @Override
    public List<ApplicationVO> getUserApplications(Long userId, Integer pageNum, Integer pageSize) {
        log.info("获取用户投递列表，userId: {}, pageNum: {}, pageSize: {}", userId, pageNum, pageSize);
        
        // 1. 手动分页计算
        int offset = (pageNum - 1) * pageSize;
        
        // 2. 查询投递列表
        List<Application> applications = applicationMapper.selectByUserId(userId, offset, pageSize);
        
        // 3. 转换为VO列表
        return applications.stream()
                .map(ApplicationConverter::toVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countUserApplications(Long userId) {
        return applicationMapper.countByUserId(userId);
    }
    
    @Override
    public List<ApplicationVO> getCompanyApplications(Long companyId, Integer pageNum, Integer pageSize) {
        log.info("获取企业投递列表，companyId: {}, pageNum: {}, pageSize: {}", companyId, pageNum, pageSize);
        
        // 1. 手动分页计算
        int offset = (pageNum - 1) * pageSize;
        
        // 2. 查询投递列表
        List<Application> applications = applicationMapper.selectByCompanyId(companyId, offset, pageSize);
        
        // 3. 转换为VO列表
        return applications.stream()
                .map(ApplicationConverter::toVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countCompanyApplications(Long companyId) {
        return applicationMapper.countByCompanyId(companyId);
    }
    
    @Override
    public List<ApplicationVO> getJobApplications(Long jobId, Integer pageNum, Integer pageSize) {
        log.info("获取岗位投递列表，jobId: {}, pageNum: {}, pageSize: {}", jobId, pageNum, pageSize);
        
        // 1. 手动分页计算
        int offset = (pageNum - 1) * pageSize;
        
        // 2. 查询投递列表
        List<Application> applications = applicationMapper.selectByJobId(jobId, offset, pageSize);
        
        // 3. 转换为VO列表
        return applications.stream()
                .map(ApplicationConverter::toVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public long countJobApplications(Long jobId) {
        return applicationMapper.countByJobId(jobId);
    }
    
    @Override
    public Map<Integer, Long> getApplicationStatistics(Long companyId) {
        log.info("获取投递统计，companyId: {}", companyId);
        
        // 1. 调用Mapper查询
        List<Map<String, Object>> statistics = applicationMapper.countByStatus(companyId);
        
        // 2. 转换为Map<Integer, Long>
        Map<Integer, Long> result = new HashMap<>();
        for (Map<String, Object> stat : statistics) {
            Integer status = ((Number) stat.get("status")).intValue();
            Long count = ((Number) stat.get("count")).longValue();
            result.put(status, count);
        }
        
        // 3. 确保所有状态都有值（即使数量为0）
        for (ApplicationStatusEnum statusEnum : ApplicationStatusEnum.values()) {
            result.putIfAbsent(statusEnum.getCode(), 0L);
        }
        
        return result;
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 保存状态日志
     */
    private void saveStatusLog(Long applicationId, Integer oldStatus, Integer newStatus, 
                               Long operatorId, Integer operatorType, String remark) {
        ApplicationStatusLog log = new ApplicationStatusLog();
        log.setApplicationId(applicationId);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setOperatorId(operatorId);
        log.setOperatorType(operatorType);
        log.setRemark(remark);
        log.setCreatedAt(LocalDateTime.now());
        
        statusLogMapper.insert(log);
    }
    
    /**
     * 验证状态流转合法性
     */
    private void validateStatusTransition(Integer currentStatus, Integer newStatus) {
        // 终态不可更改
        if (currentStatus.equals(ApplicationStatusEnum.PASSED.getCode()) ||
            currentStatus.equals(ApplicationStatusEnum.REJECTED.getCode()) ||
            currentStatus.equals(ApplicationStatusEnum.WITHDRAWN.getCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "终态不可更改");
        }
        
        // 不能撤回已撤回的投递
        if (newStatus.equals(ApplicationStatusEnum.WITHDRAWN.getCode())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "HR不能将状态改为已撤回");
        }
        
        // 状态必须向前流转（简化规则：只要不是终态，可以流转到任何非终态）
        // 实际业务可能需要更复杂的规则
    }
    
    /**
     * 发送通知给HR（异步）
     */
    private void sendNotificationToHR(Long companyId, Long applicationId, 
                                      String jobTitle, String applicantName) {
        try {
            // 查询企业档案获取HR用户ID
            EnterpriseProfile profile = enterpriseProfileMapper.selectById(companyId);
            if (profile != null && profile.getUserId() != null) {
                notificationProducer.sendNewApplicationNotification(
                    profile.getUserId(), applicationId, jobTitle, applicantName
                );
            }
        } catch (Exception e) {
            log.error("[异步通知] 发送新投递通知失败", e);
            // 通知失败不影响主流程
        }
    }
    
    /**
     * 发送通知给求职者（异步）
     */
    private void sendNotificationToApplicant(Long userId, Long applicationId, 
                                             Integer newStatus, String jobTitle) {
        try {
            ApplicationStatusEnum statusEnum = ApplicationStatusEnum.fromCode(newStatus);
            String statusDesc = statusEnum != null ? statusEnum.getDescription() : "未知状态";
            
            notificationProducer.sendStatusChangeNotification(
                userId, applicationId, newStatus, statusDesc, jobTitle
            );
        } catch (Exception e) {
            log.error("[异步通知] 发送状态变更通知失败", e);
            // 通知失败不影响主流程
        }
    }
}
