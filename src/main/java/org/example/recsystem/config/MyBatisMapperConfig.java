package org.example.recsystem.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Mapper扫描配置
 */
@Configuration
@MapperScan("org.example.recsystem.module.**.mapper")
public class MyBatisMapperConfig {
    // 此类仅用于配置Mapper扫描路径
}
