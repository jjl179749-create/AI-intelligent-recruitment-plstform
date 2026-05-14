package org.example.recsystem.common.annotation;

import java.lang.annotation.*;

/**
 * 自动填充注解
 * 用于标记需要自动填充的公共字段（createdAt、updatedAt等）
 * 
 * 使用方式：
 * 1. 在实体类的字段上添加 @Autofill 注解
 * 2. AOP切面会在插入或更新时自动填充这些字段
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Autofill {
    
    /**
     * 填充类型
     */
    FillType value() default FillType.BOTH;
    
    /**
     * 填充类型枚举
     */
    enum FillType {
        INSERT,     // 仅插入时填充
        UPDATE,     // 仅更新时填充
        BOTH        // 插入和更新都填充
    }
}
