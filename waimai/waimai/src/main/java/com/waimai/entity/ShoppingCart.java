package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Date;

/**
 * 购物车实体类
 */
@Data
@Entity
@Table(name = "shopping_cart")
public class ShoppingCart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "dish_id")
    private Long dishId;

    @Column(name = "setmeal_id")
    private Long setmealId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "image", length = 255)
    private String image;

    @Column(name = "price", nullable = false)
    private Double price;

    @Column(name = "number", nullable = false)
    private Integer number = 1;

    @Column(name = "shop_id", nullable = false)
    private Long shopId;

    @Column(name = "create_time")
    private Date createTime;

    @Column(name = "update_time")
    private Date updateTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dish_id", insertable = false, updatable = false)
    @JsonIgnore
    private Dish dish;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setmeal_id", insertable = false, updatable = false)
    @JsonIgnore
    private Setmeal setmeal;
}
