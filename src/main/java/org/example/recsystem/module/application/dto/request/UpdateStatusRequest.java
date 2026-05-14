package org.example.recsystem.module.application.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 更新投递状态请求DTO
 * 
 * @author AI Assistant
 * @date 2026-04-16
 */
@Data
public class UpdateStatusRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 新状态
     */
    @NotNull(message = "状态不能为空")
    private Integer status;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 拒绝原因（当状态为已拒绝时必填）
     */
    private String rejectReason;
}
