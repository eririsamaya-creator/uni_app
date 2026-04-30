package com.waimai.repository;

import com.waimai.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 订单Repository接口
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 根据用户ID获取订单列表
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findByUser_IdOrderByOrderTimeDesc(Long userId, Pageable pageable);

    /**
     * 根据订单状态获取订单列表
     * @param status 订单状态
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findByStatusOrderByOrderTimeDesc(Integer status, Pageable pageable);

    /**
     * 根据用户ID和订单状态获取订单列表
     * @param userId 用户ID
     * @param status 订单状态
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findByUser_IdAndStatusOrderByOrderTimeDesc(Long userId, Integer status, Pageable pageable);

    /**
     * 根据订单号模糊查询
     * @param orderNumber 订单号
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findByOrderNumberContainingOrderByOrderTimeDesc(String orderNumber, Pageable pageable);

    /**
     * 根据用户ID和订单号模糊查询
     * @param userId 用户ID
     * @param orderNumber 订单号
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findByUser_IdAndOrderNumberContainingOrderByOrderTimeDesc(Long userId, String orderNumber, Pageable pageable);

    /**
     * 根据用户ID、订单状态、订单号（模糊）分页查询
     */
    Page<Order> findByUser_IdAndStatusAndOrderNumberContainingOrderByOrderTimeDesc(Long userId, Integer status, String orderNumber, Pageable pageable);

    /**
     * 根据订单号获取订单
     * @param orderNumber 订单号
     * @return 订单对象
     */
    Order findByOrderNumber(String orderNumber);

    /**
     * 模糊查询订单
     * @param keyword 关键词（订单号、用户姓名、手机号等）
     * @param pageable 分页参数
     * @return 订单列表
     */
    @Query(value = "SELECT o FROM Order o WHERE o.orderNumber LIKE %:keyword% OR o.user.username LIKE %:keyword% OR o.address.name LIKE %:keyword% OR o.address.phone LIKE %:keyword% ORDER BY o.orderTime DESC",
            countQuery = "SELECT COUNT(o) FROM Order o WHERE o.orderNumber LIKE %:keyword% OR o.user.username LIKE %:keyword% OR o.address.name LIKE %:keyword% OR o.address.phone LIKE %:keyword%")
    Page<Order> searchOrders(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 商家模糊查询订单
     * @param sellerId 商家ID
     * @param keyword 关键词（订单号、用户姓名、手机号等）
     * @param pageable 分页参数
     * @return 订单列表
     */
    @Query(value = "SELECT o FROM Order o WHERE o.seller.id = :sellerId AND (o.orderNumber LIKE %:keyword% OR o.user.username LIKE %:keyword% OR o.address.name LIKE %:keyword% OR o.address.phone LIKE %:keyword%) ORDER BY o.orderTime DESC",
            countQuery = "SELECT COUNT(o) FROM Order o WHERE o.seller.id = :sellerId AND (o.orderNumber LIKE %:keyword% OR o.user.username LIKE %:keyword% OR o.address.name LIKE %:keyword% OR o.address.phone LIKE %:keyword%)")
    Page<Order> searchOrdersBySeller(@Param("sellerId") Long sellerId, @Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据商家ID获取订单列表
     * @param sellerId 商家ID
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findBySeller_IdOrderByOrderTimeDesc(Long sellerId, Pageable pageable);
    
    /**
     * 根据商家ID和状态获取订单列表
     * @param sellerId 商家ID
     * @param status 订单状态
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<Order> findBySeller_IdAndStatusOrderByOrderTimeDesc(Long sellerId, Integer status, Pageable pageable);

    /**
     * 查询超过指定时间仍处于待收货的订单（用于自动确认收货）
     * 使用 COALESCE(acceptTime, orderTime)：接单时间缺失时按下单时间起算，避免 acceptTime 为空时永远匹配不到
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status AND COALESCE(o.deliveryTime, o.acceptTime, o.orderTime) < :beforeTime")
    List<Order> findPendingReceiptBefore(@Param("status") Integer status, @Param("beforeTime") Date beforeTime);

    Page<Order> findByStatusAndRiderIsNullOrderByOrderTimeDesc(Integer status, Pageable pageable);

    /** 待接单池：仅已支付 */
    Page<Order> findByStatusAndRiderIsNullAndPaymentStatusOrderByOrderTimeDesc(
            Integer status, Integer paymentStatus, Pageable pageable);

    Page<Order> findByRider_IdOrderByOrderTimeDesc(Long riderId, Pageable pageable);

    long countByRider_IdAndStatus(Long riderId, Integer status);

    /** 配送中（待送达或已超时未送达）单量，用于接单上限 */
    long countByRider_IdAndStatusIn(Long riderId, Collection<Integer> statuses);

    @Query("SELECT o FROM Order o WHERE o.status = 2 AND o.acceptTime IS NOT NULL AND o.acceptTime < :deadline")
    List<Order> findDeliveringAcceptedBefore(@Param("deadline") Date deadline);

}
