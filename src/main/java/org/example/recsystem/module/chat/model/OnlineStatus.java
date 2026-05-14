package org.example.recsystem.module.chat.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 在线状态枚举
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Getter
@AllArgsConstructor
public enum OnlineStatus {
    
    /**
     * 离线
     */
    OFFLINE(0, "离线"),
    
    /**
     * 在线
     */
    ONLINE(1, "在线");
    
    private final Integer code;
    private final String desc;
    
    /**
     * 根据code获取枚举
     */
    public static OnlineStatus fromCode(Integer code) {
        if (code == null) {
            return OFFLINE;
        }
        for (OnlineStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return OFFLINE;
    }
}
