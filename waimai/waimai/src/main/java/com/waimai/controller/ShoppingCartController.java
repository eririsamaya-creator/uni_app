package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.dto.ShoppingCartDTO;
import com.waimai.entity.ShoppingCart;
import com.waimai.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/shoppingCart")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    /**
     * 添加购物车
     * @param shoppingCartDTO 购物车 DTO
     * @return 结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody ShoppingCartDTO shoppingCartDTO) {
        try {
            ShoppingCart shoppingCart = shoppingCartService.addItem(shoppingCartDTO);
            return Result.success(shoppingCart);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新购物车数量
     * @param params 参数 (userId, dishId/setmealId, shopId, number)
     * @return 结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Map<String, Object> params) {
        try {
            Long userId = Long.parseLong(params.get("userId").toString());
            Long dishId = params.get("dishId") != null ? Long.parseLong(params.get("dishId").toString()) : null;
            Long setmealId = params.get("setmealId") != null ? Long.parseLong(params.get("setmealId").toString()) : null;
            Long shopId = Long.parseLong(params.get("shopId").toString());
            Integer number = Integer.parseInt(params.get("number").toString());

            ShoppingCart shoppingCart = shoppingCartService.updateItem(userId, dishId, setmealId, shopId, number);
            if (shoppingCart != null) {
                return Result.success(shoppingCart);
            } else {
                return Result.error("购物车商品不存在");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询购物车列表
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     * @return 购物车列表
     */
    @GetMapping("/list")
    public Result<?> list(@RequestParam Long userId, @RequestParam Long shopId) {
        try {
            List<ShoppingCart> shoppingCartList = shoppingCartService.getListByUserIdAndShopId(userId, shopId);
            return Result.success(shoppingCartList);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 清空购物车
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     * @return 结果
     */
    @DeleteMapping("/clean")
    public Result<?> clean(@RequestParam Long userId, @RequestParam Long shopId) {
        try {
            shoppingCartService.deleteByUserIdAndShopId(userId, shopId);
            return Result.success("清空购物车成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除购物车商品
     * @param ids 购物车 ID 列表
     * @return 结果
     */
    @DeleteMapping("/batch")
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        try {
            shoppingCartService.deleteByIds(ids);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除单个购物车商品
     * @param id 购物车 ID
     * @return 结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            shoppingCartService.deleteByIds(List.of(id));
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
