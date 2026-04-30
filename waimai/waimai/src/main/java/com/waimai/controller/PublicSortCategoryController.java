package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.SortCategory;
import com.waimai.service.SortCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公开排序分类控制器
 */
@RestController
@RequestMapping("/sortCategory")
public class PublicSortCategoryController {

    @Autowired
    private SortCategoryService sortCategoryService;

    /**
     * 获取排序分类列表
     * @param sellerId 商家ID
     * @return 分类列表
     */
    @GetMapping("/list")
    public Result<?> getSortCategories(@RequestParam Long sellerId) {
        try {
            List<SortCategory> categories = sortCategoryService.getApprovedCategories(sellerId);
            return Result.success(categories);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}