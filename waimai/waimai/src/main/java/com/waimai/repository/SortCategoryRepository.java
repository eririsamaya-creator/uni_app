package com.waimai.repository;

import com.waimai.entity.SortCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 商品排序分类仓库
 */
@Repository
public interface SortCategoryRepository extends JpaRepository<SortCategory, Long> {
    // 按排序字段升序查询所有分类
    List<SortCategory> findAllByOrderBySortAsc();
    
    // 按商家ID和排序字段升序查询分类
    List<SortCategory> findBySellerIdOrderBySortAsc(Long sellerId);
    
    // 按名称和商家ID查询分类
    SortCategory findByNameAndSellerId(String name, Long sellerId);

    List<SortCategory> findBySellerIdAndReviewStatusOrderBySortAsc(Long sellerId, Integer reviewStatus);

    List<SortCategory> findByReviewStatusOrderByUpdateTimeDesc(Integer reviewStatus);

    List<SortCategory> findBySellerIdOrderByUpdateTimeDesc(Long sellerId);
}