package com.waimai.repository;

import com.waimai.entity.SetmealDish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 套餐菜品关联 Repository 接口
 */
@Repository
public interface SetmealDishRepository extends JpaRepository<SetmealDish, Long> {
    
    /**
     * 根据套餐ID删除所有关联菜品
     * @param setmealId 套餐ID
     */
    void deleteBySetmealId(Long setmealId);
    
    /**
     * 根据套餐ID获取所有关联菜品
     * @param setmealId 套餐ID
     * @return 关联菜品列表
     */
    List<SetmealDish> findBySetmealId(Long setmealId);
    
    /**
     * 根据菜品ID查找所有包含该菜品的套餐菜品关联
     * @param dishId 菜品ID
     * @return 套餐菜品关联列表
     */
    @Query("SELECT sd FROM SetmealDish sd LEFT JOIN FETCH sd.setmeal WHERE sd.dish.id = :dishId")
    List<SetmealDish> findByDishId(@Param("dishId") Long dishId);
}
