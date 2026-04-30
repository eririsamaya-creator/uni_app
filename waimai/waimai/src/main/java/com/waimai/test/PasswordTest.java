package com.waimai.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 测试admin123是否匹配数据库中的哈希值
        String password = "admin123";
        String hash = "$2a$10$z53o6vTq3uB6m0eW8gW3k.SqL7yJ2kQ9r0z3e9v9c0W5r6t7y8u9i";
        
        boolean matches = encoder.matches(password, hash);
        System.out.println("Password matches: " + matches);
        
        // 生成新的哈希值用于测试
        String newHash = encoder.encode(password);
        System.out.println("New hash: " + newHash);
        System.out.println("New hash matches: " + encoder.matches(password, newHash));
    }
}