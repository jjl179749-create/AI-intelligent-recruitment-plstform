package org.example.recsystem.module.ai.client;

/**
 * LLM客户端接口
 */
public interface LlmClient {
    
    /**
     * 调用LLM生成响应
     * @param prompt 提示词
     * @return 响应内容
     */
    String generate(String prompt);
    
    /**
     * 调用LLM生成响应（带系统提示）
     * @param systemPrompt 系统提示
     * @param userPrompt 用户提示
     * @return 响应内容
     */
    String generate(String systemPrompt, String userPrompt);
    
    /**
     * 调用LLM并解析为JSON
     * @param prompt 提示词
     * @param responseType 响应类型
     * @return 解析后的对象
     */
    <T> T generateAsJson(String prompt, Class<T> responseType);
    
    /**
     * 获取Token使用量
     * @return Token数量
     */
    int getTokenUsage();
}
