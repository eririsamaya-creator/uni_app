package com.waimai.service;

import com.waimai.constant.AuditConstants;
import com.waimai.dto.DishDTO;
import com.waimai.entity.Category;
import com.waimai.entity.Dish;
import com.waimai.entity.DishFlavor;
import com.waimai.entity.Setmeal;
import com.waimai.entity.SetmealDish;
import com.waimai.entity.SortCategory;
import com.waimai.repository.CategoryRepository;
import com.waimai.repository.DishRepository;
import com.waimai.repository.DishFlavorRepository;
import com.waimai.repository.SetmealDishRepository;
import com.waimai.repository.SortCategoryRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
 * 菜品服务类
 */
@Service
public class DishService {

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private DishFlavorRepository dishFlavorRepository;

    @Autowired
    private SetmealDishRepository setmealDishRepository;

    @Autowired
    private SetmealService setmealService;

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

    private void assertDishCategoryApproved(Long categoryId, Long sellerId) {
        if (categoryId == null) {
            throw new RuntimeException("请选择菜品分类");
        }
        Category c = categoryRepository.findById(categoryId).orElseThrow(() -> new RuntimeException("分类不存在"));
        if (!c.getSellerId().equals(sellerId)) {
            throw new RuntimeException("分类不属于当前商家");
        }
        if (c.getType() == null || c.getType() != 1) {
            throw new RuntimeException("请选择菜品分类");
        }
        if (c.getReviewStatus() == null || c.getReviewStatus() != 1) {
            throw new RuntimeException("所选分类尚未通过平台审核，无法添加或修改菜品");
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
     * 添加菜品
     * @param dish 菜品信息
     * @param flavors 口味信息
     * @param operatorId 操作人ID
     * @return 添加的菜品
     */
    @Transactional
    public Dish addDish(Dish dish, List<DishFlavor> flavors, Long operatorId) {
        if (dish.getCategory() == null || dish.getCategory().getId() == null) {
            throw new RuntimeException("请选择菜品分类");
        }
        assertDishCategoryApproved(dish.getCategory().getId(), dish.getSellerId());
        assertSortCategoryApproved(dish.getSortCategory(), dish.getSellerId());

        // 设置创建和更新信息
        Date now = new Date();
        dish.setCreateTime(now);
        dish.setUpdateTime(now);
        dish.setCreateUser(operatorId);
        dish.setUpdateUser(operatorId);
        dish.setReviewStatus(0);

        // 保存菜品
        Dish savedDish = dishRepository.save(dish);

        // 保存口味信息
        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDish(savedDish);
                dishFlavorRepository.save(flavor);
            }
        }

        // 清除相关缓存
        try {
            cacheService.clearDishCache("category_" + dish.getCategory().getId());
            cacheService.clearDishCache("status_1");
            cacheService.clearDishCache("all_dishes_seller_" + dish.getSellerId());
            cacheService.clearDishCache("onsale_dishes_seller_" + dish.getSellerId());
        } catch (Exception e) {
            // Redis操作失败，不影响菜品保存
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return savedDish;
    }

    /**
     * 当菜品停售时，将包含该菜品的套餐也停售
     * @param dishId 菜品ID
     * @param operatorId 操作人ID
     */
    private void stopSetmealsContainingDish(Long dishId, Long operatorId) {
        // 查找所有包含该菜品的套餐菜品关联
        List<SetmealDish> setmealDishes = setmealDishRepository.findByDishId(dishId);
        
        // 遍历并停售包含该菜品的套餐
        for (SetmealDish setmealDish : setmealDishes) {
            Setmeal setmeal = setmealDish.getSetmeal();
            if (setmeal != null && setmeal.getStatus() == 1) {
                // 只有在售的套餐才需要停售
                setmealService.updateSetmealStatus(setmeal.getId(), 0, operatorId, setmeal.getSellerId());
            }
        }
    }

    /**
     * 更新菜品
     * @param dish 菜品信息
     * @param flavors 口味信息
     * @param operatorId 操作人ID
     * @return 更新后的菜品
     */
    @Transactional
    public Dish updateDish(Dish dish, List<DishFlavor> flavors, Long operatorId) {
        Dish existingDish = dishRepository.findById(dish.getId()).orElse(null);
        if (existingDish == null) {
            throw new RuntimeException("菜品不存在");
        }

        if (dish.getCategory() == null || dish.getCategory().getId() == null) {
            throw new RuntimeException("请选择菜品分类");
        }
        assertDishCategoryApproved(dish.getCategory().getId(), existingDish.getSellerId());
        assertSortCategoryApproved(dish.getSortCategory(), existingDish.getSellerId());

        Integer rs = existingDish.getReviewStatus();
        if (rs == null || rs == 1) {
            try {
                sellerAuditService.enqueueDishUpdate(existingDish.getSellerId(), existingDish.getId(), dish, flavors, operatorId);
            } catch (Exception e) {
                throw new RuntimeException("提交审核失败：" + e.getMessage());
            }
            throw new RuntimeException(AuditConstants.PENDING_ENTITY_UPDATE_MESSAGE);
        }

        return persistDishUpdate(existingDish, dish, flavors, operatorId, 0);
    }

    /**
     * 管理员通过「修改申请」后落库，保持已上架(review_status=1)
     */
    @Transactional
    public void applyQueuedDishUpdate(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        @SuppressWarnings("unchecked")
        Map<String, Object> dmap = (Map<String, Object>) root.get("dish");
        Long dishId = ((Number) dmap.get("id")).longValue();
        Dish existingDish = dishRepository.findById(dishId).orElseThrow(() -> new RuntimeException("菜品不存在"));
        Dish dish = new Dish();
        dish.setId(dishId);
        dish.setName((String) dmap.get("name"));
        dish.setPrice(((Number) dmap.get("price")).doubleValue());
        dish.setDescription(dmap.get("description") != null ? String.valueOf(dmap.get("description")) : null);
        dish.setImage(dmap.get("image") != null ? String.valueOf(dmap.get("image")) : null);
        if (dmap.get("categoryId") == null) {
            throw new RuntimeException("审核数据缺少分类(categoryId)");
        }
        Long categoryId = ((Number) dmap.get("categoryId")).longValue();
        Category cat = categoryRepository.findById(categoryId).orElseThrow(() -> new RuntimeException("分类不存在"));
        dish.setCategory(cat);
        dish.setSort(((Number) dmap.get("sort")).intValue());
        dish.setStatus(((Number) dmap.get("status")).intValue());
        if (dmap.get("sortCategory") != null) {
            dish.setSortCategory(((Number) dmap.get("sortCategory")).longValue());
        } else {
            dish.setSortCategory(null);
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> flMaps = (List<Map<String, Object>>) root.get("flavors");
        List<DishFlavor> flavors = new ArrayList<>();
        if (flMaps != null) {
            for (Map<String, Object> m : flMaps) {
                DishFlavor f = new DishFlavor();
                f.setName(String.valueOf(m.get("name")));
                f.setValue(String.valueOf(m.get("value")));
                flavors.add(f);
            }
        }
        assertDishCategoryApproved(dish.getCategory().getId(), existingDish.getSellerId());
        assertSortCategoryApproved(dish.getSortCategory(), existingDish.getSellerId());
        persistDishUpdate(existingDish, dish, flavors, adminUserId, 1);
    }

    @Transactional
    public void applyQueuedDishReorder(String payloadJson, Long adminUserId) throws Exception {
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
            Dish dish = dishRepository.findById(id).orElse(null);
            if (dish != null && dish.getSellerId().equals(sellerId)) {
                dish.setSort(sort);
                dish.setSortCategory(sortCategory);
                dish.setUpdateTime(new Date());
                dish.setUpdateUser(adminUserId);
                dishRepository.save(dish);
            }
        }
        try {
            cacheService.clearDishCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }
    }

    private Dish persistDishUpdate(Dish existingDish, Dish dish, List<DishFlavor> flavors, Long operatorId, int reviewStatusAfter) {
        Long oldCategoryId = existingDish.getCategory() != null ? existingDish.getCategory().getId() : null;
        Integer oldStatus = existingDish.getStatus();

        Category incoming = dish.getCategory();
        if (incoming == null || incoming.getId() == null) {
            throw new RuntimeException("菜品分类不能为空");
        }
        Category managedCategory = categoryRepository.findById(incoming.getId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        existingDish.setName(dish.getName());
        existingDish.setPrice(dish.getPrice());
        existingDish.setDescription(dish.getDescription());
        existingDish.setImage(dish.getImage());
        existingDish.setCategory(managedCategory);
        existingDish.setSort(dish.getSort());
        existingDish.setStatus(dish.getStatus());
        existingDish.setSortCategory(dish.getSortCategory());
        existingDish.setReviewStatus(reviewStatusAfter);

        existingDish.setUpdateTime(new Date());
        existingDish.setUpdateUser(operatorId);

        dishFlavorRepository.deleteByDishId(existingDish.getId());

        if (flavors != null && !flavors.isEmpty()) {
            for (DishFlavor flavor : flavors) {
                flavor.setDish(existingDish);
                dishFlavorRepository.save(flavor);
            }
        }

        Dish updatedDish = dishRepository.save(existingDish);

        if (dish.getStatus() == 0 && oldStatus == 1) {
            stopSetmealsContainingDish(dish.getId(), operatorId);
        }

        try {
            if (oldCategoryId != null) {
                cacheService.clearDishCache("category_" + oldCategoryId);
            }
            cacheService.clearDishCache("category_" + managedCategory.getId());
            cacheService.clearDishCache("status_1");
            cacheService.clearDishCache("dish_" + dish.getId());
            cacheService.clearDishCache("all_dishes_seller_" + existingDish.getSellerId());
            cacheService.clearDishCache("onsale_dishes_seller_" + existingDish.getSellerId());
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return updatedDish;
    }

    /**
     * 删除菜品
     * @param id 菜品ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteDish(Long id) {
        Dish dish = dishRepository.findById(id).orElse(null);
        if (dish == null) {
            throw new RuntimeException("菜品不存在");
        }

        // 记录分类ID，用于清除缓存
        Long categoryId = dish.getCategory().getId();

        // 删除菜品
        dishRepository.delete(dish);

        // 清除相关缓存
        try {
            cacheService.clearDishCache("category_" + categoryId);
            cacheService.clearDishCache("status_1");
            cacheService.clearDishCache("dish_" + id);
            cacheService.clearDishCache("all_dishes_seller_" + dish.getSellerId());
            cacheService.clearDishCache("onsale_dishes_seller_" + dish.getSellerId());
        } catch (Exception e) {
            // Redis操作失败，不影响菜品删除
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }

    /**
     * 批量删除菜品
     * @param ids 菜品ID列表
     * @return 是否删除成功
     */
    @Transactional
    public boolean batchDeleteDish(List<Long> ids, Long sellerId) {
        if (ids == null || ids.isEmpty()) {
            return true;
        }
        for (Long id : ids) {
            Dish dish = dishRepository.findById(id).orElse(null);
            if (dish != null && dish.getSellerId().equals(sellerId)) {
                dishRepository.delete(dish);
            }
        }

        try {
            cacheService.clearDishCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }

    /**
     * 根据 ID 获取菜品
     * @param id 菜品 ID
     * @return 菜品对象
     */
    @Transactional(readOnly = true)
    public Dish getDishById(Long id) {
        // 先从缓存中获取
        try {
            Object cachedDish = cacheService.getDishCache("dish_" + id);
            if (cachedDish != null) {
                return (Dish) cachedDish;
            }
        } catch (Exception e) {
            // Redis 操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        // 缓存中没有或 Redis 操作失败，从数据库中获取
        Dish dish = dishRepository.findById(id).orElse(null);
        if (dish != null) {
            // 加载口味数据（因为是懒加载）
            if (dish.getFlavors() != null) {
                dish.getFlavors().size();
            }
            // 存入缓存
            try {
                cacheService.cacheDish("dish_" + id, dish);
            } catch (Exception e) {
                // Redis 操作失败，不影响数据获取
                System.err.println("Redis operation failed: " + e.getMessage());
            }
        }
        return dish;
    }

    /**
     * 根据 ID 获取菜品 DTO
     * @param id 菜品 ID
     * @param sellerId 商家 ID（可选，用于验证）
     * @return 菜品 DTO 对象
     */
    public DishDTO getDishDTOById(Long id, Long sellerId) {
        // 从数据库中获取最新数据（为了确保口味信息总是完整）
        Dish dish = dishRepository.findById(id).orElse(null);
        if (dish != null) {
            // 如果提供了 sellerId，验证是否匹配
            if (sellerId != null && !dish.getSellerId().equals(sellerId)) {
                return null;
            }
            
            // 初始化口味集合（避免懒加载问题）
            if (dish.getFlavors() != null) {
                dish.getFlavors().size();
            }
            
            // 转换为 DTO
            DishDTO dishDTO = convertToDTO(dish);
            
            // 存入缓存
            try {
                cacheService.cacheDish("dish_" + id, dishDTO);
            } catch (Exception e) {
                // Redis 操作失败，不影响数据获取
                System.err.println("Redis operation failed: " + e.getMessage());
            }
            
            return dishDTO;
        }
        return null;
    }

    /**
     * 将 Dish 转换为 DishDTO
     * @param dish 菜品实体
     * @return 菜品 DTO
     */
    private DishDTO convertToDTO(Dish dish) {
        DishDTO dto = new DishDTO();
        dto.setId(dish.getId());
        dto.setName(dish.getName());
        dto.setPrice(dish.getPrice());
        dto.setDescription(dish.getDescription());
        dto.setImage(dish.getImage());
        dto.setStatus(dish.getStatus());
        if (dish.getCategory() != null) {
            dto.setCategoryId(dish.getCategory().getId());
            dto.setCategoryName(dish.getCategory().getName());
        }
        dto.setSort(dish.getSort());
        dto.setSortCategory(dish.getSortCategory());
        dto.setCreateTime(dish.getCreateTime());
        dto.setUpdateTime(dish.getUpdateTime());
        dto.setCreateUser(dish.getCreateUser());
        dto.setUpdateUser(dish.getUpdateUser());
        dto.setReviewStatus(dish.getReviewStatus());
        dto.setAuditRejectReason(dish.getAuditRejectReason());

        // 转换口味信息
        if (dish.getFlavors() != null && !dish.getFlavors().isEmpty()) {
            List<DishDTO.FlavorDTO> flavorDTOs = new ArrayList<>();
            for (DishFlavor flavor : dish.getFlavors()) {
                DishDTO.FlavorDTO flavorDTO = new DishDTO.FlavorDTO();
                flavorDTO.setId(flavor.getId());
                flavorDTO.setName(flavor.getName());
                flavorDTO.setValue(flavor.getValue());
                flavorDTOs.add(flavorDTO);
            }
            dto.setFlavors(flavorDTOs);
        }
        
        return dto;
    }

    /**
     * 根据分类ID获取菜品列表
     * @param categoryId 分类ID
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    public List<Dish> getDishByCategoryId(Long categoryId, Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedDishes = cacheService.getDishCache("category_" + categoryId + "_seller_" + sellerId);
            if (cachedDishes != null && cachedDishes instanceof List) {
                @SuppressWarnings("unchecked")
                List<Dish> cachedList = (List<Dish>) cachedDishes;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis 操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        // 缓存中没有或Redis操作失败，从数据库中获取
        List<Dish> dishes = dishRepository.findByCategoryIdAndSellerIdOrderBySortAsc(categoryId, sellerId);
        if (!dishes.isEmpty()) {
            // 存入缓存
            try {
                cacheService.cacheDish("category_" + categoryId + "_seller_" + sellerId, dishes);
            } catch (Exception e) {
                // Redis操作失败，不影响数据获取
                System.err.println("Redis operation failed: " + e.getMessage());
            }
        }
        return dishes;
    }

    /**
     * 根据分类ID和状态获取菜品列表
     * @param categoryId 分类ID
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    public List<Dish> getDishByCategoryIdAndStatus(Long categoryId, Integer status, Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedDishes = cacheService.getDishCache("category_" + categoryId + "_status_" + status + "_seller_" + sellerId);
            if (cachedDishes != null && cachedDishes instanceof List) {
                @SuppressWarnings("unchecked")
                List<Dish> cachedList = (List<Dish>) cachedDishes;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis 操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        // 缓存中没有或Redis操作失败，从数据库中获取
        List<Dish> dishes = dishRepository.findByCategoryIdAndStatusAndSellerIdOrderBySortAsc(categoryId, status, sellerId);
        if (!dishes.isEmpty()) {
            // 存入缓存
            try {
                cacheService.cacheDish("category_" + categoryId + "_status_" + status + "_seller_" + sellerId, dishes);
            } catch (Exception e) {
                // Redis操作失败，不影响数据获取
                System.err.println("Redis operation failed: " + e.getMessage());
            }
        }
        return dishes;
    }

    /**
     * 根据状态获取菜品列表
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    public List<Dish> getDishByStatus(Integer status, Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedDishes = cacheService.getDishCache("status_" + status + "_seller_" + sellerId);
            if (cachedDishes != null && cachedDishes instanceof List) {
                @SuppressWarnings("unchecked")
                List<Dish> cachedList = (List<Dish>) cachedDishes;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis 操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        // 缓存中没有或Redis操作失败，从数据库中获取
        List<Dish> dishes = dishRepository.findByStatusAndSellerIdOrderBySortAsc(status, sellerId);
        if (!dishes.isEmpty()) {
            // 存入缓存
            try {
                cacheService.cacheDish("status_" + status + "_seller_" + sellerId, dishes);
            } catch (Exception e) {
                // Redis操作失败，不影响数据获取
                System.err.println("Redis operation failed: " + e.getMessage());
            }
        }
        return dishes;
    }

    /**
     * 根据名称模糊查询菜品
     * @param name 菜品名称
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    public List<Dish> searchDishByName(String name, Long sellerId) {
        return dishRepository.findByNameContainingAndSellerId(name, sellerId);
    }

    /**
     * 更新菜品状态
     * @param id 菜品ID
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 是否更新成功
     */
    @Transactional
    public boolean updateDishStatus(Long id, Integer status, Long operatorId, Long sellerId) {
        Dish dish = dishRepository.findById(id).orElse(null);
        if (dish == null || !dish.getSellerId().equals(sellerId)) {
            throw new RuntimeException("菜品不存在");
        }

        // 记录原分类ID和状态，用于清除缓存
        Long categoryId = dish.getCategory().getId();
        Integer oldStatus = dish.getStatus();

        // 更新状态
        dish.setStatus(status);
        dish.setUpdateTime(new Date());
        dish.setUpdateUser(operatorId);

        // 保存更新
        dishRepository.save(dish);

        // 如果菜品停售，将包含该菜品的套餐也停售
        if (status == 0 && oldStatus == 1) {
            stopSetmealsContainingDish(id, operatorId);
        }

        // 清除相关缓存
        try {
            cacheService.clearDishCache("category_" + categoryId);
            cacheService.clearDishCache("category_" + categoryId + "_status_" + oldStatus);
            cacheService.clearDishCache("category_" + categoryId + "_status_" + status);
            cacheService.clearDishCache("status_" + oldStatus);
            cacheService.clearDishCache("status_" + status);
            cacheService.clearDishCache("dish_" + id);
            cacheService.clearDishCache("onsale_dishes_seller_" + sellerId);
            cacheService.clearDishCache("all_dishes_seller_" + sellerId);
        } catch (Exception e) {
            // Redis操作失败，不影响菜品状态更新
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }

    /**
     * 批量更新菜品状态
     * @param ids 菜品ID列表
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 是否更新成功
     */
    @Transactional
    public boolean batchUpdateDishStatus(List<Long> ids, Integer status, Long operatorId, Long sellerId) {
        if (ids == null || ids.isEmpty()) {
            return true;
        }
        for (Long id : ids) {
            Dish dish = dishRepository.findById(id).orElse(null);
            if (dish != null && dish.getSellerId().equals(sellerId)) {
                updateDishStatus(id, status, operatorId, sellerId);
            }
        }
        return true;
    }

    /**
     * 上传菜品图片
     * @param file 图片文件
     * @return 图片路径
     */
    public String uploadImage(MultipartFile file) {
        // 调用专门的菜品图片上传服务
        return fileUploadService.uploadDishImage(file);
    }

    /**
     * 获取在售菜品列表（用户端使用）
     * @param sellerId 商家ID
     * @return 在售菜品列表
     */
    public List<DishDTO> getOnSaleDishes(Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedDishes = cacheService.getDishCache("onsale_dishes_seller_" + sellerId);
            if (cachedDishes != null && cachedDishes instanceof List) {
                @SuppressWarnings("unchecked")
                List<DishDTO> cachedList = (List<DishDTO>) cachedDishes;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis 操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        List<Dish> dishes = dishRepository.findBuyerVisibleOnSale(sellerId);
        List<DishDTO> dishDTOs = new ArrayList<>();
        
        // 转换为DTO对象，避免循环引用
        for (Dish dish : dishes) {
            // 初始化口味集合（避免懒加载问题）
            if (dish.getFlavors() != null) {
                dish.getFlavors().size();
            }
            dishDTOs.add(convertToDTO(dish));
        }
        
        // 按sort字段排序
        dishDTOs.sort((a, b) -> (a.getSort() == null ? 0 : a.getSort()) - (b.getSort() == null ? 0 : b.getSort()));
        
        // 存入缓存
        try {
            cacheService.cacheDish("onsale_dishes_seller_" + sellerId, dishDTOs);
        } catch (Exception e) {
            // Redis操作失败，不影响数据获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }
        
        return dishDTOs;
    }

    /**
     * 获取所有菜品列表
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    public List<DishDTO> getAllDishes(Long sellerId) {
        // 先从缓存中获取
        try {
            Object cachedDishes = cacheService.getDishCache("all_dishes_seller_" + sellerId);
            if (cachedDishes != null && cachedDishes instanceof List) {
                @SuppressWarnings("unchecked")
                List<DishDTO> cachedList = (List<DishDTO>) cachedDishes;
                return cachedList;
            }
        } catch (Exception e) {
            // Redis 操作失败，直接从数据库获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        List<Dish> dishes = dishRepository.findBySellerIdOrderBySortAsc(sellerId);
        List<DishDTO> dishDTOs = new ArrayList<>();
        
        // 转换为DTO对象，避免循环引用
        for (Dish dish : dishes) {
            // 初始化口味集合（避免懒加载问题）
            if (dish.getFlavors() != null) {
                dish.getFlavors().size();
            }
            dishDTOs.add(convertToDTO(dish));
        }
        
        // 按sort字段排序
        dishDTOs.sort((a, b) -> (a.getSort() == null ? 0 : a.getSort()) - (b.getSort() == null ? 0 : b.getSort()));
        
        // 存入缓存
        try {
            cacheService.cacheDish("all_dishes_seller_" + sellerId, dishDTOs);
        } catch (Exception e) {
            // Redis操作失败，不影响数据获取
            System.err.println("Redis operation failed: " + e.getMessage());
        }
        
        return dishDTOs;
    }

    /**
     * 保存菜品排序
     * @param dishList 菜品列表
     * @param sellerId 商家ID
     * @return 是否保存成功
     */
    @Transactional
    public boolean saveDishSort(List<Map<String, Object>> dishList, Long sellerId) {
        for (Map<String, Object> item : dishList) {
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

            Dish dish = dishRepository.findById(id).orElse(null);
            if (dish != null && dish.getSellerId().equals(sellerId)) {
                dish.setSort(sort);
                dish.setSortCategory(sortCategory);
                dish.setUpdateTime(new Date());
                dishRepository.save(dish);
            }
        }

        try {
            cacheService.clearDishCache();
        } catch (Exception e) {
            System.err.println("Redis operation failed: " + e.getMessage());
        }

        return true;
    }
}
