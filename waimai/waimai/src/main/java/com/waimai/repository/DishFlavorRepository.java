package com.waimai.repository;

import com.waimai.entity.DishFlavor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 菜品口味Repository接口
 */
@Repository
public interface DishFlavorRepository extends JpaRepository<DishFlavor, Long> {

    /**
     * 根据菜品ID删除所有口味
     * @param dishId 菜品ID
     */
    void deleteByDishId(Long dishId);

    /**
     * 根据菜品ID获取所有口味
     * @param dishId 菜品ID
     * @return 口味列表
     */
    List<DishFlavor> findByDishId(Long dishId);
}
