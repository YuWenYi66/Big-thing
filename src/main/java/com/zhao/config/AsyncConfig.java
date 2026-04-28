package com.zhao.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步任务线程池配置 - 用于管理后台任务的执行资源
 */
@Configuration
@EnableAsync // 开启 Spring Boot 的异步任务支持
public class AsyncConfig {

    @Bean("taskExecutor")
    public Executor asyncServiceExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 1. 核心线程数：日常保持的线程数量，类似于常驻员工
        executor.setCorePoolSize(5);
        
        // 2. 最大线程数：高峰期允许创建的最大线程数，防止资源耗尽
        executor.setMaxPoolSize(10);
        
        // 3. 队列容量：当核心线程忙时，任务在此排队等待
        executor.setQueueCapacity(200);
        
        // 4. 线程空闲时间：超过核心线程数的线程在多久后回收，节省资源
        executor.setKeepAliveSeconds(60);
        
        // 5. 线程名前缀：方便在日志中排查是哪个线程在执行任务
        executor.setThreadNamePrefix("async-log-");
        
        // 6. 拒绝策略：当队列满了且达到最大线程数时，由调用线程（主线程）亲自执行
        // 这样可以保证日志不丢失，同时也起到了限流保护作用
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        executor.initialize();
        return executor;
    }
}
