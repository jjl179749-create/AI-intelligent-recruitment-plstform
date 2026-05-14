package org.example.recsystem;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 环境变量测试 - 启动时打印环境变量
 * 仅用于开发测试，生产环境请删除
 */
@Component
public class EnvironmentTest implements CommandLineRunner {
    
    @Override
    public void run(String... args) {
        System.out.println("========== 环境变量检查 ==========");
        
        // 检查火山引擎配置
        String volcApiKey = System.getenv("VOLCENGINE_API_KEY");
        String volcModel = System.getenv("VOLCENGINE_MODEL");
        
        System.out.println("VOLCENGINE_API_KEY: " + 
            (volcApiKey != null ? "✅ 已设置 (" + volcApiKey.substring(0, Math.min(15, volcApiKey.length())) + "...)" : "❌ 未设置"));
        System.out.println("VOLCENGINE_MODEL: " + 
            (volcModel != null ? "✅ " + volcModel : "⚠️  未设置（将使用默认值: doubao-pro-32k）"));
        
        // 检查OpenAI配置
        String openaiKey = System.getenv("OPENAI_API_KEY");
        System.out.println("OPENAI_API_KEY: " + 
            (openaiKey != null ? "✅ 已设置" : "⚠️  未设置"));
        
        System.out.println("==================================");
        
        // 详细诊断
        if (volcApiKey == null) {
            System.out.println("\n❌ 错误：VOLCENGINE_API_KEY 环境变量未找到");
            System.out.println("\n解决方案：");
            System.out.println("1. 确认已在系统环境变量中设置 VOLCENGINE_API_KEY");
            System.out.println("2. 完全关闭并重启 IDEA");
            System.out.println("3. 或在 IDEA 运行配置中直接设置环境变量");
            System.out.println("\n临时解决方案：在 application.yaml 中直接配置 API Key");
        } else if (volcApiKey.contains("your-") || volcApiKey.contains("placeholder")) {
            System.out.println("\n⚠️  警告：API密钥似乎是占位符，请替换为真实密钥");
            System.out.println("当前值: " + volcApiKey);
        } else {
            System.out.println("\n✅ 火山引擎配置正确！");
        }
    }
}
