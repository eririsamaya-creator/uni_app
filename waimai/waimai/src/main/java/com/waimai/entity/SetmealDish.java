package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 套餐菜品关联实体类
 */
@Data
@Entity
@Table(name = "setmeal_dish")
public class SetmealDish {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 套餐ID
    @ManyToOne
    @JoinColumn(name = "setmeal_id")
    @JsonIgnore
    private Setmeal setmeal;

    // 菜品ID
    @ManyToOne
    @JoinColumn(name = "dish_id")
    private Dish dish;

    // 菜品名称
    @Column(name = "name", nullable = false)
    private String name;

    // 菜品价格
    @Column(name = "price", nullable = false)
    private Double price;

    // 菜品数量
    @Column(name = "copies", nullable = false)
    private Integer copies;
}
