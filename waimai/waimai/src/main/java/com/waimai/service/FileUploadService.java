package com.waimai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传服务类
 * 提供统一的文件上传功能，支持图片、文档等多种文件类型
 */
@Service
public class FileUploadService {

    @Value("${waimai.upload.path}")
    private String uploadPath;

    /**
     * 上传文件
     * @param file 上传的文件
     * @return 文件的相对访问路径
     */
    public String uploadFile(MultipartFile file) {
        try {
            // 检查上传目录是否存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            String filePath = uploadPath + fileName;

            // 保存文件
            file.transferTo(new File(filePath));

            // 返回相对路径
            return "/upload/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传菜品图片
     * @param file 上传的文件
     * @return 文件的相对访问路径
     */
    public String uploadDishImage(MultipartFile file) {
        try {
            // 检查上传目录是否存在
            File uploadDir = new File(uploadPath + "dish/");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            String filePath = uploadPath + "dish/" + fileName;

            // 保存文件
            file.transferTo(new File(filePath));

            // 返回相对路径
            return "/upload/dish/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
}