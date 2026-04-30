package com.waimai.service;

import com.waimai.entity.User;
import com.waimai.entity.Role;
import com.waimai.entity.ShopSetting;
import com.waimai.repository.ShopSettingRepository;
import com.waimai.repository.UserRepository;
import com.waimai.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务类
 */
@Service
public class UserService {

    /** 黄冈师范学院主校区矩形范围（gcj02），与前端 utils/campus.js 一致 */
    private static final double CAMPUS_MIN_LAT = 30.432;
    private static final double CAMPUS_MAX_LAT = 30.47;
    private static final double CAMPUS_MIN_LNG = 114.895;
    private static final double CAMPUS_MAX_LNG = 114.945;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ShopSettingRepository shopSettingRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * 用户注册
     * @param user 用户信息
     * @param roleName 角色名称
     * @return 注册成功的用户
     */
    @Transactional
    public User register(User user, String roleName) {
        return register(user, roleName, null, null, null);
    }

    /**
     * 注册；商家需传店铺经纬度与逆地理地址，且坐标须位于黄冈师范学院校园范围内，并创建待审核店铺。
     */
    @Transactional
    public User register(User user, String roleName, Double shopLat, Double shopLng, String shopAddress) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.findByPhone(user.getPhone()) != null) {
            throw new RuntimeException("手机号已存在");
        }
        if (user.getPhone() == null || !user.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new RuntimeException("请输入正确的11位手机号");
        }
        if ("BUYER".equalsIgnoreCase(roleName)) {
            if (user.getHometown() == null || user.getHometown().trim().isEmpty()) {
                throw new RuntimeException("请填写来自省份");
            }
            if (!isValidProvince(user.getHometown())) {
                throw new RuntimeException("请选择有效的国内省份");
            }
            String tp = user.getTastePreference();
            if (tp == null || tp.isBlank()) {
                throw new RuntimeException("请选择口味偏好");
            }
        } else {
            if (user.getHometown() == null || user.getHometown().trim().isEmpty()) {
                user.setHometown("湖北");
            }
            if (user.getTastePreference() == null || user.getTastePreference().isBlank()) {
                user.setTastePreference("无");
            }
        }
        if ("SELLER".equalsIgnoreCase(roleName)) {
            if (shopLat == null || shopLng == null) {
                throw new RuntimeException("商家注册需完成店铺定位（经纬度）");
            }
            if (!isInsideHuanggangNormalUniversityCampus(shopLat, shopLng)) {
                throw new RuntimeException("商家店铺位置须位于黄冈师范学院校园范围内");
            }
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        boolean pendingStaff = "SELLER".equalsIgnoreCase(roleName) || "RIDER".equalsIgnoreCase(roleName);
        user.setStatus(pendingStaff ? 0 : 1);
        if ("RIDER".equalsIgnoreCase(roleName)) {
            user.setRiderAuditStatus(0);
        } else {
            user.setRiderAuditStatus(null);
        }
        if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
            user.setAvatar("/upload/默认.png");
        }

        Role role = roleRepository.findByName(roleName);
        if (role == null) {
            throw new RuntimeException("角色不存在: " + roleName);
        }
        Role newRole = new Role();
        newRole.setId(role.getId());
        newRole.setName(role.getName());
        newRole.setDescription(role.getDescription());
        Set<Role> roles = new HashSet<>();
        roles.add(newRole);
        user.setRoles(roles);

        User saved = userRepository.save(user);

        if ("SELLER".equalsIgnoreCase(roleName)) {
            ShopSetting shop = new ShopSetting();
            shop.setSellerId(saved.getId());
            String shopName = saved.getNickname() != null && !saved.getNickname().isBlank()
                    ? saved.getNickname() + "的店铺"
                    : saved.getUsername() + "的店铺";
            shop.setName(shopName);
            shop.setDescription("");
            shop.setStatus(1);
            shop.setAuditStatus(0);
            shop.setLatitude(shopLat);
            shop.setLongitude(shopLng);
            shop.setGeoAddress(shopAddress != null ? shopAddress : "");
            java.util.Date now = new java.util.Date();
            shop.setCreateTime(now);
            shop.setUpdateTime(now);
            shop.setCreateUser(saved.getId());
            shop.setUpdateUser(saved.getId());
            shopSettingRepository.save(shop);
        }

        return saved;
    }

    /**
     * 登录或对外展示用：同一用户多角色时按权限优先级取一个，避免 SQL 返回顺序导致管理员/骑手被误判为买家。
     */
    private static String resolvePrimaryRole(Collection<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return "BUYER";
        }
        Set<String> names = roles.stream()
                .map(Role::getName)
                .filter(Objects::nonNull)
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
        if (names.contains("ADMIN")) {
            return "ADMIN";
        }
        if (names.contains("RIDER")) {
            return "RIDER";
        }
        if (names.contains("SELLER")) {
            return "SELLER";
        }
        if (names.contains("BUYER")) {
            return "BUYER";
        }
        return roles.stream().map(Role::getName).filter(Objects::nonNull).findFirst().orElse("BUYER");
    }

    public boolean userHasRole(Long userId, String roleName) {
        if (userId == null || roleName == null) {
            return false;
        }
        List<Role> list = userRepository.findRolesByUserId(userId);
        if (list == null || list.isEmpty()) {
            return false;
        }
        String target = roleName.toUpperCase();
        return list.stream().anyMatch(r -> r.getName() != null && target.equals(r.getName().toUpperCase()));
    }

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户
     */
    public User login(String username, String password) {
        try {
            System.out.println("=====================================");
            System.out.println("登录尝试开始: 用户名 = " + username);
            
            // 1. 先查询用户，不加载角色信息，避免 ConcurrentModificationException
            System.out.println("1. 查询用户信息...");
            User user = userRepository.findByUsername(username);
            System.out.println("JPA查询结果: " + (user != null ? user.getUsername() : "null"));
            
            if (user == null) {
                System.out.println("用户名不存在: " + username);
                throw new RuntimeException("用户名不存在");
            }
            
            System.out.println("找到用户: " + user.getUsername() + ", 状态: " + user.getStatus());
            System.out.println("用户密码哈希: " + user.getPassword());
            System.out.println("输入密码: " + password);

            // 2. 验证密码
            System.out.println("2. 验证密码...");
            boolean passwordMatch = passwordEncoder.matches(password, user.getPassword());
            System.out.println("密码验证结果: " + passwordMatch);
            
            if (!passwordMatch) {
                System.out.println("密码错误");
                throw new RuntimeException("密码错误");
            }
            System.out.println("密码验证成功");

            // 3. 先取角色列表（用于主角色解析与商家审核判断）
            List<Role> roles = userRepository.findRolesByUserId(user.getId());
            String primaryRole = resolvePrimaryRole(roles);

            // 4. 仅当以「商家」作为主登录身份时，校验店铺审核（避免同时挂骑手+商家时骑手端被误判）
            System.out.println("3. 检查用户状态与商家审核...");
            if ("SELLER".equals(primaryRole)) {
                ShopSetting shop = shopSettingRepository.findBySellerId(user.getId());
                int audit = shop != null && shop.getAuditStatus() != null ? shop.getAuditStatus() : 0;
                if (audit == 2) {
                    throw new RuntimeException("店铺审核未通过，请联系管理员");
                }
                if (audit != 1) {
                    throw new RuntimeException("店铺正在审核中，管理员审核通过后方可登录");
                }
            }
            if ("RIDER".equals(primaryRole)) {
                Integer ras = user.getRiderAuditStatus();
                if (ras != null && ras == 2) {
                    throw new RuntimeException("骑手审核未通过，请联系管理员");
                }
                if (ras != null && ras == 0) {
                    throw new RuntimeException("骑手资料正在审核中，管理员通过后方可登录");
                }
            }
            if (user.getStatus() != null && user.getStatus() == 0) {
                System.out.println("用户已被禁用");
                throw new RuntimeException("用户已被禁用");
            }
            System.out.println("用户状态正常");

            // 5. 创建一个新的用户对象，只包含必要的信息，避免序列化问题
            System.out.println("4. 创建登录用户对象...");
            User loginUser = new User();
            loginUser.setId(user.getId());
            loginUser.setUsername(user.getUsername());
            loginUser.setNickname(user.getNickname());
            // 设置头像，如果为null则使用默认头像
            loginUser.setAvatar(user.getAvatar() != null ? user.getAvatar() : "/upload/默认.png");

            loginUser.setPhone(user.getPhone());
            loginUser.setAddress(user.getAddress());
            loginUser.setHometown(user.getHometown());
            loginUser.setTastePreference(user.getTastePreference());
            loginUser.setStatus(user.getStatus());
            
            System.out.println("5. 用户角色信息...");
            String userRole = primaryRole;
            if (roles != null) {
                for (Role role : roles) {
                    System.out.println("用户角色: " + role.getName());
                }
            }
            System.out.println("最终角色(优先级解析): " + userRole);
            
            // 添加一个role字段，供前端使用
            try {
                // 使用反射添加role字段
                java.lang.reflect.Field roleField = User.class.getDeclaredField("role");
                roleField.setAccessible(true);
                roleField.set(loginUser, userRole);
            } catch (Exception e) {
                // 如果反射失败，使用Map包装返回
                System.out.println("添加role字段失败，将使用Map包装返回");
                java.util.Map<String, Object> userMap = new java.util.HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("username", user.getUsername());
                userMap.put("nickname", user.getNickname());
                userMap.put("avatar", loginUser.getAvatar());
                userMap.put("phone", user.getPhone());
                userMap.put("address", user.getAddress());
                userMap.put("hometown", user.getHometown());
                userMap.put("tastePreference", user.getTastePreference());
                userMap.put("status", user.getStatus());
                userMap.put("role", userRole);
                // 创建一个final变量来存储userRole的值
                final String finalUserRole = userRole;
                return (User) java.lang.reflect.Proxy.newProxyInstance(
                    User.class.getClassLoader(),
                    new Class[]{User.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("getRole")) {
                            return finalUserRole;
                        }
                        return method.invoke(loginUser, args);
                    }
                );
            }

            System.out.println("登录成功: " + user.getUsername());
            System.out.println("=====================================");
            return loginUser;
        } catch (Exception e) {
            // 记录异常信息
            System.err.println("=====================================");
            System.err.println("登录失败: " + e.getMessage());
            e.printStackTrace();
            System.err.println("=====================================");
            // 确保有错误消息
            if (e.getMessage() == null) {
                throw new RuntimeException("登录失败，请稍后重试");
            }
            throw e;
        }
    }

    /**
     * 根据ID获取用户
     * @param id 用户ID
     * @return 用户对象
     */
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 更新后的用户
     */
    @Transactional
    public User updateUser(User user) {
        User existingUser = userRepository.findById(user.getId()).orElse(null);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 更新用户信息
        existingUser.setNickname(user.getNickname());
        existingUser.setAvatar(user.getAvatar());
        existingUser.setPhone(user.getPhone());
        existingUser.setAddress(user.getAddress());
        existingUser.setHometown(user.getHometown());
        existingUser.setTastePreference(user.getTastePreference());

        return userRepository.save(existingUser);
    }

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否修改成功
     */
    @Transactional
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }

        // 设置新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return true;
    }

    /**
     * 禁用/启用用户
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     * @return 是否操作成功
     */
    @Transactional
    public boolean updateStatus(Long userId, Integer status) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setStatus(status);
        userRepository.save(user);

        return true;
    }
    
    /**
     * 测试方法：验证密码哈希值
     */
    public void testPassword() {
        // 测试admin123是否匹配数据库中的哈希值
        String password = "admin123";
        String hash = "$2a$10$z53o6vTq3uB6m0eW8gW3k.SqL7yJ2kQ9r0z3e9v9c0W5r6t7y8u9i";
        
        boolean matches = passwordEncoder.matches(password, hash);
        System.out.println("Password matches: " + matches);
        
        // 生成新的哈希值用于测试
        String newHash = passwordEncoder.encode(password);
        System.out.println("New hash: " + newHash);
        System.out.println("New hash matches: " + passwordEncoder.matches(password, newHash));
    }
    
    /**
     * 测试方法：直接测试登录功能
     */
    public void testLogin() {
        try {
            System.out.println("测试admin用户登录...");
            User user = login("admin", "admin123");
            System.out.println("登录成功！用户信息: " + user.getUsername());
        } catch (Exception e) {
            System.out.println("登录失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 重置admin用户密码为admin123
     */
    public void resetAdminPassword() {
        try {
            System.out.println("重置admin用户密码...");
            User user = userRepository.findByUsername("admin");
            if (user != null) {
                String newPassword = passwordEncoder.encode("admin123");
                user.setPassword(newPassword);
                userRepository.save(user);
                System.out.println("admin用户密码重置成功，新密码哈希值: " + newPassword);
            } else {
                System.out.println("admin用户不存在");
            }
        } catch (Exception e) {
            System.out.println("重置admin用户密码失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 更新用户名
     * @param userId 用户ID
     * @param username 新用户名
     */
    @Transactional
    public void updateUsername(Long userId, String username) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查用户名是否已存在
        User existingUser = userRepository.findByUsername(username);
        if (existingUser != null && !existingUser.getId().equals(userId)) {
            throw new RuntimeException("用户名已存在");
        }
        
        user.setUsername(username);
        userRepository.save(user);
    }
    
    /**
     * 更新手机号
     * @param userId 用户ID
     * @param phone 新手机号
     */
    @Transactional
    public void updatePhone(Long userId, String phone) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证手机号格式
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            throw new RuntimeException("请输入正确的11位手机号");
        }
        
        // 检查手机号是否已存在
        User existingUser = userRepository.findByPhone(phone);
        if (existingUser != null && !existingUser.getId().equals(userId)) {
            throw new RuntimeException("手机号已存在");
        }
        
        user.setPhone(phone);
        userRepository.save(user);
    }
    
    /**
     * 更新密码
     * @param userId 用户ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     */
    @Transactional
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        
        // 设置新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    /**
     * 更新头像
     * @param userId 用户ID
     * @param avatar 头像路径
     */
    @Transactional
    public void updateAvatar(Long userId, String avatar) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setAvatar(avatar);
        userRepository.save(user);
    }
    
    /**
     * 验证省份是否为有效的国内省份
     * @param province 省份名称
     * @return 是否有效
     */
    private static boolean isInsideHuanggangNormalUniversityCampus(double lat, double lng) {
        return lat >= CAMPUS_MIN_LAT && lat <= CAMPUS_MAX_LAT
                && lng >= CAMPUS_MIN_LNG && lng <= CAMPUS_MAX_LNG;
    }

    private boolean isValidProvince(String province) {
        if (province == null || province.trim().isEmpty()) {
            return false;
        }
        String[] validProvinces = {
            "北京", "天津", "河北", "山西", "内蒙古",
            "辽宁", "吉林", "黑龙江", "上海", "江苏",
            "浙江", "安徽", "福建", "江西", "山东",
            "河南", "湖北", "湖南", "广东", "广西",
            "海南", "重庆", "四川", "贵州", "云南",
            "西藏", "陕西", "甘肃", "青海", "宁夏",
            "新疆", "香港", "澳门", "台湾"
        };
        for (String validProvince : validProvinces) {
            if (validProvince.equals(province.trim())) {
                return true;
            }
        }
        return false;
    }
}
