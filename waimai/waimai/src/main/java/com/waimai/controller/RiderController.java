package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Order;
import com.waimai.service.OrderService;
import com.waimai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

/**
 * 骑手：待接单池、接单、送达、上报位置
 */
@RestController
@RequestMapping("/rider")
public class RiderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    private void assertRider(Long riderId) {
        if (riderId == null || !userService.userHasRole(riderId, "RIDER")) {
            throw new RuntimeException("需要骑手身份");
        }
    }

    @GetMapping("/orders/available")
    public Result<?> availableOrders(@RequestParam Long riderId,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        try {
            assertRider(riderId);
            Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(50, size));
            var p = orderService.getUnassignedOrdersForRiders(pageable);
            return Result.success(new PageResult<>(p.getTotalElements(), p.getContent(), page, size));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/orders/mine")
    public Result<?> myOrders(@RequestParam Long riderId,
                              @RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int size) {
        try {
            assertRider(riderId);
            Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(50, size));
            var p = orderService.getOrdersByRiderId(riderId, pageable);
            return Result.success(new PageResult<>(p.getTotalElements(), p.getContent(), page, size));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/orders/{orderId}/accept")
    public Result<?> accept(@PathVariable Long orderId, @RequestParam Long riderId) {
        try {
            assertRider(riderId);
            Order o = orderService.acceptOrderByRider(orderId, riderId);
            return Result.success(o);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/orders/{orderId}/deliver")
    public Result<?> deliver(@PathVariable Long orderId, @RequestParam Long riderId) {
        try {
            assertRider(riderId);
            Order o = orderService.deliverOrderByRider(orderId, riderId);
            return Result.success(o);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/location")
    public Result<?> reportLocation(@RequestParam Long riderId,
                                    @RequestParam Double lat,
                                    @RequestParam Double lng) {
        try {
            assertRider(riderId);
            orderService.updateRiderLocation(riderId, lat, lng);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
