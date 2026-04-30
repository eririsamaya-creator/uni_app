package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 */
@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 订单号
    @Column(name = "order_number", unique = true, nullable = false)
    private String orderNumber;

    // 用户ID
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // 收货地址ID
    @ManyToOne
    @JoinColumn(name = "address_id")
    private Address address;

    // 商家 ID
    @ManyToOne
    @JoinColumn(name = "seller_id")
    private User seller;

    /**
     * 订单状态：1-待完成（待骑手接单），2-待送达（骑手已接单/配送中），3-待确认（待用户确认收货），4-已确认，5-已取消，6-配送超时
     */
    @Column(name = "status", nullable = false)
    private Integer status;

    /** 配送骑手 */
    @ManyToOne
    @JoinColumn(name = "rider_id")
    private User rider;

    /** 商家标记出餐时间 */
    @Column(name = "meal_ready_time")
    private Date mealReadyTime;

    // 订单金额
    @Column(name = "amount", nullable = false)
    private Double amount;

    // 支付方式：1-微信支付，2-支付宝支付
    @Column(name = "payment_method")
    private Integer paymentMethod;

    // 支付状态：0-未支付，1-已支付
    @Column(name = "payment_status")
    private Integer paymentStatus;

    // 下单时间
    @Column(name = "order_time")
    private Date orderTime;

    // 支付时间
    @Column(name = "payment_time")
    private Date paymentTime;

    // 接单时间
    @Column(name = "accept_time")
    private Date acceptTime;

    // 派送时间
    @Column(name = "delivery_time")
    private Date deliveryTime;

    // 完成时间
    @Column(name = "complete_time")
    private Date completeTime;

    // 取消时间
    @Column(name = "cancel_time")
    private Date cancelTime;

    // 取消原因
    @Column(name = "cancel_reason")
    private String cancelReason;

    // 备注
    @Column(name = "remark")
    private String remark;

    /** 店铺名称（接口返回用，来自 shop_setting，非表字段） */
    @Transient
    private String shopName;

    /** 地图：店铺纬度（非表字段） */
    @Transient
    private Double mapShopLatitude;
    /** 地图：店铺经度 */
    @Transient
    private Double mapShopLongitude;
    /** 地图：取餐/食堂说明 */
    @Transient
    private String mapShopPickupAddress;
    /** 地图：骑手纬度 */
    @Transient
    private Double mapRiderLatitude;
    /** 地图：骑手经度 */
    @Transient
    private Double mapRiderLongitude;

    /** 前端 JSON 传入的买家用户 ID，持久化前转换为 user */
    @JsonProperty("userId")
    @Transient
    private Long requestUserId;

    /** 前端 JSON 传入的卖家用户 ID，持久化前转换为 seller */
    @JsonProperty("sellerId")
    @Transient
    private Long requestSellerId;

    // 订单详情
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<OrderDetail> orderDetails;
}
