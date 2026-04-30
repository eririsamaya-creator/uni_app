package com.waimai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 文件上传配置类
 */
@Configuration
public class UploadConfig implements WebMvcConfigurer {

    @Value("${waimai.upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
        // 同时支持旧的/uploads路径，确保兼容性
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
        // 配置店铺图片访问路径
        registry.addResourceHandler("/shop/upload/**")
                .addResourceLocations("file:E:/waimai/waimai/uploads/shop/");
    }
}