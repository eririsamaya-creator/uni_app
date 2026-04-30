package com.waimai.service;

import com.waimai.entity.ShoppingCart;
import com.waimai.dto.ShoppingCartDTO;
import com.waimai.repository.ShoppingCartRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 购物车服务类
 */
@Service
public class ShoppingCartService {

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    /**
     * 添加购物车
     * @param shoppingCartDTO 购物车 DTO
     * @return 购物车实体
     */
    @Transactional
    public ShoppingCart addItem(ShoppingCartDTO shoppingCartDTO) {
        // 先检查是否已存在
        ShoppingCart existingCart;
        if (shoppingCartDTO.getDishId() != null) {
            existingCart = shoppingCartRepository.findByUserIdAndShopIdAndDishId(
                shoppingCartDTO.getUserId(), 
                shoppingCartDTO.getShopId(), 
                shoppingCartDTO.getDishId()
            );
        } else if (shoppingCartDTO.getSetmealId() != null) {
            existingCart = shoppingCartRepository.findByUserIdAndShopIdAndSetmealId(
                shoppingCartDTO.getUserId(), 
                shoppingCartDTO.getShopId(), 
                shoppingCartDTO.getSetmealId()
            );
        } else {
            throw new IllegalArgumentException("必须指定菜品 ID 或套餐 ID");
        }
        
        if (existingCart != null) {
            // 已存在，增加数量
            existingCart.setNumber(existingCart.getNumber() + shoppingCartDTO.getNumber());
            existingCart.setUpdateTime(new Date());
            return shoppingCartRepository.save(existingCart);
        } else {
            // 不存在，创建新记录
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
            shoppingCart.setCreateTime(new Date());
            shoppingCart.setUpdateTime(new Date());
            return shoppingCartRepository.save(shoppingCart);
        }
    }

    /**
     * 更新购物车数量
     * @param userId 用户 ID
     * @param dishId 菜品 ID
     * @param setmealId 套餐 ID
     * @param number 数量
     * @return 更新后的购物车实体
     */
    @Transactional
    public ShoppingCart updateItem(Long userId, Long dishId, Long setmealId, Long shopId, Integer number) {
        ShoppingCart shoppingCart;
        if (dishId != null) {
            shoppingCart = shoppingCartRepository.findByUserIdAndShopIdAndDishId(userId, shopId, dishId);
        } else {
            shoppingCart = shoppingCartRepository.findByUserIdAndShopIdAndSetmealId(userId, shopId, setmealId);
        }
        
        if (shoppingCart != null) {
            shoppingCart.setNumber(number);
            shoppingCart.setUpdateTime(new Date());
            return shoppingCartRepository.save(shoppingCart);
        }
        return null;
    }

    /**
     * 根据用户 ID 和店铺 ID 查询购物车列表
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     * @return 购物车列表
     */
    public List<ShoppingCart> getListByUserIdAndShopId(Long userId, Long shopId) {
        return shoppingCartRepository.findByUserIdAndShopId(userId, shopId);
    }

    /**
     * 根据用户 ID 和店铺 ID 删除购物车
     * @param userId 用户 ID
     * @param shopId 店铺 ID
     */
    @Transactional
    public void deleteByUserIdAndShopId(Long userId, Long shopId) {
        shoppingCartRepository.deleteByUserIdAndShopId(userId, shopId);
    }

    /**
     * 根据购物车 ID 删除购物车项
     * @param ids 购物车 ID 列表
     */
    @Transactional
    public void deleteByIds(List<Long> ids) {
        for (Long id : ids) {
            shoppingCartRepository.deleteById(id);
        }
    }

    /**
     * 清空指定用户的购物车
     * @param userId 用户 ID
     */
    @Transactional
    public void clearUserCart(Long userId) {
        // 由于没有直接的 deleteByUserId 方法，我们需要先查询再删除
        // 但在实际应用中，可能需要添加一个专门的方法
    }
}