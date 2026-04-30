package com.waimai.repository;

import com.waimai.entity.Setmeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 套餐 Repository 接口
 */
@Repository
public interface SetmealRepository extends JpaRepository<Setmeal, Long> {

    /**
     * 根据分类 ID 获取套餐列表
     * @param categoryId 分类 ID
     * @return 套餐列表
     */
    List<Setmeal> findByCategoryIdOrderBySortAsc(Long categoryId);

    /**
     * 根据分类 ID 和状态获取套餐列表
     * @param categoryId 分类 ID
     * @param status 状态：0-停售，1-起售
     * @return 套餐列表
     */
    List<Setmeal> findByCategoryIdAndStatusOrderBySortAsc(Long categoryId, Integer status);

    /**
     * 根据状态获取套餐列表
     * @param status 状态：0-停售，1-起售
     * @return 套餐列表
     */
    List<Setmeal> findByStatusOrderBySortAsc(Integer status);

    /**
     * 根据套餐名称模糊查询
     * @param name 套餐名称
     * @return 套餐列表
     */
    List<Setmeal> findByNameContaining(String name);

    /**
     * 根据分类 ID 和商家 ID 获取套餐列表
     * @param categoryId 分类 ID
     * @param sellerId 商家 ID
     * @return 套餐列表
     */
    List<Setmeal> findByCategoryIdAndSellerIdOrderBySortAsc(Long categoryId, Long sellerId);

    /**
     * 根据分类 ID、状态和商家 ID 获取套餐列表
     * @param categoryId 分类 ID
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家 ID
     * @return 套餐列表
     */
    List<Setmeal> findByCategoryIdAndStatusAndSellerIdOrderBySortAsc(Long categoryId, Integer status, Long sellerId);

    /**
     * 根据状态和商家 ID 获取套餐列表
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家 ID
     * @return 套餐列表
     */
    List<Setmeal> findByStatusAndSellerIdOrderBySortAsc(Integer status, Long sellerId);

    /**
     * 根据套餐名称模糊查询和商家 ID 获取套餐列表
     * @param name 套餐名称
     * @param sellerId 商家 ID
     * @return 套餐列表
     */
    List<Setmeal> findByNameContainingAndSellerId(String name, Long sellerId);

    /**
     * 根据商家 ID 获取所有套餐列表
     * @param sellerId 商家 ID
     * @return 套餐列表
     */
    List<Setmeal> findBySellerIdOrderBySortAsc(Long sellerId);

    /**
     * 根据 ID 获取套餐（带关联的菜品）
     * @param id 套餐 ID
     * @return 套餐
     */
    @Query("SELECT s FROM Setmeal s LEFT JOIN FETCH s.category LEFT JOIN FETCH s.setmealDishes sd LEFT JOIN FETCH sd.dish WHERE s.id = :id")
    Optional<Setmeal> findByIdWithSetmealDishes(@Param("id") Long id);

    /** 买家可见在售套餐：起售且 review_status=1（仅明确通过审核的套餐对买家展示） */
    @Query("SELECT s FROM Setmeal s LEFT JOIN s.category c WHERE s.sellerId = :sellerId AND s.status = 1 "
            + "AND s.reviewStatus = 1 "
            + "AND (s.category IS NULL OR (c.reviewStatus = 1 AND c.status = 1)) "
            + "AND (s.sortCategory IS NULL OR EXISTS (SELECT 1 FROM SortCategory sc WHERE sc.id = s.sortCategory "
            + "AND sc.sellerId = s.sellerId AND sc.reviewStatus = 1)) "
            + "ORDER BY s.sort ASC")
    List<Setmeal> findBuyerVisibleOnSale(@Param("sellerId") Long sellerId);

    @Query("SELECT s FROM Setmeal s WHERE s.reviewStatus = 0 ORDER BY s.updateTime DESC")
    List<Setmeal> findPendingReview();
}
