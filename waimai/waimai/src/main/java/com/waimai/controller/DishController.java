package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.constant.AuditConstants;
import com.waimai.dto.DishDTO;
import com.waimai.dto.DishRequest;
import com.waimai.entity.Dish;
import com.waimai.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 菜品控制器类
 */
@RestController
@RequestMapping("/admin/dish")
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 添加菜品
     * @param request 请求体
     * @param sellerId 商家ID
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addDish(@RequestBody DishRequest request, @RequestParam Long sellerId) {
        try {
            Dish dish = request.getDish();
            dish.setSellerId(sellerId);
            Dish addedDish = dishService.addDish(dish, request.getFlavors(), request.getOperatorId());
            return Result.success(addedDish);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新菜品
     * @param request 请求体
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateDish(@RequestBody DishRequest request, @RequestParam Long sellerId) {
        try {
            Dish dish = request.getDish();
            dish.setSellerId(sellerId);
            Dish updatedDish = dishService.updateDish(dish, request.getFlavors(), request.getOperatorId());
            return Result.success(updatedDish);
        } catch (Exception e) {
            if (AuditConstants.PENDING_ENTITY_UPDATE_MESSAGE.equals(e.getMessage())) {
                return Result.success(null, e.getMessage());
            }
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除菜品
     * @param id 菜品ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteDish(@PathVariable Long id) {
        try {
            boolean result = dishService.deleteDish(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除菜品
     * @param ids 菜品ID列表
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    public Result<?> batchDeleteDish(@RequestParam List<Long> ids, @RequestParam Long sellerId) {
        try {
            boolean result = dishService.batchDeleteDish(ids, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取菜品详情
     * @param id 菜品ID
     * @param sellerId 商家ID
     * @return 菜品信息
     */
    @GetMapping("/get/{id}")
    public Result<?> getDishById(@PathVariable Long id, @RequestParam Long sellerId) {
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
     * 根据分类获取菜品列表
     * @param categoryId 分类ID
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    @GetMapping("/list/{categoryId}")
    public Result<?> getDishByCategoryId(@PathVariable Long categoryId, @RequestParam Long sellerId) {
        try {
            List<Dish> dishes = dishService.getDishByCategoryId(categoryId, sellerId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据分类和状态获取菜品列表
     * @param categoryId 分类ID
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    @GetMapping("/list")
    public Result<?> getDishByCategoryIdAndStatus(@RequestParam Long categoryId, @RequestParam Integer status, @RequestParam Long sellerId) {
        try {
            List<Dish> dishes = dishService.getDishByCategoryIdAndStatus(categoryId, status, sellerId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据状态获取菜品列表
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    @GetMapping("/status/{status}")
    public Result<?> getDishByStatus(@PathVariable Integer status, @RequestParam Long sellerId) {
        try {
            List<Dish> dishes = dishService.getDishByStatus(status, sellerId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索菜品
     * @param name 菜品名称
     * @param sellerId 商家ID
     * @return 搜索结果
     */
    @GetMapping("/search")
    public Result<?> searchDishByName(@RequestParam String name, @RequestParam Long sellerId) {
        try {
            List<Dish> dishes = dishService.searchDishByName(name, sellerId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新菜品状态
     * @param id 菜品ID
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/status/{id}")
    public Result<?> updateDishStatus(@PathVariable Long id, 
                                    @RequestParam Integer status, 
                                    @RequestParam Long operatorId, 
                                    @RequestParam Long sellerId) {
        try {
            boolean result = dishService.updateDishStatus(id, status, operatorId, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量更新菜品状态
     * @param ids 菜品ID列表
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/batchStatus")
    public Result<?> batchUpdateDishStatus(@RequestParam List<Long> ids, 
                                         @RequestParam Integer status, 
                                         @RequestParam Long operatorId, 
                                         @RequestParam Long sellerId) {
        try {
            boolean result = dishService.batchUpdateDishStatus(ids, status, operatorId, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传菜品图片
     * @param file 图片文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String imagePath = dishService.uploadImage(file);
            return Result.success(imagePath);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有菜品列表
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    @GetMapping("/all")
    public Result<?> getAllDishes(@RequestParam Long sellerId) {
        try {
            List<DishDTO> dishes = dishService.getAllDishes(sellerId);
            return Result.success(dishes);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存菜品排序
     * @param dishList 菜品列表
     * @param sellerId 商家ID
     * @return 保存结果
     */
    @PutMapping("/sort")
    public Result<?> saveDishSort(@RequestBody List<Map<String, Object>> dishList, @RequestParam Long sellerId) {
        try {
            boolean result = dishService.saveDishSort(dishList, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
