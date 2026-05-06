package com.zhao.service.impl;

import com.zhao.mapper.OperationLogMapper;
import com.zhao.pojo.OperationLogEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步任务服务 - 处理日志记录、文件上传等非核心后台任务
 */
@Slf4j
@Service
public class AsyncLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 异步保存操作日志
     * 使用 taskExecutor 线程池执行，避免阻塞主业务线程
     */
    @Async("taskExecutor") // 指定使用我们在 AsyncConfig 中定义的线程池
    public void saveLog(OperationLogEntity logEntity) {
        try {
            operationLogMapper.insert(logEntity);
        } catch (Exception e) {
            // 异步线程中的异常需要手动捕获并记录，否则会静默失败
            log.error("异步日志保存失败", e);
        }
    }
}
