package com.waimai.repository;

import com.waimai.entity.SellerAuditItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SellerAuditItemRepository extends JpaRepository<SellerAuditItem, Long> {

    List<SellerAuditItem> findBySellerIdOrderByCreateTimeDesc(Long sellerId);

    List<SellerAuditItem> findByStatusOrderByCreateTimeAsc(Integer status);

    List<SellerAuditItem> findByStatusAndBizTypeOrderByCreateTimeAsc(Integer status, String bizType);

    Optional<SellerAuditItem> findFirstBySellerIdAndBizTypeAndRefIdAndStatus(
            Long sellerId, String bizType, Long refId, Integer status);

    @Modifying
    @Query("delete from SellerAuditItem a where a.sellerId = :sellerId and a.bizType = :bizType and a.refId = :refId and a.status = :status")
    int deleteBySellerIdAndBizTypeAndRefIdAndStatus(
            @Param("sellerId") Long sellerId,
            @Param("bizType") String bizType,
            @Param("refId") Long refId,
            @Param("status") Integer status);
}
