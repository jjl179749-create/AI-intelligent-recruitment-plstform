package org.example.recsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * AI智能招聘系统启动类
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class RecsystemApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(RecsystemApplication.class, args);
        System.out.println("========================================");
        System.out.println("   AI智能招聘系统启动成功！");
        System.out.println("   访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}
