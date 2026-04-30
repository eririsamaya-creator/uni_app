package com.waimai.service;

import com.waimai.dto.RiderOrderViewDto;
import com.waimai.entity.Address;
import com.waimai.util.CampusDormGeo;
import com.waimai.entity.Order;
import com.waimai.entity.OrderDetail;
import com.waimai.entity.ShopSetting;
import com.waimai.entity.User;
import com.waimai.repository.AddressRepository;
import com.waimai.repository.OrderRepository;
import com.waimai.repository.ShopSettingRepository;
import com.waimai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务类
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ShopSettingRepository shopSettingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserService userService;

    /**
     * 创建订单
     * @param order 订单信息
     * @param orderDetails 订单详情
     * @return 创建的订单
     */
    @Transactional
    public Order createOrder(Order order, List<OrderDetail> orderDetails) {
        // 从前端扁平字段绑定买家、卖家（Order 实体无 userId/sellerId 列）
        if (order.getRequestUserId() != null) {
            order.setUser(userRepository.findById(order.getRequestUserId())
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在")));
        }
        if (order.getRequestSellerId() != null) {
            order.setSeller(userRepository.findById(order.getRequestSellerId())
                    .orElseThrow(() -> new IllegalArgumentException("商家不存在")));
        }
        // 避免用 JSON 反序列化的“残缺”Address 做 merge 把 status 等列更新为 null
        if (order.getAddress() != null && order.getAddress().getId() != null) {
            order.setAddress(addressRepository.findById(order.getAddress().getId())
                    .orElseThrow(() -> new IllegalArgumentException("收货地址不存在")));
        }
        if (order.getStatus() == null) {
            order.setStatus(1);
        }

        // 生成订单号
        String orderNumber = generateOrderNumber();
        order.setOrderNumber(orderNumber);

        // 设置订单时间
        Date now = new Date();
        order.setOrderTime(now);
        order.setPaymentStatus(0); // 初始支付状态为未支付

        // 设置订单详情的双向关联
        if (orderDetails != null && !orderDetails.isEmpty()) {
            order.setOrderDetails(orderDetails);
            for (OrderDetail detail : orderDetails) {
                detail.setOrder(order);
            }
        }

        // 保存订单（级联保存订单详情）
        Order savedOrder = orderRepository.save(order);
        fillShopName(savedOrder);
        return savedOrder;
    }

    private void fillShopName(Order order) {
        if (order == null) {
            return;
        }
        User seller = order.getSeller();
        if (seller == null || seller.getId() == null) {
            return;
        }
        ShopSetting shop = shopSettingRepository.findBySellerId(seller.getId());
        if (shop != null && shop.getName() != null && !shop.getName().isBlank()) {
            order.setShopName(shop.getName());
        } else if (seller.getNickname() != null && !seller.getNickname().isBlank()) {
            order.setShopName(seller.getNickname());
        } else if (seller.getUsername() != null) {
            order.setShopName(seller.getUsername());
        }
    }

    private void fillShopName(java.util.List<Order> orders) {
        if (orders == null) {
            return;
        }
        for (Order o : orders) {
            fillShopName(o);
        }
    }

    /**
     * 更新订单
     * @param order 订单信息
     * @return 更新后的订单
     */
    @Transactional
    public Order updateOrder(Order order) {
        Order existingOrder = orderRepository.findById(order.getId()).orElse(null);
        if (existingOrder == null) {
            throw new RuntimeException("订单不存在");
        }

        // 更新订单信息
        existingOrder.setStatus(order.getStatus());
        existingOrder.setPaymentMethod(order.getPaymentMethod());
        existingOrder.setPaymentStatus(order.getPaymentStatus());
        existingOrder.setRemark(order.getRemark());

        // 更新时间字段
        if (order.getPaymentTime() != null) {
            existingOrder.setPaymentTime(order.getPaymentTime());
        }
        if (order.getAcceptTime() != null) {
            existingOrder.setAcceptTime(order.getAcceptTime());
        }
        if (order.getDeliveryTime() != null) {
            existingOrder.setDeliveryTime(order.getDeliveryTime());
        }
        if (order.getCompleteTime() != null) {
            existingOrder.setCompleteTime(order.getCompleteTime());
        }
        if (order.getCancelTime() != null) {
            existingOrder.setCancelTime(order.getCancelTime());
            existingOrder.setCancelReason(order.getCancelReason());
        }

        // 保存更新
        return orderRepository.save(existingOrder);
    }

    /**
     * 删除订单
     * @param id 订单ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteOrder(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 删除订单
        orderRepository.delete(order);
        return true;
    }

    /**
     * 根据ID获取订单
     * @param id 订单ID
     * @return 订单对象
     */
    @Transactional(readOnly = true, propagation = Propagation.SUPPORTS)
    public Order getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null) {
            touchOrderGraph(order);
        }
        fillShopName(order);
        enrichForBuyerMap(order);
        return order;
    }

    private void touchOrderGraph(Order order) {
        if (order.getOrderDetails() != null) {
            order.getOrderDetails().size();
        }
        if (order.getAddress() != null) {
            order.getAddress().getDetail();
        }
        if (order.getSeller() != null) {
            order.getSeller().getUsername();
        }
        if (order.getRider() != null) {
            User r = order.getRider();
            r.getId();
            r.getRiderLat();
            r.getRiderLng();
        }
    }

    private void enrichForBuyerMap(Order order) {
        if (order == null) {
            return;
        }
        if (order.getSeller() != null) {
            ShopSetting shop = shopSettingRepository.findBySellerId(order.getSeller().getId());
            if (shop != null) {
                order.setMapShopLatitude(shop.getLatitude());
                order.setMapShopLongitude(shop.getLongitude());
                String canteen = shop.getCanteenAddress();
                order.setMapShopPickupAddress(
                        canteen != null && !canteen.isBlank() ? canteen : shop.getGeoAddress());
            }
        }
        if (order.getRider() != null) {
            User rider = userRepository.findById(order.getRider().getId()).orElse(order.getRider());
            order.setMapRiderLatitude(rider.getRiderLat());
            order.setMapRiderLongitude(rider.getRiderLng());
        }
    }

    /**
     * 根据订单号获取订单
     * @param orderNumber 订单号
     * @return 订单对象
     */
    public Order getOrderByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    /**
     * 根据用户ID获取订单列表
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> getOrdersByUserId(Long userId, Pageable pageable) {
        Page<Order> page = orderRepository.findByUser_IdOrderByOrderTimeDesc(userId, pageable);
        fillShopName(page.getContent());
        return page;
    }

    /**
     * 根据状态获取订单列表
     * @param status 订单状态
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> getOrdersByStatus(Integer status, Pageable pageable) {
        return orderRepository.findByStatusOrderByOrderTimeDesc(status, pageable);
    }

    /**
     * 根据用户ID和状态获取订单列表
     * @param userId 用户ID
     * @param status 订单状态
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> getOrdersByUserIdAndStatus(Long userId, Integer status, Pageable pageable) {
        Page<Order> page = orderRepository.findByUser_IdAndStatusOrderByOrderTimeDesc(userId, status, pageable);
        fillShopName(page.getContent());
        return page;
    }

    /**
     * 根据订单号模糊查询
     * @param orderNumber 订单号
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> searchOrdersByOrderNumber(String orderNumber, Pageable pageable) {
        return orderRepository.findByOrderNumberContainingOrderByOrderTimeDesc(orderNumber, pageable);
    }

    /**
     * 根据用户ID和订单号模糊查询
     * @param userId 用户ID
     * @param orderNumber 订单号
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> searchOrdersByUserIdAndOrderNumber(Long userId, String orderNumber, Pageable pageable) {
        Page<Order> page = orderRepository.findByUser_IdAndOrderNumberContainingOrderByOrderTimeDesc(userId, orderNumber, pageable);
        fillShopName(page.getContent());
        return page;
    }

    /**
     * 用户订单：按状态 + 订单号模糊查询（分页）
     */
    public Page<Order> getOrdersByUserIdStatusAndOrderNumber(Long userId, Integer status, String orderNumber, Pageable pageable) {
        Page<Order> page = orderRepository.findByUser_IdAndStatusAndOrderNumberContainingOrderByOrderTimeDesc(userId, status, orderNumber, pageable);
        fillShopName(page.getContent());
        return page;
    }

    /**
     * 模糊查询订单
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> searchOrders(String keyword, Pageable pageable) {
        return orderRepository.searchOrders(keyword, pageable);
    }

    /**
     * 商家模糊查询订单
     * @param sellerId 商家ID
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> searchOrdersBySeller(Long sellerId, String keyword, Pageable pageable) {
        return orderRepository.searchOrdersBySeller(sellerId, keyword, pageable);
    }

    /**
     * 生成订单号
     * @return 订单号
     */
    private String generateOrderNumber() {
        // 生成唯一订单号：时间戳 + UUID
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + uuid;
    }

    /**
     * 更新订单状态（通用）
     * 状态：1-待完成，2-待送达，3-待确认，4-已确认，5-已取消
     */
    @Transactional
    public Order updateOrderStatus(Long orderId, Integer status) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setStatus(status);

        Date now = new Date();
        switch (status) {
            case 1:
                break;
            case 2:
                if (order.getAcceptTime() == null) {
                    order.setAcceptTime(now);
                }
                break;
            case 3:
                if (order.getDeliveryTime() == null) {
                    order.setDeliveryTime(now);
                }
                break;
            case 4:
                order.setCompleteTime(now);
                break;
            case 5:
                order.setCancelTime(now);
                break;
            default:
                break;
        }

        Order saved = orderRepository.save(order);
        fillShopName(saved);
        return saved;
    }

    /**
     * 买家确认收货：待确认(3) -> 已确认(4)。兼容历史数据：status=3 且已有完成时间视为已结束。
     */
    @Transactional
    public Order confirmReceiptByUser(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() != null && order.getStatus() == 3 && order.getCompleteTime() != null) {
            return order;
        }
        if (order.getStatus() == null || order.getStatus() != 3) {
            throw new RuntimeException("仅待确认订单可确认收货");
        }
        return updateOrderStatus(orderId, 4);
    }

    /**
     * 骑手接单：待完成(1) -> 待送达(2)
     */
    @Transactional
    public Order acceptOrderByRider(Long orderId, Long riderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new RuntimeException("仅待接单订单可接单");
        }
        if (order.getPaymentStatus() == null || order.getPaymentStatus() != 1) {
            throw new RuntimeException("订单未支付，无法接单");
        }
        if (order.getRider() != null) {
            throw new RuntimeException("订单已被其他骑手接单");
        }
        long active = orderRepository.countByRider_IdAndStatusIn(riderId, List.of(2, 6));
        if (active >= 15) {
            throw new RuntimeException("进行中订单已达15单上限，请先完成配送再接单");
        }
        User rider = userRepository.findById(riderId).orElseThrow(() -> new RuntimeException("骑手不存在"));
        order.setRider(rider);
        return updateOrderStatus(orderId, 2);
    }

    /**
     * 骑手确认送达：待送达(2) -> 待确认(3)
     */
    @Transactional
    public Order deliverOrderByRider(Long orderId, Long riderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getRider() == null || !order.getRider().getId().equals(riderId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() == null || (order.getStatus() != 2 && order.getStatus() != 6)) {
            throw new RuntimeException("当前状态不可标记送达");
        }
        return updateOrderStatus(orderId, 3);
    }

    /**
     * 商家标记已出餐（不改变主状态，记录出餐时间）
     */
    @Transactional
    public Order merchantMarkMealReady(Long orderId, Long sellerId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getSeller() == null || !order.getSeller().getId().equals(sellerId)) {
            throw new RuntimeException("无权操作该订单");
        }
        if (order.getStatus() == null || (order.getStatus() != 2 && order.getStatus() != 6)) {
            throw new RuntimeException("仅配送进行中的订单可标记出餐");
        }
        order.setMealReadyTime(new Date());
        Order saved = orderRepository.save(order);
        fillShopName(saved);
        return saved;
    }

    public Page<Order> getUnassignedOrdersForRiders(Pageable pageable) {
        Page<Order> page = orderRepository.findByStatusAndRiderIsNullAndPaymentStatusOrderByOrderTimeDesc(1, 1, pageable);
        fillShopName(page.getContent());
        return page;
    }

    public Page<Order> getOrdersByRiderId(Long riderId, Pageable pageable) {
        Page<Order> page = orderRepository.findByRider_IdOrderByOrderTimeDesc(riderId, pageable);
        fillShopName(page.getContent());
        return page;
    }

    @Transactional
    public void updateRiderLocation(Long riderId, Double lat, Double lng) {
        User rider = userRepository.findById(riderId).orElseThrow(() -> new RuntimeException("用户不存在"));
        rider.setRiderLat(lat);
        rider.setRiderLng(lng);
        rider.setRiderLocTime(new Date());
        userRepository.save(rider);
    }

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param cancelReason 取消原因
     * @return 更新后的订单
     */
    @Transactional
    public Order cancelOrder(Long orderId, String cancelReason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 更新状态为已取消
        order.setStatus(5);
        order.setCancelReason(cancelReason);
        order.setCancelTime(new Date());

        // 保存更新
        return orderRepository.save(order);
    }

    /**
     * 获取所有订单
     * @return 订单列表
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Page<Order> getAllOrdersPaged(Pageable pageable) {
        Page<Order> page = orderRepository.findAll(pageable);
        fillShopName(page.getContent());
        return page;
    }
    
    /**
     * 根据商家ID获取订单列表
     * @param sellerId 商家ID
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> getOrdersBySellerId(Long sellerId, Pageable pageable) {
        Page<Order> page = orderRepository.findBySeller_IdOrderByOrderTimeDesc(sellerId, pageable);
        fillShopName(page.getContent());
        return page;
    }
    
    /**
     * 根据商家ID和状态获取订单列表
     * @param sellerId 商家ID
     * @param status 订单状态
     * @param pageable 分页参数
     * @return 订单列表
     */
    public Page<Order> getOrdersBySellerIdAndStatus(Long sellerId, Integer status, Pageable pageable) {
        Page<Order> page = orderRepository.findBySeller_IdAndStatusOrderByOrderTimeDesc(sellerId, status, pageable);
        fillShopName(page.getContent());
        return page;
    }

    /**
     * 自动确认收货：将超过指定时间未确认收货的订单自动确认为已完成
     * @param hours 超时时间（小时）
     * @return 自动确认收货的订单数量
     */
    @Transactional
    public int autoConfirmReceipt(int hours) {
        // 计算超时时间点
        Date now = new Date();
        long timeoutMillis = hours * 60 * 60 * 1000L;
        Date beforeTime = new Date(now.getTime() - timeoutMillis);

        // 待确认(3)：送达时间为空时用接单/下单时间作为超时起点
        List<Order> orders = orderRepository.findPendingReceiptBefore(3, beforeTime);

        int count = 0;
        for (Order order : orders) {
            updateOrderStatus(order.getId(), 4);
            count++;
        }

        return count;
    }

    /**
     * 模拟支付成功（小程序无真实支付时调用）
     */
    @Transactional
    public Order payOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权支付该订单");
        }
        if (order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
            fillShopName(order);
            enrichForBuyerMap(order);
            return order;
        }
        order.setPaymentStatus(1);
        order.setPaymentTime(new Date());
        Order saved = orderRepository.save(order);
        fillShopName(saved);
        enrichForBuyerMap(saved);
        return saved;
    }

    /**
     * 接单后超过指定小时仍未送达，标记为配送超时(6)
     */
    @Transactional
    public int markDeliveryOverdue(int hoursPastAccept) {
        Date deadline = new Date(System.currentTimeMillis() - (long) hoursPastAccept * 60 * 60 * 1000);
        List<Order> list = orderRepository.findDeliveringAcceptedBefore(deadline);
        int n = 0;
        for (Order o : list) {
            if (o.getStatus() != null && o.getStatus() == 2) {
                o.setStatus(6);
                orderRepository.save(o);
                n++;
            }
        }
        return n;
    }

    /**
     * 骑手可见的订单详情（待接单池任意骑手可看；已接单仅本骑手）
     * 须使用 REQUIRED：无外层事务时 SUPPORTS 不开启会话，会触发 orderDetails 懒加载异常。
     */
    @Transactional(readOnly = true)
    public RiderOrderViewDto buildRiderOrderView(Long orderId, Long riderId) {
        if (riderId == null || !userService.userHasRole(riderId, "RIDER")) {
            throw new RuntimeException("需要骑手身份");
        }
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        touchOrderGraph(order);
        boolean openPool = order.getStatus() != null && order.getStatus() == 1 && order.getRider() == null;
        boolean mine = order.getRider() != null && order.getRider().getId().equals(riderId);
        if (!openPool && !mine) {
            throw new RuntimeException("无权查看该订单");
        }
        if (openPool && (order.getPaymentStatus() == null || order.getPaymentStatus() != 1)) {
            throw new RuntimeException("无权查看该订单");
        }
        RiderOrderViewDto dto = new RiderOrderViewDto();
        dto.setOrderId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        Address addr = order.getAddress();
        if (addr != null) {
            dto.setRecipientName(addr.getName());
            dto.setRecipientPhone(addr.getPhone());
            dto.setAddressText(formatAddressLine(addr));
            if (addr.getLatitude() != null && addr.getLongitude() != null) {
                dto.setDeliveryLatitude(addr.getLatitude());
                dto.setDeliveryLongitude(addr.getLongitude());
            } else {
                double[] est = CampusDormGeo.resolveLngLatFromDetail(addr.getDetail());
                if (est != null) {
                    dto.setDeliveryLatitude(est[0]);
                    dto.setDeliveryLongitude(est[1]);
                }
            }
        }
        fillShopName(order);
        dto.setShopName(order.getShopName() != null ? order.getShopName() : "商家");
        if (order.getSeller() != null) {
            ShopSetting shop = shopSettingRepository.findBySellerId(order.getSeller().getId());
            if (shop != null) {
                String c = shop.getCanteenAddress();
                dto.setShopCanteenAddress(c != null && !c.isBlank() ? c : shop.getGeoAddress());
                dto.setShopLatitude(shop.getLatitude());
                dto.setShopLongitude(shop.getLongitude());
            }
        }
        if (order.getRider() != null) {
            User r = order.getRider();
            dto.setRiderLatitude(r.getRiderLat());
            dto.setRiderLongitude(r.getRiderLng());
        }
        if (order.getOrderDetails() != null) {
            for (OrderDetail d : order.getOrderDetails()) {
                RiderOrderViewDto.Line line = new RiderOrderViewDto.Line();
                line.setName(d.getName());
                line.setNumber(d.getNumber());
                line.setType(d.getDish() != null ? "dish" : (d.getSetmeal() != null ? "setmeal" : "item"));
                dto.getLines().add(line);
            }
        }
        return dto;
    }

    private static String formatAddressLine(Address addr) {
        if (addr == null) {
            return "";
        }
        return (addr.getProvince() != null ? addr.getProvince() : "")
                + (addr.getCity() != null ? addr.getCity() : "")
                + (addr.getDistrict() != null ? addr.getDistrict() : "")
                + (addr.getDetail() != null ? addr.getDetail() : "");
    }
}
