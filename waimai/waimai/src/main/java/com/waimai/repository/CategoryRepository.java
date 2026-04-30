package com.waimai.repository;

import com.waimai.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 分类Repository接口
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 根据分类类型查找分类列表
     * @param type 分类类型：1-菜品分类，2-套餐分类
     * @return 分类列表
     */
    List<Category> findByTypeOrderBySortAsc(Integer type);

    /**
     * 根据分类名称查找分类
     * @param name 分类名称
     * @return 分类对象
     */
    Category findByName(String name);

    /**
     * 根据分类类型和状态查找分类列表
     * @param type 分类类型
     * @param status 状态：0-禁用，1-启用
     * @return 分类列表
     */
    List<Category> findByTypeAndStatusOrderBySortAsc(Integer type, Integer status);

    /**
     * 根据分类类型和商家ID查找分类列表
     * @param type 分类类型
     * @param sellerId 商家ID
     * @return 分类列表
     */
    List<Category> findByTypeAndSellerIdOrderBySortAsc(Integer type, Long sellerId);

    /**
     * 根据分类类型、状态和商家ID查找分类列表
     * @param type 分类类型
     * @param status 状态：0-禁用，1-启用
     * @param sellerId 商家ID
     * @return 分类列表
     */
    List<Category> findByTypeAndStatusAndSellerIdOrderBySortAsc(Integer type, Integer status, Long sellerId);

    /**
     * 根据名称和商家ID查找分类
     * @param name 分类名称
     * @param sellerId 商家ID
     * @return 分类对象
     */
    Category findByNameAndSellerId(String name, Long sellerId);

    /**
     * 根据商家ID查找所有分类
     * @param sellerId 商家ID
     * @return 分类列表
     */
    List<Category> findBySellerIdOrderBySortAsc(Long sellerId);

    List<Category> findByReviewStatusOrderByUpdateTimeDesc(Integer reviewStatus);

    List<Category> findByTypeAndSellerIdAndStatusAndReviewStatusOrderBySortAsc(
            Integer type, Long sellerId, Integer status, Integer reviewStatus);
}
