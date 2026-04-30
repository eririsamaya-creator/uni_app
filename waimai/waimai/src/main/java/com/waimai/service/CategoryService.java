package com.waimai.service;

import com.waimai.entity.Category;
import com.waimai.repository.CategoryRepository;
import com.waimai.repository.DishRepository;
import com.waimai.repository.SetmealRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 分类服务类
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private SetmealRepository setmealRepository;

    @Autowired
    private CacheService cacheService;

    @Autowired
    @Lazy
    private SellerAuditService sellerAuditService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 添加分类
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @return 添加的分类
     */
    @Transactional
    public Category addCategory(Category category, Long operatorId) {
        // 检查分类名称是否已存在
        if (categoryRepository.findByNameAndSellerId(category.getName(), category.getSellerId()) != null) {
            throw new RuntimeException("分类名称已存在");
        }

        // 设置默认状态
        category.setStatus(1);
        category.setReviewStatus(0);

        // 设置创建和更新信息
        Date now = new Date();
        category.setCreateTime(now);
        category.setUpdateTime(now);
        category.setCreateUser(operatorId);
        category.setUpdateUser(operatorId);

        // 保存分类
        return categoryRepository.save(category);
    }

    /**
     * 更新分类信息
     * @param category 分类信息
     * @param operatorId 操作人ID
     * @return 更新后的分类
     */
    @Transactional
    public Category updateCategory(Category category, Long operatorId) {
        Category existingCategory = categoryRepository.findById(category.getId()).orElse(null);
        if (existingCategory == null) {
            throw new RuntimeException("分类不存在");
        }

        if (!existingCategory.getName().equals(category.getName())) {
            if (categoryRepository.findByNameAndSellerId(category.getName(), category.getSellerId()) != null) {
                throw new RuntimeException("分类名称已存在");
            }
        }

        if (existingCategory.getReviewStatus() != null && existingCategory.getReviewStatus() == 1) {
            try {
                sellerAuditService.enqueueCategoryUpdate(existingCategory.getSellerId(), existingCategory.getId(), category, operatorId);
            } catch (Exception e) {
                throw new RuntimeException("提交审核失败：" + e.getMessage());
            }
            throw new RuntimeException("修改已提交平台审核。请到商家后台「审核详情」查看进度。");
        }

        return persistCategoryUpdate(existingCategory, category, operatorId, 0);
    }

    @Transactional
    public void applyQueuedCategoryUpdate(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        @SuppressWarnings("unchecked")
        Map<String, Object> c = (Map<String, Object>) root.get("category");
        Long categoryId = ((Number) c.get("id")).longValue();
        Category existing = categoryRepository.findById(categoryId).orElseThrow(() -> new RuntimeException("分类不存在"));
        Category incoming = new Category();
        incoming.setId(categoryId);
        incoming.setName((String) c.get("name"));
        incoming.setType(((Number) c.get("type")).intValue());
        incoming.setSort(((Number) c.get("sort")).intValue());
        incoming.setStatus(((Number) c.get("status")).intValue());
        incoming.setSellerId(existing.getSellerId());
        persistCategoryUpdate(existing, incoming, adminUserId, 1);
    }

    private Category persistCategoryUpdate(Category existingCategory, Category category, Long operatorId, int reviewAfter) {
        Long categoryId = existingCategory.getId();
        existingCategory.setName(category.getName());
        existingCategory.setType(category.getType());
        existingCategory.setSort(category.getSort());
        existingCategory.setStatus(category.getStatus());
        existingCategory.setReviewStatus(reviewAfter);
        existingCategory.setUpdateTime(new Date());
        existingCategory.setUpdateUser(operatorId);
        Category updatedCategory = categoryRepository.save(existingCategory);
        try {
            cacheService.clearDishCache("category_" + categoryId);
            cacheService.clearDishCache("category_" + categoryId + "_status_0");
            cacheService.clearDishCache("category_" + categoryId + "_status_1");
            cacheService.clearDishCache("all_dishes_seller_" + existingCategory.getSellerId());
            cacheService.clearSetmealCache("category_" + categoryId);
            cacheService.clearSetmealCache("category_" + categoryId + "_status_0");
            cacheService.clearSetmealCache("category_" + categoryId + "_status_1");
            cacheService.clearSetmealCache("all_setmeals_seller_" + existingCategory.getSellerId());
        } catch (Exception e) {
            System.err.println("清除缓存失败：" + e.getMessage());
        }
        return updatedCategory;
    }

    @Transactional
    public void applyQueuedCategoryReorder(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        Long sellerId = ((Number) root.get("sellerId")).longValue();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) root.get("items");
        for (Map<String, Object> item : items) {
            Long id = ((Number) item.get("id")).longValue();
            Integer sort = ((Number) item.get("sort")).intValue();
            Category category = categoryRepository.findById(id).orElse(null);
            if (category == null || !category.getSellerId().equals(sellerId)) {
                continue;
            }
            category.setSort(sort);
            category.setUpdateTime(new Date());
            category.setUpdateUser(adminUserId);
            categoryRepository.save(category);
        }
        try {
            cacheService.clearDishCache();
            cacheService.clearSetmealCache();
        } catch (Exception ignored) {
        }
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }

        // 删除分类
        categoryRepository.delete(category);
        return true;
    }

    /**
     * 根据ID获取分类
     * @param id 分类ID
     * @return 分类对象
     */
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    /**
     * 根据类型获取分类列表
     * @param type 分类类型：1-菜品分类，2-套餐分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    public List<Category> getCategoryByType(Integer type, Long sellerId) {
        return categoryRepository.findByTypeAndSellerIdOrderBySortAsc(type, sellerId);
    }

    /**
     * 根据类型和状态获取分类列表
     * @param type 分类类型
     * @param status 状态：0-禁用，1-启用
     * @param sellerId 商家ID
     * @return 分类列表
     */
    public List<Category> getCategoryByTypeAndStatus(Integer type, Integer status, Long sellerId) {
        return categoryRepository.findByTypeAndStatusAndSellerIdOrderBySortAsc(type, status, sellerId);
    }

    /**
     * 获取所有分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    public List<Category> getAllCategories(Long sellerId) {
        return categoryRepository.findBySellerIdOrderBySortAsc(sellerId);
    }

    /**
     * 商家选分类用：仅已通过平台审核且启用的分类
     */
    public List<Category> getApprovedCategories(Integer type, Integer status, Long sellerId) {
        return categoryRepository.findByTypeAndSellerIdAndStatusAndReviewStatusOrderBySortAsc(
                type, sellerId, status, 1);
    }

    /**
     * 更新分类状态
     * @param id 分类 ID
     * @param status 状态：0-禁用，1-启用
     * @param operatorId 操作人 ID
     * @param sellerId 商家 ID
     * @return 是否操作成功
     */
    @Transactional
    public boolean updateCategoryStatus(Long id, Integer status, Long operatorId, Long sellerId) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null || !category.getSellerId().equals(sellerId)) {
            throw new RuntimeException("分类不存在");
        }

        Integer oldStatus = category.getStatus();

        if (category.getReviewStatus() != null && category.getReviewStatus() == 1) {
            Category snapshot = new Category();
            snapshot.setId(category.getId());
            snapshot.setName(category.getName());
            snapshot.setType(category.getType());
            snapshot.setSort(category.getSort());
            snapshot.setStatus(status);
            snapshot.setSellerId(sellerId);
            try {
                sellerAuditService.enqueueCategoryUpdate(sellerId, category.getId(), snapshot, operatorId);
            } catch (Exception e) {
                throw new RuntimeException("提交审核失败：" + e.getMessage());
            }
            throw new RuntimeException("分类状态修改已提交平台审核。请到商家后台「审核详情」查看进度。");
        }

        category.setStatus(status);
        category.setReviewStatus(0);
        category.setUpdateTime(new Date());
        category.setUpdateUser(operatorId);

        categoryRepository.save(category);

        // 清除相关的菜品和套餐缓存
        try {
            cacheService.clearDishCache("category_" + id);
            cacheService.clearDishCache("category_" + id + "_status_" + oldStatus);
            cacheService.clearDishCache("category_" + id + "_status_" + status);
            cacheService.clearDishCache("all_dishes_seller_" + sellerId);
            
            cacheService.clearSetmealCache("category_" + id);
            cacheService.clearSetmealCache("category_" + id + "_status_" + oldStatus);
            cacheService.clearSetmealCache("category_" + id + "_status_" + status);
            cacheService.clearSetmealCache("all_setmeals_seller_" + sellerId);
        } catch (Exception e) {
            System.err.println("清除缓存失败：" + e.getMessage());
        }

        return true;
    }

    /**
     * 保存分类排序
     * @param categoryList 分类列表
     * @return 是否保存成功
     */
    @Transactional
    public boolean saveCategorySort(List<Map<String, Object>> categoryList) {
        for (Map<String, Object> item : categoryList) {
            Long id = Long.valueOf(item.get("id").toString());
            Integer sort = Integer.valueOf(item.get("sort").toString());
            Category category = categoryRepository.findById(id).orElse(null);
            if (category != null) {
                category.setSort(sort);
                if (category.getReviewStatus() == null || category.getReviewStatus() != 1) {
                    category.setReviewStatus(0);
                }
                category.setUpdateTime(new Date());
                categoryRepository.save(category);
            }
        }
        return true;
    }
}
