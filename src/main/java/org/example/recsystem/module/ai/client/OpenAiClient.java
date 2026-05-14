package org.example.recsystem.module.ai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.ai.config.LlmConfig;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * OpenAI客户端实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OpenAiClient implements LlmClient {
    
    private final LlmConfig llmConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    private int tokenUsage = 0;
    
    @Override
    public String generate(String prompt) {
        return generate("你是一个专业的AI助手", prompt);
    }
    
    @Override
    public String generate(String systemPrompt, String userPrompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", llmConfig.getDefaultModel());
            requestBody.put("temperature", llmConfig.getTemperature());
            requestBody.put("max_tokens", llmConfig.getMaxTokens());
            
            List<Map<String, String>> messages = new ArrayList<>();
            
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);
            
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);
            messages.add(userMessage);
            
            requestBody.put("messages", messages);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(llmConfig.getApiKey());
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                llmConfig.getApiUrl() + "/chat/completions",
                HttpMethod.POST,
                entity,
                Map.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
                
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    String content = (String) message.get("content");
                    
                    // 统计Token使用
                    Map<String, Object> usage = (Map<String, Object>) body.get("usage");
                    if (usage != null) {
                        tokenUsage = ((Number) usage.get("total_tokens")).intValue();
                    }
                    
                    return content;
                }
            }
            
            throw new RuntimeException("OpenAI API调用失败");
            
        } catch (Exception e) {
            log.error("调用OpenAI API失败", e);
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
            throw new RuntimeException("JSON解析失败", e);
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
