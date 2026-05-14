package org.example.recsystem.module.application.converter;

import org.example.recsystem.module.application.entity.Application;
import org.example.recsystem.module.application.entity.ApplicationStatusLog;
import org.example.recsystem.module.application.enums.ApplicationStatusEnum;
import org.example.recsystem.module.application.dto.response.ApplicationDetailVO;
import org.example.recsystem.module.application.dto.response.ApplicationVO;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 投递对象转换器
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
public class ApplicationConverter {
    
    /**
     * Entity转VO（列表展示用）
     * 
     * @param application 投递实体
     * @return 投递VO
     */
    public static ApplicationVO toVO(Application application) {
        if (application == null) {
            return null;
        }
        
        ApplicationStatusEnum statusEnum = ApplicationStatusEnum.fromCode(application.getStatus());
        
        return ApplicationVO.builder()
                .id(application.getId())
                .jobId(application.getJobId())
                .jobTitle(application.getJobTitle())
                .companyName(application.getCompanyName())
                .resumeId(application.getResumeId())
                .resumeName(application.getResumeName())
                .status(application.getStatus())
                .statusDesc(statusEnum != null ? statusEnum.getDescription() : "未知状态")
                .matchScore(application.getMatchScore())
                .appliedAt(application.getAppliedAt())
                .viewedAt(application.getViewedAt())
                .build();
    }
    
    /**
     * Entity转DetailVO（详情展示用）
     * 
     * @param application 投递实体
     * @return 投递详情VO
     */
    public static ApplicationDetailVO toDetailVO(Application application) {
        if (application == null) {
            return null;
        }
        
        ApplicationStatusEnum statusEnum = ApplicationStatusEnum.fromCode(application.getStatus());
        
        return ApplicationDetailVO.builder()
                .id(application.getId())
                .jobId(application.getJobId())
                .jobTitle(application.getJobTitle())
                .companyName(application.getCompanyName())
                .resumeName(application.getResumeName())
                .applicantName(application.getApplicantName())
                .status(application.getStatus())
                .statusDesc(statusEnum != null ? statusEnum.getDescription() : "未知状态")
                .coverLetter(application.getCoverLetter())
                .hrRemark(application.getHrRemark())
                .interviewTime(application.getInterviewTime())
                .interviewLocation(application.getInterviewLocation())
                .interviewForm(application.getInterviewForm())
                .rejectReason(application.getRejectReason())
                .appliedAt(application.getAppliedAt())
                .viewedAt(application.getViewedAt())
                .build();
    }
    
    /**
     * 状态日志Entity转DetailVO.StatusHistoryItem
     * 
     * @param log 状态日志实体
     * @return 状态历史项
     */
    public static ApplicationDetailVO.StatusHistoryItem toStatusHistoryItem(ApplicationStatusLog log) {
        if (log == null) {
            return null;
        }
        
        ApplicationStatusEnum newStatusEnum = ApplicationStatusEnum.fromCode(log.getNewStatus());
        
        return ApplicationDetailVO.StatusHistoryItem.builder()
                .oldStatus(log.getOldStatus())
                .newStatus(log.getNewStatus())
                .statusDesc(newStatusEnum != null ? newStatusEnum.getDescription() : "未知状态")
                .operatorId(log.getOperatorId())
                .operatorType(log.getOperatorType())
                .remark(log.getRemark())
                .createdAt(log.getCreatedAt())
                .build();
    }
    
    /**
     * 状态日志列表转StatusHistoryItem列表
     * 
     * @param logs 状态日志列表
     * @return 状态历史项列表
     */
    public static List<ApplicationDetailVO.StatusHistoryItem> toStatusHistoryItemList(List<ApplicationStatusLog> logs) {
        if (logs == null || logs.isEmpty()) {
            return List.of();
        }
        
        return logs.stream()
                .map(ApplicationConverter::toStatusHistoryItem)
                .collect(Collectors.toList());
    }
}
