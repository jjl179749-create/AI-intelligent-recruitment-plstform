package org.example.recsystem.module.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * LLM配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "llm.openai")
public class LlmConfig {
    
    private String apiKey;
    
    private String apiUrl = "https://api.openai.com/v1";
    
    private String defaultModel = "gpt-3.5-turbo";
    
    private Double temperature = 0.7;
    
    private Integer maxTokens = 2000;
}
