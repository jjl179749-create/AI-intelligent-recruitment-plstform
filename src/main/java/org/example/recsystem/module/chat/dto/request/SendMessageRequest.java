package org.example.recsystem.module.chat.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 发送消息请求DTO
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Data
public class SendMessageRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 接收者ID
     */
    @NotNull(message = "接收者ID不能为空")
    private Long receiverId;
    
    /**
     * 会话ID（可选，不存在则自动创建）
     */
    private String sessionId;
    
    /**
     * 消息类型：1-文本，2-图片，3-文件，4-系统消息
     */
    @NotNull(message = "消息类型不能为空")
    private Integer messageType;
    
    /**
     * 消息内容
     */
    @NotBlank(message = "消息内容不能为空")
    private String content;
    
    /**
     * 文件URL（图片/文件消息）
     */
    private String fileUrl;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
}
