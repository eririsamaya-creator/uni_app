package com.waimai.config;

import com.waimai.entity.Role;
import com.waimai.entity.User;
import com.waimai.repository.RoleRepository;
import com.waimai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.HashSet;
import java.util.Set;

/**
 * 启动时确保角色（含 ADMIN、RIDER）存在，并创建默认系统管理员账号。
 */
@Component
public class RoleAndAdminBootstrap {

    private static final String DEFAULT_ADMIN_USERNAME = "sysadmin";
    private static final String DEFAULT_ADMIN_PASSWORD = "Sysadmin@123";

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    @Transactional
    public void init() {
        ensureRole("BUYER", "买家");
        ensureRole("SELLER", "商家");
        ensureRole("RIDER", "骑手");
        ensureRole("ADMIN", "系统管理员");
        ensureDefaultAdmin();
    }

    private void ensureRole(String name, String description) {
        if (roleRepository.findByName(name) == null) {
            Role r = new Role();
            r.setName(name);
            r.setDescription(description);
            roleRepository.save(r);
        }
    }

    private void ensureDefaultAdmin() {
        if (userRepository.findByUsername(DEFAULT_ADMIN_USERNAME) != null) {
            return;
        }
        Role adminRole = roleRepository.findByName("ADMIN");
        if (adminRole == null) {
            return;
        }
        User u = new User();
        u.setUsername(DEFAULT_ADMIN_USERNAME);
        u.setPassword(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD));
        u.setNickname("系统管理员");
        String adminPhone = "13900000001";
        if (userRepository.findByPhone(adminPhone) != null) {
            adminPhone = "13900000002";
        }
        u.setPhone(adminPhone);
        u.setHometown("北京");
        u.setTastePreference("清淡");
        u.setStatus(1);
        u.setAvatar("/upload/默认.png");
        Role nr = new Role();
        nr.setId(adminRole.getId());
        nr.setName(adminRole.getName());
        nr.setDescription(adminRole.getDescription());
        Set<Role> roles = new HashSet<>();
        roles.add(nr);
        u.setRoles(roles);
        userRepository.save(u);
    }
}
