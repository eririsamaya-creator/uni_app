package com.waimai.dto;

import com.waimai.entity.Dish;
import com.waimai.entity.DishFlavor;
import lombok.Data;

import java.util.List;

/**
 * 菜品请求类，用于接收添加和更新菜品的请求参数
 */
@Data
public class DishRequest {
    private Dish dish;
    private List<DishFlavor> flavors;
    private Long operatorId;
}
