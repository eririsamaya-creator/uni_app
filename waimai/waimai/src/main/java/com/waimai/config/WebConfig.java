package com.waimai.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 配置静态资源映射等
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，允许访问上传的文件
        registry.addResourceHandler("/api/upload/**")
                .addResourceLocations("file:E:/waimai/waimai/src/main/resources/static/uploads/");
        // 同时支持不带/api前缀的访问
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:E:/waimai/waimai/src/main/resources/static/uploads/");
    }
}
