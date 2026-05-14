package org.example.recsystem.module.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AiConfig {
    
    /**
     * LLM提供商：openai, tongyi, volcengine
     */
    private String provider = "volcengine";
    
    /**
     * 默认模型
     */
    private String defaultModel = "gpt-3.5-turbo";
    
    /**
     * 超时时间（秒）
     */
    private Integer timeout = 30;
    
    /**
     * 最大重试次数
     */
    private Integer maxRetries = 3;
    
    /**
     * 是否启用异步处理
     */
    private Boolean asyncEnabled = true;
}
