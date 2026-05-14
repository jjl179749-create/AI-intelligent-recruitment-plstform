package org.example.recsystem.module.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 火山引擎（豆包大模型）客户端
 * API文档: https://www.volcengine.com/docs/82379/1263482
 */
@Slf4j
@Component("volcEngineClient")
public class VolcEngineClient implements LlmClient {
    
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;
    
    // 火山引擎配置（优先从配置文件读取，其次从环境变量）
    private static final String API_URL = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";
    
    public VolcEngineClient(ObjectMapper objectMapper,
                           @Value("${llm.volcengine.api-key:}") String apiKey,
                           @Value("${llm.volcengine.model:doubao-pro-32k}") String model) {
        this.objectMapper = objectMapper;
        // 优先使用配置文件中的API Key，如果为空则从环境变量读取
        this.apiKey = (apiKey != null && !apiKey.isEmpty()) ? apiKey : System.getenv("VOLCENGINE_API_KEY");
        this.model = (model != null && !model.isEmpty()) ? model : 
                     (System.getenv("VOLCENGINE_MODEL") != null ? System.getenv("VOLCENGINE_MODEL") : "doubao-pro-32k");
        
        if (this.apiKey == null || this.apiKey.isEmpty()) {
            log.warn("⚠️ 火山引擎API Key未配置！请在application.yaml中配置llm.volcengine.api-key或设置环境变量VOLCENGINE_API_KEY");
        }
    }
    
    private int tokenUsage = 0;
    
    @Override
    public String generate(String prompt) {
        return generate("你是一个专业的AI助手，擅长简历分析和人岗匹配。", prompt);
    }
    
    @Override
    public String generate(String systemPrompt, String userPrompt) {
        try {
            // 检查API Key是否配置
            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("火山引擎API Key未配置，请在application.yaml中配置llm.volcengine.api-key");
            }
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            
            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();
            
            // 系统提示
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);
            
            // 用户提示
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);
            messages.add(userMessage);
            
            requestBody.put("messages", messages);
            
            // 创建HTTP客户端
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 发送请求
            ResponseEntity<Map> response = restTemplate.exchange(
                API_URL,
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            // 处理响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    String content = (String) message.get("content");
                    
                    // 统计Token使用量
                    Map<String, Object> usage = (Map<String, Object>) body.get("usage");
                    if (usage != null) {
                        Number totalTokens = (Number) usage.get("total_tokens");
                        if (totalTokens != null) {
                            tokenUsage = totalTokens.intValue();
                        }
                    }
                    
                    log.debug("火山引擎API调用成功，Token使用量: {}", tokenUsage);
                    return content;
                }
            }
            
            throw new RuntimeException("火山引擎API返回异常");
            
        } catch (Exception e) {
            log.error("调用火山引擎API失败", e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public <T> T generateAsJson(String prompt, Class<T> responseType) {
        try {
            String jsonStr = generate(prompt);
            
            // 提取JSON部分（可能包含markdown格式）
            jsonStr = extractJson(jsonStr);
            
            return objectMapper.readValue(jsonStr, responseType);
            
        } catch (Exception e) {
            log.error("解析JSON响应失败", e);
            throw new RuntimeException("JSON解析失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public int getTokenUsage() {
        return tokenUsage;
    }
    
    /**
     * 从响应中提取JSON
     */
    private String extractJson(String text) {
        // 尝试提取```json ... ```中的内容
        int start = text.indexOf("```json");
        if (start != -1) {
            start += 7;
            int end = text.indexOf("```", start);
            if (end != -1) {
                return text.substring(start, end).trim();
            }
        }
        
        // 尝试找到第一个{和最后一个}
        int firstBrace = text.indexOf("{");
        int lastBrace = text.lastIndexOf("}");
        if (firstBrace != -1 && lastBrace != -1) {
            return text.substring(firstBrace, lastBrace + 1);
        }
        
        return text;
    }
}
