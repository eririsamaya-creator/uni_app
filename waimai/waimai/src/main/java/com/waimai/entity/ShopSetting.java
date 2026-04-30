package com.waimai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 店铺设置实体类
 */
@Data
@Entity
@Table(name = "shop_setting")
public class ShopSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 店铺名称
     */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /**
     * 店铺图片
     */
    @Column(name = "image")
    private String image;

    /**
     * 店铺描述
     */
    @Column(name = "description")
    private String description;

    /**
     * 状态
     */
    @Column(name = "status", columnDefinition = "int default 1")
    private Integer status;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    private Date updateTime;

    /**
     * 创建用户
     */
    @Column(name = "create_user")
    private Long createUser;

    /**
     * 更新用户
     */
    @Column(name = "update_user")
    private Long updateUser;
    
    /**
     * 商家用户ID
     */
    @Column(name = "seller_id")
    private Long sellerId;

    /** 店铺经度（高德坐标） */
    @Column(name = "longitude")
    private Double longitude;

    /** 店铺纬度 */
    @Column(name = "latitude")
    private Double latitude;

    /** 店铺地址描述（定位/地图） */
    @Column(name = "geo_address", length = 500)
    private String geoAddress;

    /** 取餐点/食堂精确位置（骑手取餐用，可与 geo_address 区分） */
    @Column(name = "canteen_address", length = 500)
    private String canteenAddress;

    /**
     * 平台审核：0-待审核，1-已通过，2-已拒绝
     */
    @Column(name = "audit_status", columnDefinition = "int default 0")
    private Integer auditStatus;

    @Column(name = "audit_reject_reason", length = 500)
    private String auditRejectReason;
}
