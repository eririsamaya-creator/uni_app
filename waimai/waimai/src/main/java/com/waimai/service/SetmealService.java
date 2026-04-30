package com.waimai.service;

import com.waimai.constant.AuditConstants;
import com.waimai.dto.SetmealDTO;
import com.waimai.dto.SetmealDishDTO;
import com.waimai.entity.Category;
import com.waimai.entity.Setmeal;
import com.waimai.entity.SetmealDish;
import com.waimai.entity.SortCategory;
import com.waimai.repository.CategoryRepository;
import com.waimai.repository.SetmealRepository;
import com.waimai.repository.SetmealDishRepository;
import com.waimai.repository.SortCategoryRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.waimai.entity.Dish;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 套餐服务类
 */
@Service
public class SetmealService {

    @Autowired
    private SetmealRepository setmealRepository;

    @Autowired
    private SetmealDishRepository setmealDishRepository;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SortCategoryRepository sortCategoryRepository;

    @Autowired
    @Lazy
    private SellerAuditService sellerAuditService;

    @Autowired
    private ObjectMapper objectMapper;

    /** 无分类、id 为空或 ≤0 时统一置为 null，避免写入非法 category_id */
    private static void normalizeSetmealCategory(Setmeal setmeal) {
        Category c = setmeal.getCategory();
        if (c == null || c.getId() == null || c.getId() <= 0) {
            setmeal.setCategory(null);
        }
    }

    private void assertSetmealCategoryApproved(Long categoryId, Long sellerId) {
        if (categoryId == null) {
            return;
        }
        Category c = categoryRepository.findById(categoryId).orElseThrow(() -> new RuntimeException("分类不存在"));
        if (!c.getSellerId().equals(sellerId)) {
            throw new RuntimeException("分类不属于当前商家");
        }
        if (c.getType() == null || c.getType() != 2) {
            throw new RuntimeException("请选择套餐分类");
        }
        if (c.getReviewStatus() == null || c.getReviewStatus() != 1) {
            throw new RuntimeException("所选套餐分类尚未通过平台审核");
        }
    }

    private void assertSortCategoryApproved(Long sortCategoryId, Long sellerId) {
        if (sortCategoryId == null) {
            return;
        }
        SortCategory sc = sortCategoryRepository.findById(sortCategoryId)
                .orElseThrow(() -> new RuntimeException("排序分类不存在"));
        if (!sc.getSellerId().equals(sellerId)) {
            throw new RuntimeException("排序分类不属于当前商家");
        }
        if (sc.getReviewStatus() == null || sc.getReviewStatus() != 1) {
            throw new RuntimeException("所选商品排序分类尚未通过平台审核");
        }
    }

    /**
     * 添加套餐
     * @param setmeal 套餐信息
     * @param setmealDishes 套餐包含的菜品
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 添加的套餐
     */
    @Transactional
    public Setmeal addSetmeal(Setmeal setmeal, List<SetmealDish> setmealDishes, Long operatorId, Long sellerId) {
        normalizeSetmealCategory(setmeal);
        if (setmeal.getCategory() != null) {
            assertSetmealCategoryApproved(setmeal.getCategory().getId(), sellerId);
        }
        assertSortCategoryApproved(setmeal.getSortCategory(), sellerId);

        // 设置创建和更新信息
        Date now = new Date();
        setmeal.setCreateTime(now);
        setmeal.setUpdateTime(now);
        setmeal.setCreateUser(operatorId);
        setmeal.setUpdateUser(operatorId);
        setmeal.setSellerId(sellerId);
        setmeal.setReviewStatus(0);

        // 保存套餐
        Setmeal savedSetmeal = setmealRepository.save(setmeal);

        // 保存套餐菜品关联信息
        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            for (SetmealDish setmealDish : setmealDishes) {
                setmealDish.setSetmeal(savedSetmeal);
            }
            savedSetmeal.setSetmealDishes(setmealDishes);
            setmealRepository.save(savedSetmeal);
        }

        try {
            cacheService.clearSetmealCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return savedSetmeal;
    }

