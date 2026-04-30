package com.waimai.repository;

import com.waimai.entity.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 购物车数据访问接口
 */
@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {

    /**
     * 根据用户 ID 和店铺 ID 查询购物车列表
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     * @return 购物车列表
     */
    List<ShoppingCart> findByUserIdAndShopId(Long userId, Long shopId);

    /**
     * 根据用户 ID、店铺 ID 和菜品 ID 查询购物车
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     * @param dishId 菜品 ID
     * @return 购物车
     */
    ShoppingCart findByUserIdAndShopIdAndDishId(Long userId, Long shopId, Long dishId);

    /**
     * 根据用户 ID、店铺 ID 和套餐 ID 查询购物车
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     * @param setmealId 套餐 ID
     * @return 购物车
     */
    ShoppingCart findByUserIdAndShopIdAndSetmealId(Long userId, Long shopId, Long setmealId);

    /**
     * 根据用户 ID 和店铺 ID 删除购物车
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     */
    void deleteByUserIdAndShopId(Long userId, Long shopId);

    /**
     * 根据用户 ID 和菜品 ID 删除购物车
     * @param userId 用户 ID
     * @param dishId 菜品 ID
     */
    void deleteByUserIdAndDishId(Long userId, Long dishId);

    /**
     * 根据用户 ID 和套餐 ID 删除购物车
     * @param userId 用户 ID
     * @param setmealId 套餐 ID
     */
    void deleteByUserIdAndSetmealId(Long userId, Long setmealId);
}
