package org.example.recsystem.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {
    
    // ==================== 成功 ====================
    SUCCESS(200, "操作成功"),
    
    // ==================== 客户端错误（4xx）====================
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    
    // ==================== 服务器错误（5xx）====================
    ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),
    
    // ==================== 业务错误码（1xxx - 用户模块）====================
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    ACCOUNT_LOCKED(1004, "账户已被锁定"),
    ACCOUNT_DISABLED(1005, "账户已被禁用"),
    TOKEN_EXPIRED(1006, "Token已过期"),
    TOKEN_INVALID(1007, "Token无效"),
    
    // ==================== 业务错误码（2xxx - 岗位模块）====================
    JOB_NOT_FOUND(2001, "岗位不存在"),
    JOB_ALREADY_EXISTS(2002, "岗位已存在"),
    JOB_OFFLINE(2003, "岗位已下架"),
    JOB_PERMISSION_DENIED(2004, "无权操作该岗位"),
    
    // ==================== 业务错误码（3xxx - 简历模块）====================
    RESUME_NOT_FOUND(3001, "简历不存在"),
    RESUME_PERMISSION_DENIED(3002, "无权操作该简历"),
    RESUME_PARSE_FAILED(3003, "简历解析失败"),
    RESUME_FILE_INVALID(3004, "简历文件格式无效"),
    RESUME_FILE_TOO_LARGE(3005, "简历文件过大"),
    
    // ==================== 业务错误码（4xxx - 投递模块）====================
    APPLICATION_NOT_FOUND(4001, "投递记录不存在"),
    APPLICATION_ALREADY_EXISTS(4002, "请勿重复投递"),
    APPLICATION_WITHDRAW_FAILED(4003, "撤回失败"),
    APPLICATION_PERMISSION_DENIED(4004, "无权操作该投递记录"),
    
    // ==================== 业务错误码（5xxx - AI模块）====================
    AI_QUOTA_EXCEEDED(5001, "AI使用次数已用完"),
    AI_PARSE_FAILED(5002, "AI解析失败"),
    AI_SERVICE_UNAVAILABLE(5003, "AI服务不可用"),
    
    // ==================== 业务错误码（6xxx - 聊天模块）====================
    CHAT_SESSION_NOT_FOUND(6001, "会话不存在"),
    CHAT_MESSAGE_NOT_FOUND(6002, "消息不存在"),
    CHAT_PERMISSION_DENIED(6003, "无权访问该会话"),
    MESSAGE_RECALL_EXPIRED(6004, "超过撤回时间"),
    
    // ==================== 业务错误码（7xxx - 文件模块）====================
    FILE_UPLOAD_FAILED(7001, "文件上传失败"),
    FILE_NOT_FOUND(7002, "文件不存在"),
    FILE_TYPE_NOT_SUPPORTED(7003, "不支持的文件类型");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 消息
     */
    private final String message;
}
