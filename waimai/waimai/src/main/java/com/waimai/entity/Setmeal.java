package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Date;
import java.util.List;

/**
 * 套餐实体类
 */
@Data
@Entity
@Table(name = "setmeal")
public class Setmeal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 套餐名称
    @Column(name = "name", nullable = false)
    private String name;

    // 套餐价格
    @Column(name = "price", nullable = false)
    private Double price;

    // 套餐描述
    @Column(name = "description")
    private String description;

    // 套餐图片
    @Column(name = "image")
    private String image;

    // 套餐状态：0-停售，1-起售
    @Column(name = "status", columnDefinition = "int default 1")
    private Integer status;

    /** 套餐分类（可选；业务上可不选分类） */
    @ManyToOne(optional = true)
    @JoinColumn(name = "category_id", nullable = true)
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

    // 套餐包含的菜品
    @OneToMany(mappedBy = "setmeal", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<SetmealDish> setmealDishes;

    // 商家ID
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** 平台商品审核：0-待审，1-已通过，2-已拒绝 */
    /** 平台审核：0-审核中，1-已通过（买家可见），2-未通过 */
    @Column(name = "review_status", columnDefinition = "int default 1")
    private Integer reviewStatus;

    @Column(name = "audit_reject_reason", length = 500)
    private String auditRejectReason;
}
