package com.waimai.config;

import com.waimai.entity.Role;
import com.waimai.entity.User;
import com.waimai.repository.RoleRepository;
import com.waimai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

/**
 * 初始化数据配置类
 */
// @Component
public class InitDataConfig {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 初始化默认数据
     */
    @PostConstruct
    @Transactional
    public void initData() {
        // 初始化角色
        initRoles();
        // 初始化管理员用户
        initAdminUser();
    }

    /**
     * 初始化角色
     */
    private void initRoles() {
        // 检查是否已存在角色
        if (roleRepository.count() == 0) {
            // 创建管理员角色
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("管理员角色");
            roleRepository.save(adminRole);

            // 创建卖家角色
            Role sellerRole = new Role();
            sellerRole.setName("SELLER");
            sellerRole.setDescription("卖家角色");
            roleRepository.save(sellerRole);

            // 创建用户角色
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("普通用户角色");
            roleRepository.save(userRole);
        }
    }

    /**
     * 初始化管理员用户
     */
    private void initAdminUser() {
        // 检查是否已存在管理员用户
        if (userRepository.findByUsername("admin") == null) {
            // 创建管理员用户
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setNickname("管理员");
            adminUser.setStatus(1);

            // 分配角色
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName("ADMIN");
            if (adminRole != null) {
                // 创建一个新的 Role 对象，避免加载关联的 users 集合
                Role newAdminRole = new Role();
                newAdminRole.setId(adminRole.getId());
                newAdminRole.setName(adminRole.getName());
                newAdminRole.setDescription(adminRole.getDescription());
                roles.add(newAdminRole);
            }
            adminUser.setRoles(roles);

            userRepository.save(adminUser);
        }
    }
}
