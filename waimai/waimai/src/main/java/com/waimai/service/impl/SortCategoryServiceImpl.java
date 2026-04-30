package com.waimai.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.waimai.constant.AuditConstants;
import com.waimai.entity.SortCategory;
import com.waimai.repository.SortCategoryRepository;
import com.waimai.service.SellerAuditService;
import com.waimai.service.SortCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 商品排序分类服务实现
 */
@Service
public class SortCategoryServiceImpl implements SortCategoryService {

    @Autowired
    private SortCategoryRepository sortCategoryRepository;

    @Autowired
    @Lazy
    private SellerAuditService sellerAuditService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public List<SortCategory> getAllCategories(Long sellerId) {
        return sortCategoryRepository.findBySellerIdOrderBySortAsc(sellerId);
    }

    @Override
    public List<SortCategory> getApprovedCategories(Long sellerId) {
        return sortCategoryRepository.findBySellerIdAndReviewStatusOrderBySortAsc(sellerId, 1);
    }

    @Override
    @Transactional
    public SortCategory addCategory(SortCategory category, Long operatorId, Long sellerId) {
        // 设置创建和更新信息
        Date now = new Date();
        category.setCreateTime(now);
        category.setUpdateTime(now);
        category.setCreateUser(operatorId);
        category.setUpdateUser(operatorId);
        category.setSellerId(sellerId);
        category.setReviewStatus(0);

        // 保存分类
        return sortCategoryRepository.save(category);
    }

    @Override
    @Transactional
    public SortCategory updateCategory(SortCategory category, Long operatorId, Long sellerId) {
        SortCategory existingCategory = sortCategoryRepository.findById(category.getId()).orElse(null);
        if (existingCategory == null || !existingCategory.getSellerId().equals(sellerId)) {
            throw new RuntimeException("分类不存在");
        }
        if (existingCategory.getReviewStatus() != null && existingCategory.getReviewStatus() == 1) {
            try {
                sellerAuditService.enqueueSortCategoryUpdate(sellerId, existingCategory.getId(), category, operatorId);
            } catch (Exception e) {
                throw new RuntimeException("提交审核失败：" + e.getMessage());
            }
            throw new RuntimeException(AuditConstants.PENDING_ENTITY_UPDATE_MESSAGE);
        }
        existingCategory.setName(category.getName());
        existingCategory.setSort(category.getSort());
        existingCategory.setReviewStatus(0);
        existingCategory.setUpdateTime(new Date());
        existingCategory.setUpdateUser(operatorId);
        return sortCategoryRepository.save(existingCategory);
    }

    @Transactional
    public void applyQueuedSortCategoryUpdate(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        @SuppressWarnings("unchecked")
        Map<String, Object> c = (Map<String, Object>) root.get("sortCategory");
        Long id = ((Number) c.get("id")).longValue();
        SortCategory existing = sortCategoryRepository.findById(id).orElseThrow(() -> new RuntimeException("分类不存在"));
        existing.setName((String) c.get("name"));
        existing.setSort(((Number) c.get("sort")).intValue());
        existing.setReviewStatus(1);
        existing.setUpdateTime(new Date());
        existing.setUpdateUser(adminUserId);
        sortCategoryRepository.save(existing);
    }

    @Transactional
    public void applyQueuedSortCategoryReorder(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        Long sellerId = ((Number) root.get("sellerId")).longValue();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) root.get("items");
        for (Map<String, Object> item : items) {
            Long id = ((Number) item.get("id")).longValue();
            Integer sort = ((Number) item.get("sort")).intValue();
            SortCategory sc = sortCategoryRepository.findById(id).orElse(null);
            if (sc == null || !sc.getSellerId().equals(sellerId)) {
                continue;
            }
            sc.setSort(sort);
            sc.setUpdateTime(new Date());
            sc.setUpdateUser(adminUserId);
            sortCategoryRepository.save(sc);
        }
    }

    @Override
    @Transactional
    public boolean deleteCategory(Long id, Long sellerId) {
        // 检查分类是否存在且属于当前商家
        SortCategory category = sortCategoryRepository.findById(id).orElse(null);
        if (category == null || !category.getSellerId().equals(sellerId)) {
            throw new RuntimeException("分类不存在");
        }
        
        // 删除分类
        sortCategoryRepository.delete(category);
        return true;
    }

    @Override
    @Transactional
    public boolean saveCategorySort(List<SortCategory> categoryList, Long sellerId) {
        for (int i = 0; i < categoryList.size(); i++) {
            SortCategory incoming = categoryList.get(i);
            SortCategory persisted = sortCategoryRepository.findById(incoming.getId())
                    .orElseThrow(() -> new RuntimeException("分类不存在"));
            if (!persisted.getSellerId().equals(sellerId)) {
                throw new RuntimeException("分类不存在");
            }
            persisted.setSort(i);
            if (persisted.getReviewStatus() == null || persisted.getReviewStatus() != 1) {
                persisted.setReviewStatus(0);
            }
            persisted.setUpdateTime(new Date());
            sortCategoryRepository.save(persisted);
        }
        return true;
    }
}