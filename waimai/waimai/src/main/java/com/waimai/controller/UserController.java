package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.User;
import com.waimai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器类
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            // 创建用户对象
            User user = new User();
            user.setUsername(registerRequest.getUsername());
            user.setPassword(registerRequest.getPassword());
            user.setPhone(registerRequest.getPhone());
            user.setAvatar(registerRequest.getAvatar());
            user.setTastePreference(registerRequest.getTastePreference());
            user.setHometown(registerRequest.getHometown());
            
            String roleName = registerRequest.getRole() != null ? registerRequest.getRole() : "BUYER";
            if ("USER".equalsIgnoreCase(roleName)) {
                roleName = "BUYER";
            }

            User registeredUser = userService.register(
                    user,
                    roleName,
                    registerRequest.getShopLatitude(),
                    registerRequest.getShopLongitude(),
                    registerRequest.getShopAddress()
            );
            return Result.success(registeredUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 注册请求类
     */
    static class RegisterRequest {
        private String username;
        private String password;
        private String phone;
        private String role;
        private String avatar;
        private String tastePreference;
        private String hometown;
        /** 商家店铺纬度（高德） */
        private Double shopLatitude;
        /** 商家店铺经度 */
        private Double shopLongitude;
        /** 商家店铺地址描述 */
        private String shopAddress;

        public Double getShopLatitude() {
            return shopLatitude;
        }

        public void setShopLatitude(Double shopLatitude) {
            this.shopLatitude = shopLatitude;
        }

        public Double getShopLongitude() {
            return shopLongitude;
        }

        public void setShopLongitude(Double shopLongitude) {
            this.shopLongitude = shopLongitude;
        }

        public String getShopAddress() {
            return shopAddress;
        }

        public void setShopAddress(String shopAddress) {
            this.shopAddress = shopAddress;
        }

        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
        
        public String getPhone() {
            return phone;
        }
        
        public void setPhone(String phone) {
            this.phone = phone;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
        
        public String getAvatar() {
            return avatar;
        }
        
        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }
        
        public String getTastePreference() {
            return tastePreference;
        }
        
        public void setTastePreference(String tastePreference) {
            this.tastePreference = tastePreference;
        }
        
        public String getHometown() {
            return hometown;
        }
        
        public void setHometown(String hometown) {
            this.hometown = hometown;
        }
    }

    /**
     * 用户登录
     * @param loginRequest 登录请求信息
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            User user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 登录请求类
     */
    static class LoginRequest {
        private String username;
        private String password;
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }

    /**
     * 获取当前用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestParam Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateUser(@RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(user);
            return Result.success(updatedUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    @PostMapping("/changePassword")
    public Result<?> changePassword(@RequestParam Long userId, 
                                   @RequestParam String oldPassword, 
                                   @RequestParam String newPassword) {
        try {
            boolean result = userService.changePassword(userId, oldPassword, newPassword);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 退出登录
     * @return 退出结果
     */
    @PostMapping("/logout")
    public Result<?> logout() {
        // 这里可以添加清理token等操作
        return Result.success("退出成功");
    }
    
    /**
     * 测试密码哈希值
     * @return 测试结果
     */
    @GetMapping("/test-password")
    public Result<?> testPassword() {
        try {
            userService.testPassword();
            return Result.success("测试完成，请查看控制台输出");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 测试登录功能
     * @return 测试结果
     */
    @GetMapping("/test-login")
    public Result<?> testLogin() {
        try {
            userService.testLogin();
            return Result.success("测试完成，请查看控制台输出");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 重置admin用户密码
     * @return 重置结果
     */
    @GetMapping("/reset-admin-password")
    public Result<?> resetAdminPassword() {
        try {
            userService.resetAdminPassword();
            return Result.success("重置完成，请查看控制台输出");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户名
     * @param userId 用户ID
     * @param username 新用户名
     * @return 更新结果
     */
    @PostMapping("/update/username")
    public Result<?> updateUsername(@RequestParam Long userId, @RequestParam String username) {
        try {
            userService.updateUsername(userId, username);
            return Result.success("用户名更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新手机号
     * @param userId 用户ID
     * @param phone 新手机号
     * @return 更新结果
     */
    @PostMapping("/update/phone")
    public Result<?> updatePhone(@RequestParam Long userId, @RequestParam String phone) {
        try {
            userService.updatePhone(userId, phone);
            return Result.success("手机号更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新密码
     * @param userId 用户ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     * @return 更新结果
     */
    @PostMapping("/update/password")
    public Result<?> updatePassword(@RequestParam Long userId, @RequestParam String oldPassword, @RequestParam String newPassword) {
        try {
            userService.updatePassword(userId, oldPassword, newPassword);
            return Result.success("密码更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新头像
     * @param userId 用户ID
     * @param avatar 头像路径
     * @return 更新结果
     */
    @PostMapping("/update/avatar")
    public Result<?> updateAvatar(@RequestParam Long userId, @RequestParam String avatar) {
        try {
            userService.updateAvatar(userId, avatar);
            return Result.success("头像更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
