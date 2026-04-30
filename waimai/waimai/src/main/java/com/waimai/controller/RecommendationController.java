package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.Dish;
import com.waimai.entity.User;
import com.waimai.service.RecommendationService;
import com.waimai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 推荐控制器类
 */
@RestController
@RequestMapping("/recommend")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private UserService userService;

    /**
     * 根据用户 ID 推荐菜品
     * @param userId 用户 ID
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    @GetMapping("/user/{userId}")
    public Result<?> recommendDishesByUserId(@PathVariable Long userId, @RequestParam(defaultValue = "10") int limit) {
        try {
            // 获取用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 推荐菜品（带 sellerId）
            List<Map<String, Object>> recommendedDishes = recommendationService.recommendDishesWithSellerId(user, limit);
            return Result.success(recommendedDishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据用户信息推荐菜品
     * @param user 用户信息
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    @PostMapping("/dishes")
    public Result<?> recommendDishes(@RequestBody User user, @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Dish> recommendedDishes = recommendationService.recommendDishes(user, limit);
            return Result.success(recommendedDishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据分类推荐菜品
     * @param categoryId 分类ID
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    @GetMapping("/category/{categoryId}")
    public Result<?> recommendDishesByCategory(@PathVariable Long categoryId, @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Dish> recommendedDishes = recommendationService.recommendDishesByCategory(categoryId, limit);
            return Result.success(recommendedDishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取热门菜品推荐
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    @GetMapping("/popular")
    public Result<?> getPopularDishes(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Dish> popularDishes = recommendationService.recommendPopularDishes(limit);
            return Result.success(popularDishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
