package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

/**
 * 分类实体类
 */
@Data
@Entity
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 分类名称
    @Column(name = "name", nullable = false)
    private String name;

    // 分类类型：1-菜品分类，2-套餐分类
    @Column(name = "type", nullable = false)
    private Integer type;

    // 排序
    @Column(name = "sort", nullable = false)
    private Integer sort;

    // 状态：0-禁用，1-启用
    @Column(name = "status", columnDefinition = "int default 1")
    private Integer status;

    // 创建时间
    @Column(name = "create_time")
    private Date createTime;

    // 更新时间
    @Column(name = "update_time")
    private Date updateTime;

    // 创建人
    @Column(name = "create_user")
    private Long createUser;

    // 更新人
    @Column(name = "update_user")
    private Long updateUser;

    // 商家ID
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** 平台审核：0-审核中，1-已通过（买家可见/可挂菜品），2-未通过 */
    @Column(name = "review_status", columnDefinition = "int default 1")
    private Integer reviewStatus;

    @Column(name = "audit_reject_reason", length = 500)
    private String auditRejectReason;
}
