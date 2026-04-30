package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;

/**
 * 地址实体类
 */
@Data
@Entity
@Table(name = "address")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 用户ID（冗余字段，@Transient 仅存在于 Java，不映射数据库列）
    // 前端传入 userId 后，由 AddressService 根据此 ID 查询 User 并设置到 user 字段
    @Transient
    private Long userId;

    // 用户ID
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 收件人姓名
    @Column(name = "name", nullable = false)
    private String name;

    // 手机号
    @Column(name = "phone", nullable = false)
    private String phone;

    // 省份
    @Column(name = "province", nullable = false)
    private String province;

    // 城市
    @Column(name = "city", nullable = false)
    private String city;

    // 区县
    @Column(name = "district", nullable = false)
    private String district;

    // 详细地址
    @Column(name = "detail", nullable = false)
    private String detail;

    // 邮编
    @Column(name = "postal_code")
    private String postalCode;

    // 是否默认地址：0-否，1-是
    @Column(name = "is_default", columnDefinition = "int default 0")
    private Integer isDefault;

    // 状态：0-禁用，1-启用
    @Column(name = "status", columnDefinition = "int default 1")
    private Integer status;

    /** 收货点纬度 gcj02（可选，用于骑手端地图） */
    @Column(name = "latitude")
    private Double latitude;

    /** 收货点经度 gcj02（可选） */
    @Column(name = "longitude")
    private Double longitude;
}
