package com.zhao.anno;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解
 * 
 * 作用: 防止接口被频繁调用(如暴力破解、恶意刷接口)
 * 原理: 在指定时间内,只允许固定次数的请求,超出的请求会被拒绝
 * 
 * 使用示例:
 * @RateLimit(timeWindow = 60, maxRequests = 5)  // 60秒内最多5次请求
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * 时间窗口大小(单位:秒)
     * 例如: 60表示统计最近60秒内的请求数
     */
    int timeWindow() default 60;
    
    /**
     * 时间窗口内允许的最大请求次数
     * 例如: 5表示最多允许5次请求,第6次会被拒绝
     */
    int maxRequests() default 5;
}
