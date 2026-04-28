package com.zhao.service.impl;

import com.zhao.mapper.OperationLogMapper;
import com.zhao.pojo.OperationLogEntity;
import com.zhao.untils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * 异步任务服务 - 处理日志记录、文件上传等非核心后台任务
 */
@Slf4j
@Service
public class AsyncLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Autowired
    private AliOssUtil aliOssUtil;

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

    /**
     * 异步上传文件到阿里云 OSS
     * @param localFile 本地临时文件
     * @param ossFilename OSS 上的文件名
     */
    @Async("taskExecutor")
    public void uploadToOss(File localFile, String ossFilename) {
        try (InputStream inputStream = new FileInputStream(localFile)) {
            String url = aliOssUtil.upLoadFile(ossFilename, inputStream);
            log.info("✅ 异步上传成功 | 文件名: {} | URL: {}", ossFilename, url);
            // 上传成功后删除本地临时文件，释放磁盘空间
            if (localFile.exists()) {
                localFile.delete();
            }
        } catch (Exception e) {
            log.error("❌ 异步上传失败 | 文件名: {}", ossFilename, e);
        }
    }
}
