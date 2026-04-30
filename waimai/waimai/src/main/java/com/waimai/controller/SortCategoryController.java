package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.constant.AuditConstants;
import com.waimai.entity.SortCategory;
import com.waimai.service.SortCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品排序分类控制器
 */
@RestController
@RequestMapping("/admin/sort/category")
public class SortCategoryController {

    @Autowired
    private SortCategoryService sortCategoryService;

    /**
     * 获取所有分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    @GetMapping("/all")
    public Result<?> getAllCategories(@RequestParam Long sellerId) {
        try {
            List<SortCategory> categories = sortCategoryService.getAllCategories(sellerId);
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 添加分类
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addCategory(@RequestBody SortCategory category, @RequestParam Long operatorId, @RequestParam Long sellerId) {
        try {
            SortCategory addedCategory = sortCategoryService.addCategory(category, operatorId, sellerId);
            return Result.success(addedCategory);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新分类
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateCategory(@RequestBody SortCategory category, @RequestParam Long operatorId, @RequestParam Long sellerId) {
        try {
            SortCategory updatedCategory = sortCategoryService.updateCategory(category, operatorId, sellerId);
            return Result.success(updatedCategory);
        } catch (Exception e) {
            if (AuditConstants.PENDING_ENTITY_UPDATE_MESSAGE.equals(e.getMessage())) {
                return Result.success(null, e.getMessage());
            }
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @param sellerId 商家ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteCategory(@PathVariable Long id, @RequestParam Long sellerId) {
        try {
            boolean result = sortCategoryService.deleteCategory(id, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存分类排序
     * @param categoryList 分类列表
     * @param sellerId 商家ID
     * @return 保存结果
     */
    @PutMapping("/sort")
    public Result<?> saveCategorySort(@RequestBody List<SortCategory> categoryList, @RequestParam Long sellerId) {
        try {
            boolean result = sortCategoryService.saveCategorySort(categoryList, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}