package com.waimai.service;

import com.waimai.entity.SortCategory;
import java.util.List;

/**
 * 商品排序分类服务
 */
public interface SortCategoryService {
    /**
     * 获取所有分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    List<SortCategory> getAllCategories(Long sellerId);

    /** 顾客端：仅已通过审核的排序分类 */
    List<SortCategory> getApprovedCategories(Long sellerId);

    /**
     * 添加分类
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 添加的分类
     */
    SortCategory addCategory(SortCategory category, Long operatorId, Long sellerId);

    /**
     * 更新分类
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新后的分类
     */
    SortCategory updateCategory(SortCategory category, Long operatorId, Long sellerId);

    /**
     * 删除分类
     * @param id 分类ID
     * @param sellerId 商家ID
     * @return 是否删除成功
     */
    boolean deleteCategory(Long id, Long sellerId);

    /**
     * 保存分类排序
     * @param categoryList 分类列表
     * @param sellerId 商家ID
     * @return 是否保存成功
     */
    boolean saveCategorySort(List<SortCategory> categoryList, Long sellerId);
}