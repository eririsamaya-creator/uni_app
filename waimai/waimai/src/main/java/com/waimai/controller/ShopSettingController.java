package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.constant.AuditConstants;
import com.waimai.entity.ShopSetting;
import com.waimai.service.ShopSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺设置控制器
 */
@RestController
@RequestMapping("/admin/shop")
public class ShopSettingController {

    @Autowired
    private ShopSettingService shopSettingService;

    /**
     * 获取店铺设置
     * @param sellerId 商家用户ID
     * @return 店铺设置
     */
    @GetMapping("/info")
    public Result<?> getShopInfo(@RequestParam Long sellerId) {
        ShopSetting shopSetting = shopSettingService.getShopSetting(sellerId);
        if (shopSetting == null) {
            return Result.error("店铺设置不存在");
        }
        return Result.success(shopSetting);
    }

    /**
     * 更新店铺设置
     * @param shopSetting 店铺设置
     * @return 更新结果
     */
    @PostMapping("/update")
    public Result<?> updateShopSetting(@RequestBody ShopSetting shopSetting) {
        try {
            // 确保sellerId不为空
            if (shopSetting.getSellerId() == null) {
                return Result.error("商家用户ID不能为空");
            }
            ShopSetting updatedSetting = shopSettingService.updateShopSetting(shopSetting);
            return Result.success(updatedSetting);
        } catch (Exception e) {
            if (AuditConstants.PENDING_SHOP_UPDATE_MESSAGE.equals(e.getMessage())) {
                return Result.success(null, e.getMessage());
            }
            e.printStackTrace();
            return Result.error("更新店铺设置失败: " + e.getMessage());
        }
    }
}
