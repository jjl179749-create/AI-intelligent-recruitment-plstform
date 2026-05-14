package org.example.recsystem.module.ai.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * AI模块HTTP配置
 */
@Configuration
public class AiHttpConfig {
    
    /**
     * 配置RestTemplate
     */
    @Bean
    public RestTemplate restTemplate() {
        ClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 设置超时时间
        ((SimpleClientHttpRequestFactory) factory).setConnectTimeout(30000);
        ((SimpleClientHttpRequestFactory) factory).setReadTimeout(60000);
        
        return new RestTemplate(factory);
    }
    
    /**
     * 配置ObjectMapper（如果不存在）
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();
        return mapper;
    }
}
