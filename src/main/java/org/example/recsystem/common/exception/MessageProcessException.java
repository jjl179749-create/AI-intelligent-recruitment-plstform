package org.example.recsystem.common.exception;

/**
 * 消息处理异常类
 * 用于RabbitMQ消息处理过程中的异常
 * 
 * @author AI Assistant
 * @date 2026-04-27
 */
public class MessageProcessException extends RuntimeException {
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 任务类型
     */
    private String taskType;
    
    /**
     * 重试次数
     */
    private Integer retryCount;
    
    public MessageProcessException(String message) {
        super(message);
    }
    
    public MessageProcessException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public MessageProcessException(String taskId, String taskType, String message) {
        super(message);
        this.taskId = taskId;
        this.taskType = taskType;
    }
    
    public MessageProcessException(String taskId, String taskType, String message, Throwable cause) {
        super(message, cause);
        this.taskId = taskId;
        this.taskType = taskType;
    }
    
    public MessageProcessException(String taskId, String taskType, Integer retryCount, String message) {
        super(message);
        this.taskId = taskId;
        this.taskType = taskType;
        this.retryCount = retryCount;
    }
    
    public MessageProcessException(String taskId, String taskType, Integer retryCount, String message, Throwable cause) {
        super(message, cause);
        this.taskId = taskId;
        this.taskType = taskType;
        this.retryCount = retryCount;
    }
    
    public String getTaskId() {
        return taskId;
    }
    
    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
    
    public String getTaskType() {
        return taskType;
    }
    
    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }
    
    public Integer getRetryCount() {
        return retryCount;
    }
    
    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }
}
