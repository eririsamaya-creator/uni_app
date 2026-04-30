package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Set;

/**
 * 用户实体类
 */
@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 用户名
    @Column(name = "username", unique = true, nullable = false)
    private String username;

    // 密码
    @Column(name = "password", nullable = false)
    private String password;

    // 昵称
    @Column(name = "nickname")
    private String nickname;

    // 头像
    @Column(name = "avatar")
    private String avatar;

    // 手机号
    @Column(name = "phone")
    private String phone;

    // 地址
    @Column(name = "address")
    private String address;

    // 来自哪里
    @Column(name = "hometown")
    private String hometown;

    // 口味喜好
    @Column(name = "taste_preference")
    private String tastePreference;

    // 状态：0-禁用，1-启用
    @Column(name = "status", columnDefinition = "int default 1")
    private Integer status;

    /**
     * 骑手入驻审核：0-待审，1-通过，2-拒绝；非骑手或未启用该流程时为 null（视为已通过）。
     */
    @Column(name = "rider_audit_status", nullable = true)
    private Integer riderAuditStatus;

    /** 骑手最近一次上报位置（纬度） */
    @Column(name = "rider_lat")
    private Double riderLat;

    /** 骑手最近一次上报位置（经度） */
    @Column(name = "rider_lng")
    private Double riderLng;

    @Column(name = "rider_loc_time")
    private java.util.Date riderLocTime;

    // 创建时间
    @Column(name = "create_time")
    private java.util.Date createTime;

    // 更新时间
    @Column(name = "update_time")
    private java.util.Date updateTime;

    // 角色（用于前端显示）
    @Transient
    private String role;

    // 用户角色关系
    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles;
}
