package com.waimai.service;

import com.waimai.dto.OrderFeedbackDetailVo;
import com.waimai.dto.OrderFeedbackListVo;
import com.waimai.entity.Address;
import com.waimai.entity.Order;
import com.waimai.entity.OrderFeedback;
import com.waimai.entity.ShopSetting;
import com.waimai.entity.User;
import com.waimai.repository.OrderFeedbackRepository;
import com.waimai.repository.OrderRepository;
import com.waimai.repository.ShopSettingRepository;
import com.waimai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class OrderFeedbackService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderFeedbackRepository orderFeedbackRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShopSettingRepository shopSettingRepository;

    @Transactional
    public OrderFeedback submit(Long userId, Long orderId, String content) {
        if (content == null || content.isBlank()) {
            throw new RuntimeException("请填写反馈内容");
        }
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权反馈该订单");
        }
        OrderFeedback f = new OrderFeedback();
        f.setOrderId(orderId);
        f.setUserId(userId);
        f.setContent(content.trim());
        f.setCreateTime(new Date());
        return orderFeedbackRepository.save(f);
    }

    public List<OrderFeedback> listAllForAdmin() {
        return orderFeedbackRepository.findAllByOrderByCreateTimeDesc();
    }

    public List<OrderFeedbackListVo> listAllVoForAdmin() {
        List<OrderFeedback> list = orderFeedbackRepository.findAllByOrderByCreateTimeDesc();
        List<OrderFeedbackListVo> out = new ArrayList<>();
        for (OrderFeedback f : list) {
            Order o = orderRepository.findById(f.getOrderId()).orElse(null);
            User u = userRepository.findById(f.getUserId()).orElse(null);
            out.add(new OrderFeedbackListVo(
                    f.getId(),
                    f.getOrderId(),
                    o != null ? o.getOrderNumber() : "—",
                    u != null ? u.getUsername() : "—",
                    f.getContent(),
                    f.getCreateTime()));
        }
        return out;
    }

    @Transactional(readOnly = true)
    public OrderFeedbackDetailVo getDetailForAdmin(Long feedbackId) {
        OrderFeedback f = orderFeedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new RuntimeException("反馈不存在"));
        Order order = orderRepository.findById(f.getOrderId())
                .orElseThrow(() -> new RuntimeException("订单不存在"));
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
            order.getRider().getUsername();
        }
        User buyer = userRepository.findById(f.getUserId()).orElse(null);
        User seller = order.getSeller();
        User rider = order.getRider();

        OrderFeedbackDetailVo vo = new OrderFeedbackDetailVo();
        vo.setFeedbackId(f.getId());
        vo.setFeedbackContent(f.getContent());
        vo.setFeedbackTime(f.getCreateTime());

        vo.setOrderId(order.getId());
        vo.setOrderNumber(order.getOrderNumber());
        vo.setOrderStatus(order.getStatus());
        vo.setPaymentStatus(order.getPaymentStatus());
        vo.setAmount(order.getAmount());
        vo.setOrderTime(order.getOrderTime());
        vo.setAddressSummary(formatAddress(order.getAddress()));

        if (buyer != null) {
            vo.setBuyerId(buyer.getId());
            vo.setBuyerUsername(buyer.getUsername());
            vo.setBuyerNickname(buyer.getNickname());
            vo.setBuyerPhone(buyer.getPhone());
        }
        if (seller != null) {
            vo.setSellerId(seller.getId());
            vo.setSellerUsername(seller.getUsername());
            vo.setSellerNickname(seller.getNickname());
            vo.setSellerPhone(seller.getPhone());
            ShopSetting shop = shopSettingRepository.findBySellerId(seller.getId());
            vo.setShopName(shop != null ? shop.getName() : null);
        }
        if (rider != null) {
            vo.setRiderId(rider.getId());
            vo.setRiderUsername(rider.getUsername());
            vo.setRiderNickname(rider.getNickname());
            vo.setRiderPhone(rider.getPhone());
        }
        return vo;
    }

    private static String formatAddress(Address a) {
        if (a == null) {
            return "";
        }
        return (a.getProvince() != null ? a.getProvince() : "")
                + (a.getCity() != null ? a.getCity() : "")
                + (a.getDistrict() != null ? a.getDistrict() : "")
                + (a.getDetail() != null ? a.getDetail() : "");
    }
}
