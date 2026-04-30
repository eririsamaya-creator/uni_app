package com.waimai.controller;

import com.waimai.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/upload")
public class UploadController {

    // 上传文件保存路径
    private static final String UPLOAD_PATH = System.getProperty("user.dir") + "/src/main/resources/static/uploads/";
    // 店铺图片保存路径
    private static final String SHOP_UPLOAD_PATH = System.getProperty("user.dir") + "/uploads/shop/";

    /**
     * 上传头像
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/avatar")
    public Result<?> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 检查文件类型（部分客户端 contentType 可能为空）
            String contentType = file.getContentType();
            if (contentType != null && !contentType.startsWith("image/")) {
                return Result.error("请上传图片文件");
            }

            // 生成唯一文件名（小程序端可能无扩展名，需兜底）
            String originalFilename = file.getOriginalFilename();
            String suffix = ".jpg";
            if (originalFilename != null) {
                int dot = originalFilename.lastIndexOf('.');
                if (dot >= 0) {
                    suffix = originalFilename.substring(dot);
                }
            }
            String fileName = UUID.randomUUID().toString() + suffix;

            // 确保上传目录存在
            File uploadDir = new File(UPLOAD_PATH);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 保存文件
            File dest = new File(UPLOAD_PATH + fileName);
            file.transferTo(dest);

            // 返回文件访问路径
            String fileUrl = "/upload/" + fileName;
            return Result.success(fileUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传店铺图片
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/shop")
    public Result<?> uploadShopImage(@RequestParam("file") MultipartFile file) {
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }

            // 检查文件类型（部分客户端 contentType 可能为空）
            String contentType = file.getContentType();
            if (contentType != null && !contentType.startsWith("image/")) {
                return Result.error("请上传图片文件");
            }

            // 生成唯一文件名（小程序端可能无扩展名，需兜底）
            String originalFilename = file.getOriginalFilename();
            String suffix = ".jpg";
            if (originalFilename != null) {
                int dot = originalFilename.lastIndexOf('.');
                if (dot >= 0) {
                    suffix = originalFilename.substring(dot);
                }
            }
            String fileName = UUID.randomUUID().toString() + suffix;

            // 确保上传目录存在
            File uploadDir = new File(SHOP_UPLOAD_PATH);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 保存文件
            File dest = new File(SHOP_UPLOAD_PATH + fileName);
            file.transferTo(dest);

            // 返回文件访问路径
            String fileUrl = "/shop/upload/" + fileName;
            return Result.success(fileUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
