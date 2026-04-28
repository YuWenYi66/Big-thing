package com.zhao.controller;

import com.zhao.pojo.Result;
import com.zhao.pojo.ResultCode;
import com.zhao.service.impl.AsyncLogService;
import com.zhao.untils.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器 - 支持图片压缩和缩略图生成
 */
@RestController
public class FileUploadController {
    
    @Autowired
    private FileUploadUtil fileUploadUtil;

    @Autowired
    private AsyncLogService asyncLogService;
    
    /**
     * 文件上传接口 - 自动压缩图片并生成缩略图
     * @param file 上传的文件，最大5MB
     * @return 上传后的文件URL
     * @throws IOException IO异常
     */
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws Exception {
        // 1. 校验文件大小（最大5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error(ResultCode.FILE_TOO_LARGE, "文件大小不能超过5MB");
        }
        
        // 2. 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        
        // 3. 校验文件类型是否为允许的图片格式
        if (!fileUploadUtil.isValidImageType(originalFilename)) {
            return Result.error(ResultCode.FILE_TYPE_NOT_SUPPORTED, "只支持jpg/jpeg/png/gif/bmp格式的图片");
        }
        
        // 3. 生成唯一文件名，防止文件覆盖
        String filename = UUID.randomUUID().toString() +
                originalFilename.substring(originalFilename.lastIndexOf("."));
        
        // 4. 压缩图片并生成缩略图（同步执行，确保快速拿到处理后的数据）
        Map<String, InputStream> images = fileUploadUtil.compressImage(file);
        InputStream originalStream = images.get("original");
        InputStream thumbnailStream = images.get("thumbnail");
        
        // 5. 将压缩后的流保存到本地临时目录
        Path tempDir = Files.createTempDirectory("upload-");
        File originalFile = new File(tempDir.toFile(), filename);
        File thumbnailFile = new File(tempDir.toFile(), "thumb_" + filename);
        
        // 使用 Files.copy 将 InputStream 写入临时文件
        Files.copy(originalStream, originalFile.toPath());
        Files.copy(thumbnailStream, thumbnailFile.toPath());
        
        // 6. 关闭输入流
        originalStream.close();
        thumbnailStream.close();
        
        // 7. 异步上传到 OSS（不阻塞主线程）
        asyncLogService.uploadToOss(originalFile, filename);
        asyncLogService.uploadToOss(thumbnailFile, "thumb_" + filename);
        
        // 8. 立即返回一个预生成的 URL（或者返回“处理中”状态）
        // 注意：实际生产中，前端可能需要轮询或通过 WebSocket 接收上传完成通知
        String previewUrl = "https://big-event-gwd.oss-cn-beijing.aliyuncs.com/" + filename;
        return Result.success(previewUrl);
    }
}
