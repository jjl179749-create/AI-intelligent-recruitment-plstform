package org.example.recsystem.config;

import lombok.RequiredArgsConstructor;
import org.example.recsystem.module.user.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * 用于配置拦截器、资源处理器等
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    
    private final JwtInterceptor jwtInterceptor;
    
    /**
     * 添加视图控制器
     * 将所有前端路由转发到 index.html
     *
     * @param registry 视图控制器注册器
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 根路径
        registry.addViewController("/").setViewName("forward:/index.html");
    }
    
    /**
     * 添加拦截器
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有/api/**路径
                .addPathPatterns("/api/**")
                // 排除公开接口（无需登录）
                .excludePathPatterns(
                        "/api/user/register",      // 用户注册
                        "/api/user/login",         // 用户登录
                        "/api/test/**",            // 测试接口
                        "/doc.html",               // Knife4j文档首页
                        "/swagger-ui.html",        // Swagger UI首页
                        "/webjars/**",             // Knife4j/Swagger静态资源
                        "/swagger-resources/**",   // Swagger资源配置
                        "/v3/api-docs/**"         // OpenAPI文档JSON
                );
    }
    
    /**
     * 添加静态资源映射
     * 用于访问上传的文件
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 /uploads/** 到本地目录 ./uploads/
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
