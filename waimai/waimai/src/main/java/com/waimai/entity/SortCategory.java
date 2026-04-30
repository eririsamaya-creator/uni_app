package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

/**
 * 商品排序分类实体类
 */
@Data
@Entity
@Table(name = "sort_category")
public class SortCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 分类名称
    @Column(name = "name", nullable = false)
    private String name;

    // 排序
    @Column(name = "sort", nullable = false)
    private Integer sort;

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

    /** 平台审核：0-审核中，1-已通过（买家端展示），2-未通过 */
    @Column(name = "review_status", columnDefinition = "int default 1")
    private Integer reviewStatus;

    @Column(name = "audit_reject_reason", length = 500)
    private String auditRejectReason;
}