package com.waimai.dto;

import lombok.Data;

/**
 * 购物车 DTO
 */
@Data
public class ShoppingCartDTO {

    private Long id;

    private Long userId;

    private Long dishId;

    private Long setmealId;

    private String name;

    private String image;

    private Double price;

    private Integer number;

    private Long shopId;
}
