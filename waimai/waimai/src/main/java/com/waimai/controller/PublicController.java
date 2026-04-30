package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.dto.DishDTO;
import com.waimai.dto.SetmealDTO;
import com.waimai.entity.Setmeal;
import com.waimai.service.DishService;
import com.waimai.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公开接口控制器类
 */
@RestController
@RequestMapping("/api")
public class PublicController {

    @Autowired
    private DishService dishService;

    @Autowired
    private SetmealService setmealService;

    /**
     * 获取菜品详情（公开接口）
     * @param id 菜品 ID
     * @param sellerId 商家 ID
     * @return 菜品详情
     */
    @GetMapping("/dish/get/{id}")
    public Result<?> getDishById(@PathVariable Long id, @RequestParam(required = false) Long sellerId) {
        try {
            DishDTO dishDTO = dishService.getDishDTOById(id, sellerId);
            if (dishDTO == null) {
                return Result.error("菜品不存在");
            }
            return Result.success(dishDTO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取套餐详情（公开接口）
     * @param id 套餐 ID
     * @param sellerId 商家 ID
     * @return 套餐详情
     */
    @GetMapping("/setmeal/get/{id}")
    public Result<?> getSetmealById(@PathVariable Long id, @RequestParam Long sellerId) {
        try {
            System.out.println("获取套餐详情：id=" + id + ", sellerId=" + sellerId);
            SetmealDTO setmealDTO = setmealService.getSetmealDTOById(id, sellerId);
            if (setmealDTO == null) {
                System.out.println("套餐不存在或 sellerId 不匹配");
                return Result.error("套餐不存在");
            }
            System.out.println("套餐详情：" + setmealDTO.getName());
            return Result.success(setmealDTO);
        } catch (Exception e) {
            System.err.println("获取套餐详情失败：" + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取在售菜品列表（公开接口）
     * @param sellerId 商家 ID
     * @return 在售菜品列表
     */
    @GetMapping("/dish/onsale")
    public Result<?> getOnSaleDishes(@RequestParam Long sellerId) {
        try {
            List<DishDTO> dishes = dishService.getOnSaleDishes(sellerId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取在售套餐列表（公开接口）
     * @param sellerId 商家 ID
     * @return 在售套餐列表
     */
    @GetMapping("/setmeal/onsale")
    public Result<?> getOnSaleSetmeals(@RequestParam Long sellerId) {
        try {
            List<Setmeal> setmeals = setmealService.getOnSaleSetmeals(sellerId);
            return Result.success(setmeals);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
