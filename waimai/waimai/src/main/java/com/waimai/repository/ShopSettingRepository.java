package com.waimai.repository;

import com.waimai.entity.ShopSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * 店铺设置Repository接口
 */
@Repository
public interface ShopSettingRepository extends JpaRepository<ShopSetting, Long> {

    /**
     * 根据商家用户ID获取店铺设置
     * @param sellerId 商家用户ID
     * @return 店铺设置
     */
    ShopSetting findBySellerId(Long sellerId);

    /**
     * 根据状态获取店铺设置列表
     * @param status 状态
     * @return 店铺设置列表
     */
    List<ShopSetting> findAllByStatusOrderByIdAsc(Integer status);

    @Query("SELECT s FROM ShopSetting s WHERE s.status = 1 AND (s.auditStatus IS NULL OR s.auditStatus = 1) ORDER BY s.id ASC")
    List<ShopSetting> findAllApprovedForBuyers();

    List<ShopSetting> findAllByAuditStatusOrderByIdAsc(Integer auditStatus);
}
