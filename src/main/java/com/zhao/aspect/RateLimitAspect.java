package com.zhao.aspect;

import com.zhao.anno.RateLimit;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 接口限流切面
 * 
 * 功能: 自动拦截带有@RateLimit注解的接口,检查请求频率
 * 原理: 用Redis记录每个IP的请求时间,超出限制就拒绝
 * 
 * 工作流程:
 * 1. 用户请求接口 → 2. 检查是否超限 → 3. 超限则拒绝,未超限则放行
 */
@Slf4j
@Aspect
@Component
public class RateLimitAspect {
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    
    /**
     * 核心方法: 拦截并检查请求频率
     * 
     * 执行流程:
     * 1. 获取用户IP和接口路径
     * 2. 构建Redis Key (格式: rate_limit:IP:接口路径)
     * 3. 检查该IP在此接口的请求次数是否超限
     * 4. 超限则抛出异常,未超限则放行
     */
    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        // 步骤1: 获取当前请求信息
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            // 不是HTTP请求(如定时任务),直接放行
            return joinPoint.proceed();
        }
        
        HttpServletRequest request = attributes.getRequest();
        
        // 步骤2: 获取用户IP和接口路径,构建唯一的限流Key
        String ip = getClientIp(request);  // 例如: 192.168.1.100
        String uri = request.getRequestURI();  // 例如: /user/login
        String limitKey = String.format("rate_limit:%s:%s", ip, uri);  // rate_limit:192.168.1.100:/user/login
        
        // 步骤3: 获取限流配置(从@RateLimit注解中读取)
        int timeWindow = rateLimit.timeWindow();      // 时间窗口,默认60秒
        int maxRequests = rateLimit.maxRequests();    // 最大请求次数,默认5次
        
        // 步骤4: 检查是否超限
        if (!isAllowed(limitKey, timeWindow, maxRequests)) {
            log.warn("接口限流触发 | IP: {} | URI: {} | 限制: {}/{}s", ip, uri, maxRequests, timeWindow);
            throw new RuntimeException("请求过于频繁,请稍后再试");
        }
        
        // 步骤5: 未超限,放行请求
        return joinPoint.proceed();
    }
    
    /**
     * 滑动窗口限流算法
     * 使用Redis ZSET记录请求时间戳
     * 
     * @param key 限流Key
     * @param timeWindow 时间窗口(秒)
     * @param maxRequests 最大请求次数
     * @return 是否允许通过
     */
    private boolean isAllowed(String key, int timeWindow, int maxRequests) {
        long now = System.currentTimeMillis();
        long windowStart = now - timeWindow * 1000L;
        
        // 使用StringRedisTemplate的opsForZSet操作ZSET
        try {
            // 1. 移除过期成员(超出时间窗口的请求)
            stringRedisTemplate.opsForZSet().removeRangeByScore(key, Double.MIN_VALUE, (double) windowStart);
            
            // 2. 统计当前窗口内的请求数
            Long count = stringRedisTemplate.opsForZSet().zCard(key);
            
            if (count != null && count >= maxRequests) {
                // 超过限制,拒绝请求
                return false;
            }
            
            // 3. 添加当前请求时间戳
            stringRedisTemplate.opsForZSet().add(key, String.valueOf(now), (double) now);
            
            // 4. 设置Key过期时间(自动清理)
            stringRedisTemplate.expire(key, timeWindow, java.util.concurrent.TimeUnit.SECONDS);
            
            return true;
        } catch (Exception e) {
            log.error("限流检查异常 | Key: {}", key, e);
            // 异常时放行,避免影响正常业务
            return true;
        }
    }
    
    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
