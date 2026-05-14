package org.example.recsystem.config;

import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * MyBatis配置类
 */
@Configuration
public class MyBatisConfig {

    /**
     * 配置PageHelper分页插件
     */
    @Bean
    public PageInterceptor pageInterceptor() {
        PageInterceptor interceptor = new PageInterceptor();
        Properties properties = new Properties();
        // 设置数据库方言
        properties.setProperty("helperDialect", "mysql");
        // 开启合理化分页（pageNum<=0时会查询第一页，pageNum>pages时会查询最后一页）
        properties.setProperty("reasonable", "true");
        // 支持通过Mapper接口参数来传递分页参数
        properties.setProperty("supportMethodsArguments", "true");
        // 为了支持startPage(Object params)方法
        properties.setProperty("params", "count=countSql");
        interceptor.setProperties(properties);
        return interceptor;
    }
}
