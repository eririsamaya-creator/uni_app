package com.waimai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 外卖小程序后端应用主类
 */
@SpringBootApplication
@EnableCaching // 启用缓存
@EnableScheduling // 启用定时任务
public class WaimaiApplication {
    public static void main(String[] args) {
        SpringApplication.run(WaimaiApplication.class, args);
    }
}