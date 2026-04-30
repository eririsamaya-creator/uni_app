package com.waimai.controller;

import com.waimai.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 测试控制器
 * 用于测试文件上传功能
 */
@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private FileUploadService fileUploadService;

    /**
     * 测试文件上传
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    public String testUpload(@RequestParam("file") MultipartFile file) {
        try {
            String filePath = fileUploadService.uploadFile(file);
            return "上传成功！文件路径：" + filePath;
        } catch (Exception e) {
            return "上传失败：" + e.getMessage();
        }
    }

    /**
     * 测试健康状态
     * @return 健康状态
     */
    @RequestMapping("/health")
    public String health() {
        return "应用运行正常！";
    }
}