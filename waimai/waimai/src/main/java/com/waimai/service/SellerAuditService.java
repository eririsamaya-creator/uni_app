package com.waimai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.waimai.dto.SellerAuditItemVo;
import com.waimai.entity.*;
import com.waimai.repository.SellerAuditItemRepository;
import com.waimai.repository.CategoryRepository;
import com.waimai.repository.DishRepository;
import com.waimai.repository.SetmealRepository;
import com.waimai.repository.SortCategoryRepository;
import com.waimai.service.impl.SortCategoryServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 商家对已上线（已审核通过）内容的修改：先入队，管理员通过后再落库
 */
@Service
public class SellerAuditService {

    public static final String BIZ_DISH_UPDATE = "DISH_UPDATE";
    public static final String BIZ_SETMEAL_UPDATE = "SETMEAL_UPDATE";
    public static final String BIZ_CATEGORY_UPDATE = "CATEGORY_UPDATE";
    public static final String BIZ_SORT_CATEGORY_UPDATE = "SORT_CATEGORY_UPDATE";
    public static final String BIZ_SHOP_UPDATE = "SHOP_UPDATE";
    public static final String BIZ_CATEGORY_REORDER = "CATEGORY_REORDER";
    public static final String BIZ_SORT_CATEGORY_REORDER = "SORT_CATEGORY_REORDER";
    public static final String BIZ_DISH_REORDER = "DISH_REORDER";
    public static final String BIZ_SETMEAL_REORDER = "SETMEAL_REORDER";

    @Autowired
    private SellerAuditItemRepository sellerAuditItemRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    @Lazy
    private DishService dishService;

    @Autowired
    @Lazy
    private SetmealService setmealService;

    @Autowired
    @Lazy
    private CategoryService categoryService;

    @Autowired
    @Lazy
    private SortCategoryServiceImpl sortCategoryServiceImpl;

    @Autowired
    @Lazy
    private ShopSettingService shopSettingService; // @Lazy 避免与 ShopSettingService 循环依赖

    @Autowired
    private SortCategoryRepository sortCategoryRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private SetmealRepository setmealRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private void clearPending(Long sellerId, String bizType, Long refId) {
        sellerAuditItemRepository.deleteBySellerIdAndBizTypeAndRefIdAndStatus(
                sellerId, bizType, refId, SellerAuditItem.STATUS_PENDING);
    }

