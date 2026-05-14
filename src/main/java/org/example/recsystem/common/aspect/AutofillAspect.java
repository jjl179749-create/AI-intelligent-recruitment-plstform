package org.example.recsystem.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.binding.MapperMethod;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.example.recsystem.common.annotation.Autofill;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 自动填充AOP切面
 * 在Mapper方法执行前，自动填充实体类的公共字段（createdAt、updatedAt）
 * 
 * 拦截所有Mapper包下的insert和update方法
 * 
 * @author Lingma AI Assistant
 * @since 2026-04-17
 */
@Slf4j
@Aspect
@Component
public class AutofillAspect {
    
    /**
     * 插入操作前自动填充
     * 拦截所有Mapper接口中以insert、add、save开头的方法
     */
    @Before("execution(* org.example.recsystem.module.*.mapper.*.insert*(..)) || " +
            "execution(* org.example.recsystem.module.*.mapper.*.add*(..)) || " +
            "execution(* org.example.recsystem.module.*.mapper.*.save*(..))")
    public void beforeInsert(JoinPoint joinPoint) {
        log.debug("执行插入操作自动填充");
        handleAutofill(joinPoint, Autofill.FillType.INSERT);
    }
    
    /**
     * 更新操作前自动填充
     * 拦截所有Mapper接口中以update开头的方法
     */
    @Before("execution(* org.example.recsystem.module.*.mapper.*.update*(..))")
    public void beforeUpdate(JoinPoint joinPoint) {
        log.debug("执行更新操作自动填充");
        handleAutofill(joinPoint, Autofill.FillType.UPDATE);
    }
    
    /**
     * 处理自动填充逻辑
     * 
     * @param joinPoint 切点
     * @param fillType 填充类型
     */
    private void handleAutofill(JoinPoint joinPoint, Autofill.FillType fillType) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return;
        }
        
        // 遍历方法参数，查找需要填充的实体对象
        for (Object arg : args) {
            if (arg == null) {
                continue;
            }
            
            // 处理单个实体对象
            if (!isPrimitiveOrWrapper(arg.getClass()) && !isCommonType(arg.getClass())) {
                fillFields(arg, fillType);
            }
            
            // 处理Map类型参数（MyBatis @Param注解可能将参数包装为Map）
            if (arg instanceof Map) {
                Map<?, ?> map = (Map<?, ?>) arg;
                for (Object value : map.values()) {
                    if (value != null && !isPrimitiveOrWrapper(value.getClass()) && !isCommonType(value.getClass())) {
                        fillFields(value, fillType);
                    }
                }
            }
        }
    }
    
    /**
     * 填充实体对象的字段
     * 
     * @param obj 实体对象
     * @param fillType 填充类型
     */
    private void fillFields(Object obj, Autofill.FillType fillType) {
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();
        
        LocalDateTime now = LocalDateTime.now();
        
        for (Field field : fields) {
            // 检查字段是否有@Autofill注解
            Autofill autofill = field.getAnnotation(Autofill.class);
            if (autofill == null) {
                continue;
            }
            
            // 检查填充类型是否匹配
            Autofill.FillType annotationType = autofill.value();
            if (annotationType != Autofill.FillType.BOTH && annotationType != fillType) {
                continue;
            }
            
            // 设置字段值
            try {
                field.setAccessible(true);
                
                // 根据字段名自动判断填充什么值
                String fieldName = field.getName();
                Object value = null;
                
                if ("createdAt".equals(fieldName) || "created_at".equals(fieldName)) {
                    // 创建时间：仅INSERT时填充
                    if (fillType == Autofill.FillType.INSERT || annotationType == Autofill.FillType.BOTH) {
                        value = now;
                    }
                } else if ("updatedAt".equals(fieldName) || "updated_at".equals(fieldName)) {
                    // 更新时间：INSERT和UPDATE都填充
                    value = now;
                } else if ("sentAt".equals(fieldName) || "sent_at".equals(fieldName)) {
                    // 发送时间：仅INSERT时填充
                    if (fillType == Autofill.FillType.INSERT) {
                        value = now;
                    }
                } else if ("deliveredAt".equals(fieldName) || "delivered_at".equals(fieldName)) {
                    // 送达时间：仅UPDATE时填充（由业务代码控制）
                    // 这里不自动填充，由业务层决定
                    continue;
                } else if ("readAt".equals(fieldName) || "read_at".equals(fieldName)) {
                    // 阅读时间：仅UPDATE时填充（由业务代码控制）
                    // 这里不自动填充，由业务层决定
                    continue;
                } else if ("recalledAt".equals(fieldName) || "recalled_at".equals(fieldName)) {
                    // 撤回时间：仅UPDATE时填充（由业务代码控制）
                    // 这里不自动填充，由业务层决定
                    continue;
                } else if ("lastMessageTime".equals(fieldName) || "last_message_time".equals(fieldName)) {
                    // 最后消息时间：仅UPDATE时填充
                    if (fillType == Autofill.FillType.UPDATE) {
                        value = now;
                    }
                }
                
                // 如果字段值为null，则填充；否则保留原值
                if (value != null && field.get(obj) == null) {
                    field.set(obj, value);
                    log.debug("自动填充字段: {}.{} = {}", clazz.getSimpleName(), fieldName, value);
                }
                
            } catch (IllegalAccessException e) {
                log.error("自动填充字段失败: {}.{}", clazz.getSimpleName(), field.getName(), e);
            }
        }
    }
    
    /**
     * 判断是否为基本类型或包装类型
     */
    private boolean isPrimitiveOrWrapper(Class<?> clazz) {
        return clazz.isPrimitive() || 
               clazz == String.class ||
               Number.class.isAssignableFrom(clazz) ||
               Boolean.class == clazz ||
               Character.class == clazz;
    }
    
    /**
     * 判断是否为常见非实体类型
     */
    private boolean isCommonType(Class<?> clazz) {
        return clazz.isArray() ||
               Iterable.class.isAssignableFrom(clazz) ||
               Map.class.isAssignableFrom(clazz);
    }
}
