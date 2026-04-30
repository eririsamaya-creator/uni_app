package com.waimai.repository;

import com.waimai.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 订单详情 Repository
 */
@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
}
