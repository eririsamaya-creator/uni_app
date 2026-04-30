package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Date;
import java.util.List;

/**
 * 菜品实体类
 */
@Data
@Entity
@Table(name = "dish")
public class Dish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 菜品名称
    @Column(name = "name", nullable = false)
    private String name;

    // 菜品价格
    @Column(name = "price", nullable = false)
    private Double price;

    // 菜品描述
    @Column(name = "description")
    private String description;

    // 菜品图片
    @Column(name = "image")
    private String image;

    // 菜品状态：0-停售，1-起售
    @Column(name = "status", columnDefinition = "int default 1")
    private Integer status;

    // 分类ID
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // 排序
    @Column(name = "sort", nullable = false)
    private Integer sort;

    // 排序分类
    @Column(name = "sort_category")
    private Long sortCategory;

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

    // 菜品口味
    @OneToMany(mappedBy = "dish", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DishFlavor> flavors;

    // 商家ID
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** 平台审核：0-审核中，1-已通过（买家可见），2-未通过 */
    @Column(name = "review_status", columnDefinition = "int default 1")
    private Integer reviewStatus;

    /** 审核拒绝时管理员填写的说明 */
    @Column(name = "audit_reject_reason", length = 500)
    private String auditRejectReason;
}
