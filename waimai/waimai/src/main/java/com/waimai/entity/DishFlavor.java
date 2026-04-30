package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * 菜品口味实体类
 */
@Data
@Entity
@Table(name = "dish_flavor")
public class DishFlavor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 菜品ID
    @ManyToOne
    @JoinColumn(name = "dish_id")
    @JsonIgnore
    private Dish dish;

    // 口味名称
    @Column(name = "name", nullable = false)
    private String name;

    // 口味选项
    @Column(name = "value", nullable = false)
    private String value;
}
