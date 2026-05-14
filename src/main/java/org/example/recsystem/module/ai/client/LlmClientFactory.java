package org.example.recsystem.module.ai.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.module.ai.config.AiConfig;
import org.springframework.stereotype.Component;

/**
 * LLM客户端工厂 - 根据配置动态选择客户端
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmClientFactory {
    
    private final AiConfig aiConfig;
    private final OpenAiClient openAiClient;
    private final VolcEngineClient volcEngineClient;
    
    /**
     * 获取LLM客户端实例
     * 根据ai.provider配置动态返回对应的客户端
     */
    public LlmClient getClient() {
        String provider = aiConfig.getProvider();
        
        log.debug("当前使用的LLM提供商: {}", provider);
        
        return switch (provider.toLowerCase()) {
            case "openai" -> {
                log.info("使用OpenAI客户端");
                yield openAiClient;
            }
            case "volcengine", "huoshan" -> {
                log.info("使用火山引擎客户端");
                yield volcEngineClient;
            }
            default -> {
                log.warn("不支持的LLM提供商: {}，使用默认火山引擎", provider);
                yield volcEngineClient;
            }
        };
    }
}
