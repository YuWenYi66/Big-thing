package com.zhao.untils;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传工具类 - 提供图片压缩和缩略图生成功能
 */
@Component
public class FileUploadUtil {

    /**
     * 压缩图片并生成缩略图
     * @param file 原始文件
     * @return Map包含原图输入流和缩略图输入流
     * @throws IOException IO异常
     */
    public Map<String, InputStream> compressImage(MultipartFile file) throws IOException {
        Map<String, InputStream> result = new HashMap<>();

        // 1. 压缩原图：保持最大宽度1920px，质量80%
        ByteArrayOutputStream originalOs = new ByteArrayOutputStream(); // 用于保存压缩后的图片数据
        Thumbnails.of(file.getInputStream())
                .width(1920)  // 限制最大宽度，高度自动等比缩放
                .outputQuality(0.8)  // 压缩质量为80%
                .toOutputStream(originalOs);
        result.put("original", new ByteArrayInputStream(originalOs.toByteArray())); // 将压缩后的图片数据保存为输入流

        // 2. 生成缩略图：固定200x200尺寸，用于列表展示
        ByteArrayOutputStream thumbnailOs = new ByteArrayOutputStream();
        Thumbnails.of(file.getInputStream())
                .size(200, 200)  // 缩略图尺寸
                .outputQuality(0.8)
                .toOutputStream(thumbnailOs);
        result.put("thumbnail", new ByteArrayInputStream(thumbnailOs.toByteArray())); // 将缩略图数据保存为输入流

        return result;
    }

    /**
     * 验证文件类型是否为允许的图片格式
     * @param filename 文件名
     * @return true表示合法，false表示非法
     */
    public boolean isValidImageType(String filename) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }
        String lowerCaseFilename = filename.toLowerCase();
        // Thumbnailator支持的格式：jpg/jpeg/png/gif/bmp
        return lowerCaseFilename.endsWith(".jpg") ||
               lowerCaseFilename.endsWith(".jpeg") ||
               lowerCaseFilename.endsWith(".png") ||
               lowerCaseFilename.endsWith(".gif") ||
               lowerCaseFilename.endsWith(".bmp");
    }
}
