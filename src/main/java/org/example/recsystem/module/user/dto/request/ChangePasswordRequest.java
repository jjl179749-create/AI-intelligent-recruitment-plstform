package org.example.recsystem.module.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * 修改密码请求DTO
 */
@Data
public class ChangePasswordRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 旧密码
     */
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;
    
    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,20}$", 
             message = "密码必须包含大小写字母和数字，长度8-20位")
    private String newPassword;
}
