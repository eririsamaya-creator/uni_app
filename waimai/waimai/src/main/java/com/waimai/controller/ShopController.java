package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.ShopSetting;
import com.waimai.service.ShopSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 店铺控制器类
 */
@RestController
@RequestMapping("/shop")
public class ShopController {

    @Autowired
    private ShopSettingService shopSettingService;

    /**
     * 获取所有店铺列表
     * @return 店铺列表
     */
    @GetMapping("/list")
    public Result<?> getAllShops() {
        try {
            List<ShopSetting> shops = shopSettingService.findApprovedForBuyers();
            return Result.success(shops);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取店铺详情
     * @param id 店铺ID
     * @return 店铺详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> getShopDetail(@PathVariable Long id) {
        try {
            ShopSetting shop = shopSettingService.getShopSettingById(id);
            return Result.success(shop);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按商家用户 ID 查询店铺（地图/取餐点等）
     */
    @GetMapping("/by-seller/{sellerId}")
    public Result<?> getShopBySellerId(@PathVariable Long sellerId) {
        try {
            ShopSetting shop = shopSettingService.getShopSetting(sellerId);
            return Result.success(shop);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