    /**
     * 更新套餐
     * @param setmeal 套餐信息
     * @param setmealDishes 套餐包含的菜品
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新后的套餐
     */
    @Transactional
    public Setmeal updateSetmeal(Setmeal setmeal, List<SetmealDish> setmealDishes, Long operatorId, Long sellerId) {
        Setmeal existingSetmeal = setmealRepository.findById(setmeal.getId()).orElse(null);
        if (existingSetmeal == null) {
            throw new RuntimeException("套餐不存在");
        }

        normalizeSetmealCategory(setmeal);
        if (setmeal.getCategory() != null) {
            assertSetmealCategoryApproved(setmeal.getCategory().getId(), sellerId);
        }
        assertSortCategoryApproved(setmeal.getSortCategory(), sellerId);

        Integer rs = existingSetmeal.getReviewStatus();
        if (rs == null || rs == 1) {
            try {
                sellerAuditService.enqueueSetmealUpdate(sellerId, existingSetmeal.getId(), setmeal, setmealDishes, operatorId);
            } catch (Exception e) {
                throw new RuntimeException("提交审核失败：" + e.getMessage());
            }
            throw new RuntimeException(AuditConstants.PENDING_ENTITY_UPDATE_MESSAGE);
        }

        return persistSetmealUpdate(existingSetmeal, setmeal, setmealDishes, operatorId, sellerId, 0);
    }

