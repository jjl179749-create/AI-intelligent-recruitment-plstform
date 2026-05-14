package org.example.recsystem;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ连接测试类
 * 应用启动时自动测试RabbitMQ连接
 */
@Slf4j
@Component
public class RabbitMQConnectionTest implements CommandLineRunner {
    
    private final ConnectionFactory connectionFactory;
    
    public RabbitMQConnectionTest(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }
    
    @Override
    public void run(String... args) {
        try {
            log.info("========== 开始测试RabbitMQ连接 ==========");
            
            // 尝试创建连接
            var connection = connectionFactory.createConnection();
            
            if (connection != null) {
                log.info("✅ RabbitMQ连接成功！");
                log.info("   - Host: {}", connectionFactory.getHost());
                log.info("   - Port: {}", connectionFactory.getPort());
                log.info("   - Virtual Host: {}", connectionFactory.getVirtualHost());
                
                // 关闭连接
                connection.close();
                
                log.info("✅ RabbitMQ连接测试通过！");
            } else {
                log.error("❌ RabbitMQ连接失败：无法创建连接");
            }
            
            log.info("========== RabbitMQ连接测试完成 ==========");
            
        } catch (Exception e) {
            log.error("❌ RabbitMQ连接测试失败！", e);
            log.error("请检查：");
            log.error("1. RabbitMQ服务是否已启动");
            log.error("2. 端口5672是否可访问");
            log.error("3. 用户名密码是否正确（默认：guest/guest）");
            log.error("4. application.yaml配置是否正确");
        }
    }
}
