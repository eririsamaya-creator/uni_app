package com.waimai.repository;

import com.waimai.entity.User;
import com.waimai.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户Repository接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户对象
     */
    User findByUsername(String username);

    /**
     * 根据手机号查找用户
     * @param phone 手机号
     * @return 用户对象
     */
    User findByPhone(String phone);
    
    /**
     * 根据用户名查找用户，同时加载角色信息
     * @param username 用户名
     * @return 用户对象
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.username = ?1")
    User findByUsernameWithRoles(String username);

    /**
     * 根据用户ID查询角色信息
     * @param userId 用户ID
     * @return 角色列表
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = ?1")
    List<Role> findRolesByUserId(Long userId);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = :id")
    Optional<User> findByIdWithRoles(@Param("id") Long id);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.name = 'RIDER' AND u.riderAuditStatus = 0")
    List<User> findRidersPendingAudit();

}