    private void savePending(Long sellerId, String bizType, Long refId, String json) {
        clearPending(sellerId, bizType, refId);
        SellerAuditItem it = new SellerAuditItem();
        it.setSellerId(sellerId);
        it.setBizType(bizType);
        it.setRefId(refId);
        it.setStatus(SellerAuditItem.STATUS_PENDING);
        it.setPayloadJson(json);
        it.setCreateTime(new Date());
        sellerAuditItemRepository.save(it);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueDishUpdate(Long sellerId, Long dishId, Dish incoming, List<DishFlavor> flavors, Long operatorId) throws Exception {
        Map<String, Object> dishMap = new LinkedHashMap<>();
        dishMap.put("id", dishId);
        dishMap.put("name", incoming.getName());
        dishMap.put("price", incoming.getPrice());
        dishMap.put("description", incoming.getDescription());
        dishMap.put("image", incoming.getImage());
        dishMap.put("categoryId", incoming.getCategory() != null ? incoming.getCategory().getId() : null);
        dishMap.put("sort", incoming.getSort());
        dishMap.put("status", incoming.getStatus());
        dishMap.put("sortCategory", incoming.getSortCategory());
        List<Map<String, String>> fl = new ArrayList<>();
        if (flavors != null) {
            for (DishFlavor f : flavors) {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("name", f.getName());
                m.put("value", f.getValue());
                fl.add(m);
            }
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("dish", dishMap);
        root.put("flavors", fl);
        root.put("operatorId", operatorId);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_DISH_UPDATE, dishId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueSetmealUpdate(Long sellerId, Long setmealId, Setmeal incoming, List<SetmealDish> dishes, Long operatorId) throws Exception {
        Map<String, Object> sm = new LinkedHashMap<>();
        sm.put("id", setmealId);
        sm.put("name", incoming.getName());
        sm.put("price", incoming.getPrice());
        sm.put("description", incoming.getDescription());
        sm.put("image", incoming.getImage());
        sm.put("categoryId", incoming.getCategory() != null ? incoming.getCategory().getId() : null);
        sm.put("sort", incoming.getSort());
        sm.put("status", incoming.getStatus());
        sm.put("sortCategory", incoming.getSortCategory());
        List<Map<String, Object>> lines = new ArrayList<>();
        if (dishes != null) {
            for (SetmealDish sd : dishes) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("dishId", sd.getDish() != null ? sd.getDish().getId() : null);
                m.put("name", sd.getName());
                m.put("price", sd.getPrice());
                m.put("copies", sd.getCopies());
                lines.add(m);
            }
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("setmeal", sm);
        root.put("setmealDishes", lines);
        root.put("operatorId", operatorId);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_SETMEAL_UPDATE, setmealId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueCategoryUpdate(Long sellerId, Long categoryId, Category incoming, Long operatorId) throws Exception {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("id", categoryId);
        c.put("name", incoming.getName());
        c.put("type", incoming.getType());
        c.put("sort", incoming.getSort());
        c.put("status", incoming.getStatus());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("category", c);
        root.put("operatorId", operatorId);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_CATEGORY_UPDATE, categoryId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueSortCategoryUpdate(Long sellerId, Long id, SortCategory incoming, Long operatorId) throws Exception {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("id", id);
        c.put("name", incoming.getName());
        c.put("sort", incoming.getSort());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("sortCategory", c);
        root.put("operatorId", operatorId);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_SORT_CATEGORY_UPDATE, id, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueShopUpdate(Long sellerId, Long shopSettingId, ShopSetting incoming) throws Exception {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", shopSettingId);
        m.put("name", incoming.getName());
        m.put("image", incoming.getImage());
        m.put("description", incoming.getDescription());
        m.put("longitude", incoming.getLongitude());
        m.put("latitude", incoming.getLatitude());
        m.put("geoAddress", incoming.getGeoAddress());
        m.put("canteenAddress", incoming.getCanteenAddress());
        m.put("status", incoming.getStatus());
        m.put("updateUser", incoming.getUpdateUser());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("shop", m);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_SHOP_UPDATE, shopSettingId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueCategoryReorder(Long sellerId, List<Map<String, Object>> categoryList) throws Exception {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("items", categoryList);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_CATEGORY_REORDER, sellerId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueSortCategoryReorder(Long sellerId, List<SortCategory> categoryList) throws Exception {
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < categoryList.size(); i++) {
            SortCategory sc = categoryList.get(i);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", sc.getId());
            m.put("sort", i);
            items.add(m);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("items", items);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_SORT_CATEGORY_REORDER, sellerId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueDishReorder(Long sellerId, List<Map<String, Object>> dishList) throws Exception {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("items", dishList);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_DISH_REORDER, sellerId, objectMapper.writeValueAsString(root));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void enqueueSetmealReorder(Long sellerId, List<Map<String, Object>> setmealList) throws Exception {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("items", setmealList);
        root.put("sellerId", sellerId);
        savePending(sellerId, BIZ_SETMEAL_REORDER, sellerId, objectMapper.writeValueAsString(root));
    }

    public List<SellerAuditItemVo> listForSeller(Long sellerId) {
        List<SellerAuditItem> list = sellerAuditItemRepository.findBySellerIdOrderByCreateTimeDesc(sellerId);
        List<SellerAuditItemVo> out = new ArrayList<>();
        for (SellerAuditItem it : list) {
            out.add(toVo(it));
        }

        // 补充实体审核记录（新建待审/拒绝不经过 seller_audit_item）
        long syntheticId = -1L;
        for (Dish d : dishRepository.findBySellerIdOrderBySortAsc(sellerId)) {
            Integer rs = d.getReviewStatus();
            if (rs == null || rs == 1) continue;
            SellerAuditItemVo v = new SellerAuditItemVo();
            v.setId(syntheticId--);
            v.setSellerId(sellerId);
            v.setBizType("DISH_ENTITY_AUDIT");
            v.setRefId(d.getId());
            v.setStatus(rs == 0 ? SellerAuditItem.STATUS_PENDING : SellerAuditItem.STATUS_REJECTED);
            v.setStatusLabel(rs == 0 ? "处理中" : "未通过");
            v.setRejectReason(rs == 2 ? d.getAuditRejectReason() : null);
            v.setCreateTime(d.getCreateTime());
            v.setResolveTime(d.getUpdateTime());
            v.setSummary("菜品审核 #" + d.getId() + "（" + (d.getName() == null ? "-" : d.getName()) + "）");
            out.add(v);
        }
        for (Setmeal sm : setmealRepository.findBySellerIdOrderBySortAsc(sellerId)) {
            Integer rs = sm.getReviewStatus();
            if (rs == null || rs == 1) continue;
            SellerAuditItemVo v = new SellerAuditItemVo();
            v.setId(syntheticId--);
            v.setSellerId(sellerId);
            v.setBizType("SETMEAL_ENTITY_AUDIT");
            v.setRefId(sm.getId());
            v.setStatus(rs == 0 ? SellerAuditItem.STATUS_PENDING : SellerAuditItem.STATUS_REJECTED);
            v.setStatusLabel(rs == 0 ? "处理中" : "未通过");
            v.setRejectReason(rs == 2 ? sm.getAuditRejectReason() : null);
            v.setCreateTime(sm.getCreateTime());
            v.setResolveTime(sm.getUpdateTime());
            v.setSummary("套餐审核 #" + sm.getId() + "（" + (sm.getName() == null ? "-" : sm.getName()) + "）");
            out.add(v);
        }
        for (Category c : categoryRepository.findBySellerIdOrderBySortAsc(sellerId)) {
            Integer rs = c.getReviewStatus();
            if (rs == null || rs == 1) continue;
            SellerAuditItemVo v = new SellerAuditItemVo();
            v.setId(syntheticId--);
            v.setSellerId(sellerId);
            v.setBizType("CATEGORY_ENTITY_AUDIT");
            v.setRefId(c.getId());
            v.setStatus(rs == 0 ? SellerAuditItem.STATUS_PENDING : SellerAuditItem.STATUS_REJECTED);
            v.setStatusLabel(rs == 0 ? "处理中" : "未通过");
            v.setRejectReason(rs == 2 ? c.getAuditRejectReason() : null);
            v.setCreateTime(c.getCreateTime());
            v.setResolveTime(c.getUpdateTime());
            v.setSummary("分类审核 #" + c.getId() + "（" + (c.getName() == null ? "-" : c.getName()) + "）");
            out.add(v);
        }
        for (SortCategory sc : sortCategoryRepository.findBySellerIdOrderByUpdateTimeDesc(sellerId)) {
            Integer rs = sc.getReviewStatus();
            if (rs == null || rs == 1) {
                continue;
            }
            SellerAuditItemVo v = new SellerAuditItemVo();
            v.setId(syntheticId--);
            v.setSellerId(sellerId);
            v.setBizType("SORT_CATEGORY_NEW");
            v.setRefId(sc.getId());
            v.setStatus(rs == 0 ? SellerAuditItem.STATUS_PENDING : SellerAuditItem.STATUS_REJECTED);
            v.setStatusLabel(rs == 0 ? "处理中" : "未通过");
            v.setRejectReason(rs == 2 ? sc.getAuditRejectReason() : null);
            v.setCreateTime(sc.getCreateTime());
            v.setResolveTime(sc.getUpdateTime());
            v.setSummary("排序分类审核 #" + sc.getId() + "（" + (sc.getName() == null ? "-" : sc.getName()) + "）");
            out.add(v);
        }
        out.sort((a, b) -> {
            Date ta = a.getCreateTime();
            Date tb = b.getCreateTime();
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return tb.compareTo(ta);
        });
        return out;
    }

    public List<SellerAuditItemVo> listPendingForAdmin() {
        List<SellerAuditItem> list = sellerAuditItemRepository.findByStatusOrderByCreateTimeAsc(SellerAuditItem.STATUS_PENDING);
        List<SellerAuditItemVo> out = new ArrayList<>();
        for (SellerAuditItem it : list) {
            out.add(toVo(it));
        }
        return out;
    }

    private SellerAuditItemVo toVo(SellerAuditItem it) {
        SellerAuditItemVo v = new SellerAuditItemVo();
        v.setId(it.getId());
        v.setSellerId(it.getSellerId());
        v.setBizType(it.getBizType());
        v.setRefId(it.getRefId());
        v.setStatus(it.getStatus());
        v.setRejectReason(it.getRejectReason());
        v.setCreateTime(it.getCreateTime());
        v.setResolveTime(it.getResolveTime());
        if (it.getStatus() == SellerAuditItem.STATUS_PENDING) {
            v.setStatusLabel("处理中");
        } else if (it.getStatus() == SellerAuditItem.STATUS_APPROVED) {
            v.setStatusLabel("已通过");
        } else {
            v.setStatusLabel("未通过");
        }
        v.setSummary(bizSummary(it.getBizType(), it.getRefId()));
        return v;
    }

    private String bizSummary(String biz, Long refId) {
        return switch (biz) {
            case BIZ_DISH_UPDATE -> "菜品修改 #" + refId;
            case BIZ_SETMEAL_UPDATE -> "套餐修改 #" + refId;
            case BIZ_CATEGORY_UPDATE -> "分类修改 #" + refId;
            case BIZ_SORT_CATEGORY_UPDATE -> "排序分类修改 #" + refId;
            case BIZ_SHOP_UPDATE -> "店铺设置修改 #" + refId;
            case BIZ_CATEGORY_REORDER -> "分类排序调整";
            case BIZ_SORT_CATEGORY_REORDER -> "商品排序分类顺序调整";
            case BIZ_DISH_REORDER -> "菜品排序/排序分类调整";
            case BIZ_SETMEAL_REORDER -> "套餐排序/排序分类调整";
            default -> biz;
        };
    }

    @Transactional
    public void approve(Long itemId, Long adminUserId) throws Exception {
        SellerAuditItem it = sellerAuditItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        if (it.getStatus() != SellerAuditItem.STATUS_PENDING) {
            throw new RuntimeException("该申请已处理");
        }
        switch (it.getBizType()) {
            case BIZ_DISH_UPDATE -> dishService.applyQueuedDishUpdate(it.getPayloadJson(), adminUserId);
            case BIZ_SETMEAL_UPDATE -> setmealService.applyQueuedSetmealUpdate(it.getPayloadJson(), adminUserId);
            case BIZ_CATEGORY_UPDATE -> categoryService.applyQueuedCategoryUpdate(it.getPayloadJson(), adminUserId);
            case BIZ_SORT_CATEGORY_UPDATE ->
                    sortCategoryServiceImpl.applyQueuedSortCategoryUpdate(it.getPayloadJson(), adminUserId);
            case BIZ_SHOP_UPDATE -> shopSettingService.applyQueuedShopUpdate(it.getPayloadJson(), adminUserId);
            case BIZ_CATEGORY_REORDER -> categoryService.applyQueuedCategoryReorder(it.getPayloadJson(), adminUserId);
            case BIZ_SORT_CATEGORY_REORDER ->
                    sortCategoryServiceImpl.applyQueuedSortCategoryReorder(it.getPayloadJson(), adminUserId);
            case BIZ_DISH_REORDER -> dishService.applyQueuedDishReorder(it.getPayloadJson(), adminUserId);
            case BIZ_SETMEAL_REORDER -> setmealService.applyQueuedSetmealReorder(it.getPayloadJson(), adminUserId);
            default -> throw new RuntimeException("未知业务类型");
        }
        it.setStatus(SellerAuditItem.STATUS_APPROVED);
        it.setResolveTime(new Date());
        it.setAdminUserId(adminUserId);
        sellerAuditItemRepository.save(it);
    }

    @Transactional
    public void reject(Long itemId, Long adminUserId, String reason) {
        SellerAuditItem it = sellerAuditItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        if (it.getStatus() != SellerAuditItem.STATUS_PENDING) {
            throw new RuntimeException("该申请已处理");
        }
        it.setStatus(SellerAuditItem.STATUS_REJECTED);
        it.setRejectReason(reason != null && reason.length() > 500 ? reason.substring(0, 500) : reason);
        it.setResolveTime(new Date());
        it.setAdminUserId(adminUserId);
        sellerAuditItemRepository.save(it);
    }
}