    @Transactional
    public void applyQueuedSetmealUpdate(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        @SuppressWarnings("unchecked")
        Map<String, Object> sm = (Map<String, Object>) root.get("setmeal");
        Long sellerId = ((Number) root.get("sellerId")).longValue();
        Long setmealId = ((Number) sm.get("id")).longValue();
        Setmeal existing = setmealRepository.findById(setmealId).orElseThrow(() -> new RuntimeException("套餐不存在"));
        Setmeal incoming = new Setmeal();
        incoming.setId(setmealId);
        incoming.setName((String) sm.get("name"));
        incoming.setPrice(((Number) sm.get("price")).doubleValue());
        incoming.setDescription(sm.get("description") != null ? String.valueOf(sm.get("description")) : null);
        incoming.setImage(sm.get("image") != null ? String.valueOf(sm.get("image")) : null);
        if (sm.get("categoryId") != null) {
            long cid = ((Number) sm.get("categoryId")).longValue();
            if (cid > 0) {
                Category cat = new Category();
                cat.setId(cid);
                incoming.setCategory(cat);
                assertSetmealCategoryApproved(cid, sellerId);
            } else {
                incoming.setCategory(null);
            }
        } else {
            incoming.setCategory(null);
        }
        incoming.setSort(((Number) sm.get("sort")).intValue());
        incoming.setStatus(((Number) sm.get("status")).intValue());
        if (sm.get("sortCategory") != null) {
            incoming.setSortCategory(((Number) sm.get("sortCategory")).longValue());
        } else {
            incoming.setSortCategory(null);
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> lines = (List<Map<String, Object>>) root.get("setmealDishes");
        List<SetmealDish> dishes = new ArrayList<>();
        if (lines != null) {
            for (Map<String, Object> m : lines) {
                SetmealDish sd = new SetmealDish();
                if (m.get("dishId") != null) {
                    Dish d = new Dish();
                    d.setId(((Number) m.get("dishId")).longValue());
                    sd.setDish(d);
                }
                sd.setName(String.valueOf(m.get("name")));
                sd.setPrice(((Number) m.get("price")).doubleValue());
                sd.setCopies(((Number) m.get("copies")).intValue());
                dishes.add(sd);
            }
        }
        assertSortCategoryApproved(incoming.getSortCategory(), sellerId);
        persistSetmealUpdate(existing, incoming, dishes, adminUserId, sellerId, 1);
    }

    @Transactional
    public void applyQueuedSetmealReorder(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        Long sellerId = ((Number) root.get("sellerId")).longValue();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) root.get("items");
        if (items == null) {
            return;
        }
        for (Map<String, Object> item : items) {
            Long id = Long.valueOf(item.get("id").toString());
            Integer sort = Integer.valueOf(item.get("sort").toString());
            Object sortCategoryObj = item.get("sortCategory");
            Long sortCategory = null;
            if (sortCategoryObj != null) {
                if (sortCategoryObj instanceof Number) {
                    sortCategory = ((Number) sortCategoryObj).longValue();
                } else if (sortCategoryObj instanceof String) {
                    try {
                        sortCategory = Long.valueOf((String) sortCategoryObj);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            Setmeal setmeal = setmealRepository.findById(id).orElse(null);
            if (setmeal != null && setmeal.getSellerId().equals(sellerId)) {
                setmeal.setSort(sort);
                setmeal.setSortCategory(sortCategory);
                setmeal.setUpdateTime(new Date());
                setmealRepository.save(setmeal);
            }
        }
        try {
            cacheService.clearSetmealCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }
    }

    private Setmeal persistSetmealUpdate(Setmeal existingSetmeal, Setmeal setmeal, List<SetmealDish> setmealDishes,
                                         Long operatorId, Long sellerId, int reviewStatusAfter) {
        existingSetmeal.setName(setmeal.getName());
        existingSetmeal.setPrice(setmeal.getPrice());
        existingSetmeal.setDescription(setmeal.getDescription());
        existingSetmeal.setImage(setmeal.getImage());
        normalizeSetmealCategory(setmeal);
        if (setmeal.getCategory() != null) {
            Category managedCat = categoryRepository.findById(setmeal.getCategory().getId())
                    .orElseThrow(() -> new RuntimeException("套餐分类不存在"));
            existingSetmeal.setCategory(managedCat);
        } else {
            existingSetmeal.setCategory(null);
        }
        existingSetmeal.setSort(setmeal.getSort());
        existingSetmeal.setStatus(setmeal.getStatus());
        existingSetmeal.setSortCategory(setmeal.getSortCategory());
        existingSetmeal.setReviewStatus(reviewStatusAfter);

        existingSetmeal.setUpdateTime(new Date());
        existingSetmeal.setUpdateUser(operatorId);

        setmealDishRepository.deleteBySetmealId(existingSetmeal.getId());

        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            for (SetmealDish setmealDish : setmealDishes) {
                setmealDish.setSetmeal(existingSetmeal);
                setmealDishRepository.save(setmealDish);
            }
        }

        Setmeal updatedSetmeal = setmealRepository.save(existingSetmeal);

        try {
            cacheService.clearSetmealCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return updatedSetmeal;
    }

    /**
     * 删除套餐
     * @param id 套餐ID
     * @param sellerId 商家ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteSetmeal(Long id, Long sellerId) {
        Setmeal setmeal = setmealRepository.findById(id).orElse(null);
        if (setmeal == null) {
            throw new RuntimeException("套餐不存在");
        }

        // 删除套餐
        setmealRepository.delete(setmeal);

        // 清除相关缓存
        try {
            cacheService.clearSetmealCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }

    /**
     * 批量删除套餐
     * @param ids 套餐ID列表
     * @param sellerId 商家ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean batchDeleteSetmeal(List<Long> ids, Long sellerId) {
        if (ids == null || ids.isEmpty()) {
            return true;
        }
        for (Long id : ids) {
            Setmeal setmeal = setmealRepository.findById(id).orElse(null);
            if (setmeal != null && setmeal.getSellerId().equals(sellerId)) {
                setmealRepository.delete(setmeal);
            }
        }

        cacheService.clearSetmealCache();

        return true;
    }

    /**
     * 根据 ID 获取套餐
     * @param id 套餐 ID
     * @param sellerId 商家 ID
     * @return 套餐对象
     */
    public Setmeal getSetmealById(Long id, Long sellerId) {
        // 先从缓存中获取
        Object cachedSetmeal = cacheService.getSetmealCache("setmeal_" + id + "_seller_" + sellerId);
        if (cachedSetmeal != null) {
            return (Setmeal) cachedSetmeal;
        }

        // 缓存中没有，从数据库中获取
        Setmeal setmeal = setmealRepository.findById(id).orElse(null);
        if (setmeal != null && setmeal.getSellerId().equals(sellerId)) {
            // 存入缓存
            cacheService.cacheSetmeal("setmeal_" + id + "_seller_" + sellerId, setmeal);
        }
        return setmeal;
    }

    /**
     * 根据 ID 获取套餐 DTO
     * @param id 套餐 ID
     * @param sellerId 商家 ID
     * @return 套餐 DTO 对象
     */
    public SetmealDTO getSetmealDTOById(Long id, Long sellerId) {
        System.out.println("getSetmealDTOById - id: " + id + ", sellerId: " + sellerId);
        
        // 清除该套餐的缓存，确保获取最新数据
        cacheService.clearSetmealCache("setmeal_" + id + "_seller_" + sellerId);

        // 从数据库中获取（带关联的菜品）
        Setmeal setmeal = setmealRepository.findByIdWithSetmealDishes(id).orElse(null);
        System.out.println("从数据库获取套餐：" + (setmeal != null ? "找到套餐，name=" + setmeal.getName() + ", sellerId=" + setmeal.getSellerId() : "未找到套餐"));
        
        if (setmeal != null) {
            // 如果提供了 sellerId，验证是否匹配
            if (sellerId != null && !setmeal.getSellerId().equals(sellerId)) {
                System.out.println("sellerId 不匹配！套餐的 sellerId: " + setmeal.getSellerId() + ", 传入的 sellerId: " + sellerId);
                return null;
            }
            
            // 打印关联菜品信息
            if (setmeal.getSetmealDishes() != null) {
                System.out.println("关联菜品数量：" + setmeal.getSetmealDishes().size());
                for (SetmealDish sd : setmeal.getSetmealDishes()) {
                    System.out.println("  - 菜品：" + (sd.getDish() != null ? sd.getDish().getName() : "null"));
                }
            }
            
            // 转换为 DTO
            SetmealDTO setmealDTO = convertToDTO(setmeal);
            
            // 存入缓存
            cacheService.cacheSetmeal("setmeal_" + id + "_seller_" + sellerId, setmealDTO);
            
            return setmealDTO;
        }
        return null;
    }

    /**
     * 将 Setmeal 转换为 SetmealDTO
     * @param setmeal 套餐实体
     * @return 套餐 DTO
     */
    private SetmealDTO convertToDTO(Setmeal setmeal) {
        SetmealDTO dto = new SetmealDTO();
        dto.setId(setmeal.getId());
        dto.setName(setmeal.getName());
        dto.setPrice(setmeal.getPrice());
        dto.setDescription(setmeal.getDescription());
        dto.setImage(setmeal.getImage());
        dto.setStatus(setmeal.getStatus());
        if (setmeal.getCategory() != null) {
            dto.setCategoryId(setmeal.getCategory().getId());
            dto.setCategoryName(setmeal.getCategory().getName());
        }
        dto.setSort(setmeal.getSort());
        dto.setSortCategory(setmeal.getSortCategory());
        dto.setCreateTime(setmeal.getCreateTime());
        dto.setUpdateTime(setmeal.getUpdateTime());
        dto.setCreateUser(setmeal.getCreateUser());
        dto.setUpdateUser(setmeal.getUpdateUser());
        dto.setReviewStatus(setmeal.getReviewStatus());
        dto.setAuditRejectReason(setmeal.getAuditRejectReason());

        // 转换套餐菜品关联
        if (setmeal.getSetmealDishes() != null && !setmeal.getSetmealDishes().isEmpty()) {
            List<SetmealDishDTO> dishDTOs = setmeal.getSetmealDishes().stream()
                .map(this::convertDishToDTO)
                .collect(java.util.stream.Collectors.toList());
            dto.setSetmealDishes(dishDTOs);
        }
        
        return dto;
    }

    /**
     * 将 SetmealDish 转换为 SetmealDishDTO
     * @param setmealDish 套餐菜品关联实体
     * @return 套餐菜品关联 DTO
     */
    private SetmealDishDTO convertDishToDTO(SetmealDish setmealDish) {
        SetmealDishDTO dto = new SetmealDishDTO();
        dto.setId(setmealDish.getId());
        if (setmealDish.getDish() != null) {
            dto.setDishId(setmealDish.getDish().getId());
            dto.setDishName(setmealDish.getDish().getName());
            dto.setImage(setmealDish.getDish().getImage());
        }
        dto.setPrice(setmealDish.getPrice());
        dto.setCopies(setmealDish.getCopies());
        return dto;
    }

    /**
     * 根据分类ID获取套餐列表
     * @param categoryId 分类ID
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    public List<Setmeal> getSetmealByCategoryId(Long categoryId, Long sellerId) {
        // 先从缓存中获取
        Object cachedSetmeals = cacheService.getSetmealCache("category_" + categoryId + "_seller_" + sellerId);
        if (cachedSetmeals != null && cachedSetmeals instanceof List) {
            @SuppressWarnings("unchecked")
            List<Setmeal> cachedList = (List<Setmeal>) cachedSetmeals;
            return cachedList;
        }

        // 缓存中没有，从数据库中获取
        List<Setmeal> setmeals = setmealRepository.findByCategoryIdAndSellerIdOrderBySortAsc(categoryId, sellerId);
        if (!setmeals.isEmpty()) {
            // 存入缓存
            cacheService.cacheSetmeal("category_" + categoryId + "_seller_" + sellerId, setmeals);
        }
        return setmeals;
    }

    /**
     * 根据分类ID和状态获取套餐列表
     * @param categoryId 分类ID
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    public List<Setmeal> getSetmealByCategoryIdAndStatus(Long categoryId, Integer status, Long sellerId) {
        // 先从缓存中获取
        Object cachedSetmeals = cacheService.getSetmealCache("category_" + categoryId + "_status_" + status + "_seller_" + sellerId);
        if (cachedSetmeals != null) {
            return (List<Setmeal>) cachedSetmeals;
        }

        // 缓存中没有，从数据库中获取
        List<Setmeal> setmeals = setmealRepository.findByCategoryIdAndStatusAndSellerIdOrderBySortAsc(categoryId, status, sellerId);
        if (!setmeals.isEmpty()) {
            // 存入缓存
            cacheService.cacheSetmeal("category_" + categoryId + "_status_" + status + "_seller_" + sellerId, setmeals);
        }
        return setmeals;
    }

    /**
     * 根据状态获取套餐列表
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    public List<Setmeal> getSetmealByStatus(Integer status, Long sellerId) {
        // 先从缓存中获取
        Object cachedSetmeals = cacheService.getSetmealCache("status_" + status + "_seller_" + sellerId);
        if (cachedSetmeals != null && cachedSetmeals instanceof List) {
            @SuppressWarnings("unchecked")
            List<Setmeal> cachedList = (List<Setmeal>) cachedSetmeals;
            return cachedList;
        }

        // 缓存中没有，从数据库中获取
        List<Setmeal> setmeals = setmealRepository.findByStatusAndSellerIdOrderBySortAsc(status, sellerId);
        if (!setmeals.isEmpty()) {
            // 存入缓存
            cacheService.cacheSetmeal("status_" + status + "_seller_" + sellerId, setmeals);
        }
        return setmeals;
    }

    /**
     * 根据名称模糊查询套餐
     * @param name 套餐名称
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    public List<Setmeal> searchSetmealByName(String name, Long sellerId) {
        return setmealRepository.findByNameContainingAndSellerId(name, sellerId);
    }

    /**
     * 更新套餐状态
     * @param id 套餐ID
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 是否更新成功
     */
    @Transactional
    public boolean updateSetmealStatus(Long id, Integer status, Long operatorId, Long sellerId) {
        Setmeal setmeal = setmealRepository.findById(id).orElse(null);
        if (setmeal == null) {
            throw new RuntimeException("套餐不存在");
        }

        setmeal.setStatus(status);
        setmeal.setUpdateTime(new Date());
        setmeal.setUpdateUser(operatorId);

        setmealRepository.save(setmeal);

        try {
            cacheService.clearSetmealCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }

    /**
     * 批量更新套餐状态
     * @param ids 套餐ID列表
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 是否更新成功
     */
    @Transactional
    public boolean batchUpdateSetmealStatus(List<Long> ids, Integer status, Long operatorId, Long sellerId) {
        for (Long id : ids) {
            Setmeal setmeal = setmealRepository.findById(id).orElse(null);
            if (setmeal != null) {
                setmeal.setStatus(status);
                setmeal.setUpdateTime(new Date());
                setmeal.setUpdateUser(operatorId);
                setmealRepository.save(setmeal);
            }
        }

        // 清除所有套餐缓存
        cacheService.clearSetmealCache();

        return true;
    }

    /**
     * 上传套餐图片
     * @param file 图片文件
     * @return 图片路径
     */
    public String uploadImage(MultipartFile file) {
        // 调用统一的文件上传服务
        return fileUploadService.uploadFile(file);
    }

    /**
     * 获取在售套餐列表（用户端使用）
     * @param sellerId 商家ID
     * @return 在售套餐列表
     */
    public List<Setmeal> getOnSaleSetmeals(Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedSetmeals = cacheService.getSetmealCache("onsale_setmeals_seller_" + sellerId);
            if (cachedSetmeals != null && cachedSetmeals instanceof List) {
                @SuppressWarnings("unchecked")
                List<Setmeal> cachedList = (List<Setmeal>) cachedSetmeals;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        List<Setmeal> setmeals = setmealRepository.findBuyerVisibleOnSale(sellerId);
        // 按sort字段排序
        setmeals.sort((a, b) -> (a.getSort() == null ? 0 : a.getSort()) - (b.getSort() == null ? 0 : b.getSort()));

        // 存入缓存
        try {
            cacheService.cacheSetmeal("onsale_setmeals_seller_" + sellerId, setmeals);
        } catch (Exception e) {
            // Redis操作失败，不影响数据获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return setmeals;
    }

    /**
     * 获取所有套餐列表
     * @param sellerId 商家ID
     * @return 套餐DTO列表
     */
    public List<SetmealDTO> getAllSetmeals(Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedSetmeals = cacheService.getSetmealCache("all_setmeals_seller_" + sellerId);
            if (cachedSetmeals != null && cachedSetmeals instanceof List) {
                @SuppressWarnings("unchecked")
                List<SetmealDTO> cachedList = (List<SetmealDTO>) cachedSetmeals;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        List<Setmeal> setmeals = setmealRepository.findBySellerIdOrderBySortAsc(sellerId);
        List<SetmealDTO> setmealDTOs = new ArrayList<>();
        
        // 转换为DTO对象
        for (Setmeal setmeal : setmeals) {
            SetmealDTO dto = new SetmealDTO();
            dto.setId(setmeal.getId());
            dto.setName(setmeal.getName());
            dto.setPrice(setmeal.getPrice());
            dto.setDescription(setmeal.getDescription());
            dto.setImage(setmeal.getImage());
            dto.setStatus(setmeal.getStatus());
            if (setmeal.getCategory() != null) {
                dto.setCategoryId(setmeal.getCategory().getId());
                dto.setCategoryName(setmeal.getCategory().getName());
            }
            dto.setSort(setmeal.getSort());
            dto.setSortCategory(setmeal.getSortCategory());
            dto.setCreateTime(setmeal.getCreateTime());
            dto.setUpdateTime(setmeal.getUpdateTime());
            dto.setCreateUser(setmeal.getCreateUser());
            dto.setUpdateUser(setmeal.getUpdateUser());
            dto.setReviewStatus(setmeal.getReviewStatus());
            dto.setAuditRejectReason(setmeal.getAuditRejectReason());

            // 计算菜品数量
            if (setmeal.getSetmealDishes() != null) {
                dto.setDishCount(setmeal.getSetmealDishes().size());
            } else {
                dto.setDishCount(0);
            }

            setmealDTOs.add(dto);
        }

        // 按sort字段排序
        setmealDTOs.sort((a, b) -> (a.getSort() == null ? 0 : a.getSort()) - (b.getSort() == null ? 0 : b.getSort()));

        // 存入缓存
        try {
            cacheService.cacheSetmeal("all_setmeals_seller_" + sellerId, setmealDTOs);
        } catch (Exception e) {
            // Redis操作失败，不影响数据获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return setmealDTOs;
    }

    /**
     * 保存套餐排序
     * @param setmealList 套餐列表
     * @param sellerId 商家ID
     * @return 是否保存成功
     */
    @Transactional
    public boolean saveSetmealSort(List<Map<String, Object>> setmealList, Long sellerId) {
        for (Map<String, Object> item : setmealList) {
            Long id = Long.valueOf(item.get("id").toString());
            Integer sort = Integer.valueOf(item.get("sort").toString());
            Object sortCategoryObj = item.get("sortCategory");
            Long sortCategory = null;
            if (sortCategoryObj != null) {
                if (sortCategoryObj instanceof Number) {
                    sortCategory = ((Number) sortCategoryObj).longValue();
                } else if (sortCategoryObj instanceof String) {
                    try {
                        sortCategory = Long.valueOf((String) sortCategoryObj);
                    } catch (NumberFormatException e) {
                        // 忽略无效的分类ID
                    }
                }
            }

            assertSortCategoryApproved(sortCategory, sellerId);

            Setmeal setmeal = setmealRepository.findById(id).orElse(null);
            if (setmeal != null && setmeal.getSellerId().equals(sellerId)) {
                setmeal.setSort(sort);
                setmeal.setSortCategory(sortCategory);
                setmeal.setUpdateTime(new Date());
                setmealRepository.save(setmeal);
            }
        }

        try {
            cacheService.clearSetmealCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }
}
