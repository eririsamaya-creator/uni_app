package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.Category;
import com.waimai.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分类控制器类
 */
@RestController
@RequestMapping("/admin/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 添加分类
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addCategory(@RequestBody Category category, @RequestParam Long operatorId, @RequestParam Long sellerId) {
        try {
            category.setSellerId(sellerId);
            Category addedCategory = categoryService.addCategory(category, operatorId);
            return Result.success(addedCategory);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新分类信息
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateCategory(@RequestBody Category category, @RequestParam Long operatorId, @RequestParam Long sellerId) {
        try {
            category.setSellerId(sellerId);
            Category updatedCategory = categoryService.updateCategory(category, operatorId);
            return Result.success(updatedCategory);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        try {
            boolean result = categoryService.deleteCategory(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取分类详情
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/get/{id}")
    public Result<?> getCategoryById(@PathVariable Long id) {
        try {
            Category category = categoryService.getCategoryById(id);
            if (category == null) {
                return Result.error("分类不存在");
            }
            return Result.success(category);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据类型获取分类列表
     * @param type 分类类型：1-菜品分类，2-套餐分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    @GetMapping("/list/{type}")
    public Result<?> getCategoryByType(@PathVariable Integer type, @RequestParam Long sellerId) {
        try {
            List<Category> categories = categoryService.getCategoryByType(type, sellerId);
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据类型和状态获取分类列表
     * @param type 分类类型
     * @param status 状态：0-禁用，1-启用
     * @param sellerId 商家ID
     * @return 分类列表
     */
    @GetMapping("/list")
    public Result<?> getCategoryByTypeAndStatus(@RequestParam Integer type, @RequestParam Integer status, @RequestParam Long sellerId) {
        try {
            List<Category> categories = categoryService.getCategoryByTypeAndStatus(type, status, sellerId);
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    @GetMapping("/all")
    public Result<?> getAllCategories(@RequestParam Long sellerId) {
        try {
            List<Category> categories = categoryService.getAllCategories(sellerId);
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 已通过审核的分类（用于新建/编辑菜品、套餐时选择）
     */
    @GetMapping("/approved")
    public Result<?> getApprovedCategories(@RequestParam Integer type,
                                           @RequestParam(defaultValue = "1") Integer status,
                                           @RequestParam Long sellerId) {
        try {
            List<Category> categories = categoryService.getApprovedCategories(type, status, sellerId);
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新分类状态
     * @param id 分类ID
     * @param status 状态：0-禁用，1-启用
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/status/{id}")
    public Result<?> updateCategoryStatus(@PathVariable Long id, 
                                         @RequestParam Integer status, 
                                         @RequestParam Long operatorId, 
                                         @RequestParam Long sellerId) {
        try {
            boolean result = categoryService.updateCategoryStatus(id, status, operatorId, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存分类排序
     * @param categoryList 分类列表
     * @return 保存结果
     */
    @PutMapping("/sort")
    public Result<?> saveCategorySort(@RequestBody List<Map<String, Object>> categoryList) {
        try {
            boolean result = categoryService.saveCategorySort(categoryList);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
