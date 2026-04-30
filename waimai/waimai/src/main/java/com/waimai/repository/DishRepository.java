package com.waimai.repository;

import com.waimai.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 菜品Repository接口
 */
@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {

    /** 审核等场景需带出分类，避免懒加载未初始化导致 flush 时 category_id 被写成 NULL */
    @Query("SELECT d FROM Dish d JOIN FETCH d.category WHERE d.id = :id")
    Optional<Dish> findByIdFetchingCategory(@Param("id") Long id);

    /**
     * 根据分类ID获取菜品列表
     * @param categoryId 分类ID
     * @return 菜品列表
     */
    List<Dish> findByCategoryIdOrderBySortAsc(Long categoryId);

    /**
     * 根据分类ID和状态获取菜品列表
     * @param categoryId 分类ID
     * @param status 状态：0-停售，1-起售
     * @return 菜品列表
     */
    List<Dish> findByCategoryIdAndStatusOrderBySortAsc(Long categoryId, Integer status);

    /**
     * 根据状态获取菜品列表
     * @param status 状态：0-停售，1-起售
     * @return 菜品列表
     */
    List<Dish> findByStatusOrderBySortAsc(Integer status);

    /**
     * 根据菜品名称模糊查询
     * @param name 菜品名称
     * @return 菜品列表
     */
    List<Dish> findByNameContaining(String name);

    /**
     * 根据分类ID和商家ID获取菜品列表
     * @param categoryId 分类ID
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    List<Dish> findByCategoryIdAndSellerIdOrderBySortAsc(Long categoryId, Long sellerId);

    /**
     * 根据分类ID、状态和商家ID获取菜品列表
     * @param categoryId 分类ID
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    List<Dish> findByCategoryIdAndStatusAndSellerIdOrderBySortAsc(Long categoryId, Integer status, Long sellerId);

    /**
     * 根据状态和商家ID获取菜品列表
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    List<Dish> findByStatusAndSellerIdOrderBySortAsc(Integer status, Long sellerId);

    /**
     * 根据菜品名称模糊查询和商家ID获取菜品列表
     * @param name 菜品名称
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    List<Dish> findByNameContainingAndSellerId(String name, Long sellerId);

    /**
     * 买家可见的在售菜品：起售且平台商品审核为已通过（review_status = 1）
     */
    @Query("SELECT d FROM Dish d JOIN d.category c WHERE d.sellerId = :sellerId AND d.status = 1 "
            + "AND d.reviewStatus = 1 "
            + "AND c.reviewStatus = 1 AND c.status = 1 "
            + "AND (d.sortCategory IS NULL OR EXISTS (SELECT 1 FROM SortCategory sc WHERE sc.id = d.sortCategory "
            + "AND sc.sellerId = d.sellerId AND sc.reviewStatus = 1)) "
            + "ORDER BY d.sort ASC")
    List<Dish> findBuyerVisibleOnSale(@Param("sellerId") Long sellerId);

    @Query("SELECT d FROM Dish d WHERE d.reviewStatus = 0 ORDER BY d.updateTime DESC")
    List<Dish> findPendingReview();

    /**
     * 根据商家ID获取所有菜品列表
     * @param sellerId 商家ID
     * @return 菜品列表
     */
    List<Dish> findBySellerIdOrderBySortAsc(Long sellerId);
}
