package org.example.recsystem.module.application.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 投递状态枚举
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Getter
@AllArgsConstructor
public enum ApplicationStatusEnum {
    
    /**
     * 已投递
     */
    APPLIED(1, "已投递"),
    
    /**
     * 已查看
     */
    VIEWED(2, "已查看"),
    
    /**
     * 待面试
     */
    INTERVIEW_PENDING(3, "待面试"),
    
    /**
     * 面试中
     */
    INTERVIEWING(4, "面试中"),
    
    /**
     * 已通过
     */
    PASSED(5, "已通过"),
    
    /**
     * 已拒绝
     */
    REJECTED(6, "已拒绝"),
    
    /**
     * 已撤回
     */
    WITHDRAWN(7, "已撤回");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 状态描述
     */
    private final String description;
    
    /**
     * 根据状态码获取枚举
     * 
     * @param code 状态码
     * @return 对应的枚举值
     */
    public static ApplicationStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ApplicationStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
