package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;

/**
 * 订单详情实体类
 */
@Data
@Entity
@Table(name = "order_detail")
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 订单 ID
    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonBackReference
    private Order order;

    // 菜品 ID
    @ManyToOne
    @JoinColumn(name = "dish_id")
    private Dish dish;

    // 套餐ID
    @ManyToOne
    @JoinColumn(name = "setmeal_id")
    private Setmeal setmeal;

    // 菜品名称
    @Column(name = "name", nullable = false)
    private String name;

    // 数量
    @Column(name = "number", nullable = false)
    private Integer number;

    // 单价
    @Column(name = "price", nullable = false)
    private Double price;

    // 菜品图片
    @Column(name = "image")
    private String image;
}
