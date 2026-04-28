package com.zhao.anno;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 */
@Target(ElementType.METHOD)  // 注解作用于方法上
@Retention(RetentionPolicy.RUNTIME)  // 运行时可见，AOP可以读取
public @interface OperationLog {
    
    /**
     * 操作模块名称
     * 例如：文章管理、用户管理、分类管理
     */
    String module() default "";
    
    /**
     * 操作类型
     * 例如：新增、删除、修改、查询
     */
    String operation() default "";
}
