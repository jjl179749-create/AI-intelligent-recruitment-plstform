package org.example.recsystem.module.chat.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 撤回消息请求DTO
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Data
public class RecallMessageRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 消息ID
     */
    @NotNull(message = "消息ID不能为空")
    private Long messageId;
}
