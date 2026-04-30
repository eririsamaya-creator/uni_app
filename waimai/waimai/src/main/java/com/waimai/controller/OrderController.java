package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.common.PageResult;
import com.waimai.entity.Order;
import com.waimai.entity.OrderDetail;
import com.waimai.service.OrderFeedbackService;
import com.waimai.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器类
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderFeedbackService orderFeedbackService;

    /**
     * 创建订单
     * @param order 订单信息（包含 orderDetails）
     * @return 创建结果
     */
    @PostMapping("/create")
    public Result<?> createOrder(@RequestBody Order order) {
        try {
            List<OrderDetail> orderDetails = order.getOrderDetails();
            Order createdOrder = orderService.createOrder(order, orderDetails);
            return Result.success(createdOrder);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    /** 模拟支付成功（小程序端支付完成页调用） */
    @PostMapping("/pay/{orderId}")
    public Result<?> payOrder(@PathVariable Long orderId, @RequestParam Long userId) {
        try {
            return Result.success(orderService.payOrder(orderId, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 骑手可见的订单详情 */
    @GetMapping("/rider-view/{orderId}")
    public Result<?> riderOrderView(@PathVariable Long orderId, @RequestParam Long riderId) {
        try {
            return Result.success(orderService.buildRiderOrderView(orderId, riderId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 买家提交订单问题反馈 */
    @PostMapping("/feedback")
    public Result<?> submitOrderFeedback(@RequestBody OrderFeedbackRequest body) {
        try {
            return Result.success(orderFeedbackService.submit(body.getUserId(), body.getOrderId(), body.getContent()));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    public static class OrderFeedbackRequest {
        private Long userId;
        private Long orderId;
        private String content;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    /**
     * 更新订单
     * @param order 订单信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateOrder(@RequestBody Order order) {
        try {
            Order updatedOrder = orderService.updateOrder(order);
            return Result.success(updatedOrder);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除订单
     * @param id 订单ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteOrder(@PathVariable Long id) {
        try {
            boolean result = orderService.deleteOrder(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取订单详情
     * @param id 订单ID
     * @return 订单信息
     */
    @GetMapping("/get/{id}")
    public Result<?> getOrderById(@PathVariable Long id, @RequestParam(required = false) Long userId) {
        try {
            Order order = orderService.getOrderById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            if (userId != null && (order.getUser() == null || !order.getUser().getId().equals(userId))) {
                return Result.error("无权查看该订单");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 买家确认收货
     */
    @PutMapping("/confirm/{orderId}")
    public Result<?> confirmReceipt(@PathVariable Long orderId, @RequestParam Long userId) {
        try {
            Order updated = orderService.confirmReceiptByUser(orderId, userId);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 商家标记已出餐（订单处于待送达时）
     */
    @PutMapping("/merchant/{orderId}/meal-ready")
    public Result<?> merchantMealReady(@PathVariable Long orderId, @RequestParam Long sellerId) {
        try {
            return Result.success(orderService.merchantMarkMealReady(orderId, sellerId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据订单号获取订单
     * @param orderNumber 订单号
     * @return 订单信息
     */
    @GetMapping("/get/number/{orderNumber}")
    public Result<?> getOrderByOrderNumber(@PathVariable String orderNumber) {
        try {
            Order order = orderService.getOrderByOrderNumber(orderNumber);
            if (order == null) {
                return Result.error("订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据用户ID获取订单列表（分页）
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/user/{userId}")
    public Result<?> getOrdersByUserId(@PathVariable Long userId, 
                                      @RequestParam(defaultValue = "1") Integer page, 
                                      @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders = orderService.getOrdersByUserId(userId, pageable);
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据状态获取订单列表（分页）
     * @param status 订单状态
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/status/{status}")
    public Result<?> getOrdersByStatus(@PathVariable Integer status, 
                                      @RequestParam(defaultValue = "1") Integer page, 
                                      @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders = orderService.getOrdersByStatus(status, pageable);
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据用户ID和状态获取订单列表（分页）
     * @param userId 用户ID
     * @param status 订单状态
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/user/{userId}/status/{status}")
    public Result<?> getOrdersByUserIdAndStatus(@PathVariable Long userId, 
                                              @PathVariable Integer status, 
                                              @RequestParam(defaultValue = "1") Integer page, 
                                              @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders = orderService.getOrdersByUserIdAndStatus(userId, status, pageable);
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 模糊查询订单（分页）
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/search")
    public Result<?> searchOrders(@RequestParam String keyword, 
                                 @RequestParam(defaultValue = "1") Integer page, 
                                 @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders = orderService.searchOrders(keyword, pageable);
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据订单号模糊查询（分页）
     * @param orderNumber 订单号
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/search/number")
    public Result<?> searchOrdersByOrderNumber(@RequestParam String orderNumber, 
                                             @RequestParam(defaultValue = "1") Integer page, 
                                             @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders = orderService.searchOrdersByOrderNumber(orderNumber, pageable);
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 商家搜索订单
     * @param sellerId 商家ID
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/seller/search")
    public Result<?> searchSellerOrders(@RequestParam Long sellerId,
                                       @RequestParam String keyword,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders = orderService.searchOrdersBySeller(sellerId, keyword, pageable);
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新订单状态
     * @param orderId 订单ID
     * @param status 订单状态
     * @return 更新结果
     */
    @PutMapping("/status/{orderId}")
    public Result<?> updateOrderStatus(@PathVariable Long orderId, @RequestParam Integer status) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(orderId, status);
            return Result.success(updatedOrder);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param cancelReason 取消原因
     * @return 取消结果
     */
    @PutMapping("/cancel/{orderId}")
    public Result<?> cancelOrder(@PathVariable Long orderId, @RequestParam String cancelReason) {
        try {
            Order updatedOrder = orderService.cancelOrder(orderId, cancelReason);
            return Result.success(updatedOrder);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取订单列表（用户端）
     * @param userId 用户 ID
     * @param status 订单状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/list")
    public Result<?> getOrderList(@RequestParam Long userId,
                                 @RequestParam(required = false) Integer status,
                                 @RequestParam(required = false) String orderNumber,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders;
            String numberKeyword = orderNumber != null ? orderNumber.trim() : "";
            boolean hasNumber = !numberKeyword.isEmpty();

            if (hasNumber && status != null) {
                orders = orderService.getOrdersByUserIdStatusAndOrderNumber(userId, status, numberKeyword, pageable);
            } else if (hasNumber) {
                orders = orderService.searchOrdersByUserIdAndOrderNumber(userId, numberKeyword, pageable);
            } else if (status != null) {
                orders = orderService.getOrdersByUserIdAndStatus(userId, status, pageable);
            } else {
                orders = orderService.getOrdersByUserId(userId, pageable);
            }

            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 管理员获取订单列表（兼容旧接口）
     * @return 订单列表
     */
    @GetMapping("/admin/order/list")
    public Result<?> getAdminOrderListCompat() {
        return getAdminOrderList();
    }
    
    /**
     * 获取所有订单列表（管理员）
     * @return 订单列表
     */
    @GetMapping("/order/admin/list")
    public Result<?> getAdminOrderList() {
        try {
            List<Order> orders = orderService.getAllOrders();
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 商家获取订单列表
     * @param sellerId 商家 ID
     * @param status 订单状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 订单列表
     */
    @GetMapping("/seller/list")
    public Result<?> getSellerOrderList(@RequestParam Long sellerId,
                                       @RequestParam(required = false) Integer status,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Order> orders;
            
            if (status != null) {
                orders = orderService.getOrdersBySellerIdAndStatus(sellerId, status, pageable);
            } else {
                orders = orderService.getOrdersBySellerId(sellerId, pageable);
            }
            
            PageResult<Order> pageResult = new PageResult<>(orders.getTotalElements(), orders.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
