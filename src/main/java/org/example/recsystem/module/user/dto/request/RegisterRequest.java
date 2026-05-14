package org.example.recsystem.module.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户注册请求DTO
 */
@Data
public class RegisterRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户名（手机号或邮箱）
     */
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^(1[3-9]\\d{9}|[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})$", 
             message = "请输入正确的手机号或邮箱")
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d]{8,20}$", 
             message = "密码必须包含大小写字母和数字，长度8-20位")
    private String password;
    
    /**
     * 用户类型：1-求职者，2-企业HR
     */
    @NotNull(message = "用户类型不能为空")
    private Integer userType;
    
    /**
     * 昵称
     */
    private String nickname;
}
