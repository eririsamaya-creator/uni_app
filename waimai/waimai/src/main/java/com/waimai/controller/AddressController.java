package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.Address;
import com.waimai.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址控制器类
 */
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 添加地址
     * @param address 地址信息
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addAddress(@RequestBody Address address) {
        try {
            Address addedAddress = addressService.addAddress(address);
            return Result.success(addedAddress);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新地址
     * @param address 地址信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateAddress(@RequestBody Address address) {
        try {
            Address updatedAddress = addressService.updateAddress(address);
            return Result.success(updatedAddress);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteAddress(@PathVariable Long id, @RequestParam Long userId) {
        try {
            boolean result = addressService.deleteAddress(id, userId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取地址详情
     * @param id 地址ID
     * @param userId 用户ID
     * @return 地址信息
     */
    @GetMapping("/get/{id}")
    public Result<?> getAddressById(@PathVariable Long id, @RequestParam Long userId) {
        try {
            Address address = addressService.getAddressById(id, userId);
            if (address == null) {
                return Result.error("地址不存在");
            }
            return Result.success(address);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    @GetMapping("/list/{userId}")
    public Result<?> getAddressByUserId(@PathVariable Long userId) {
        try {
            List<Address> addresses = addressService.getAddressByUserId(userId);
            return Result.success(addresses);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的启用地址列表
     * @param userId 用户ID
     * @return 启用的地址列表
     */
    @GetMapping("/list/{userId}/enabled")
    public Result<?> getEnabledAddressByUserId(@PathVariable Long userId) {
        try {
            List<Address> addresses = addressService.getAddressByUserIdAndStatus(userId, 1);
            return Result.success(addresses);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户的默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    @GetMapping("/default/{userId}")
    public Result<?> getDefaultAddress(@PathVariable Long userId) {
        try {
            Address address = addressService.getDefaultAddress(userId);
            if (address == null) {
                return Result.error("默认地址不存在");
            }
            return Result.success(address);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 设置默认地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 更新结果
     */
    @PutMapping("/default/{id}")
    public Result<?> setDefaultAddress(@PathVariable Long id, @RequestParam Long userId) {
        try {
            Address updatedAddress = addressService.setDefaultAddress(id, userId);
            return Result.success(updatedAddress);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
