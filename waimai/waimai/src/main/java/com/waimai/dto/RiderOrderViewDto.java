package com.waimai.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 骑手可见的订单详情（脱敏字段） */
@Data
public class RiderOrderViewDto {
    private Long orderId;
    private String orderNumber;
    private String recipientName;
    private String recipientPhone;
    private String addressText;
    private String shopName;
    /** 取餐点：食堂精确地址 */
    private String shopCanteenAddress;
    /** 店铺/取餐点纬度 gcj02 */
    private Double shopLatitude;
    /** 店铺/取餐点经度 gcj02 */
    private Double shopLongitude;
    /** 收货点纬度（地址表或宿舍楼推算） */
    private Double deliveryLatitude;
    /** 收货点经度 */
    private Double deliveryLongitude;
    /** 当前骑手纬度（已接单时） */
    private Double riderLatitude;
    /** 当前骑手经度 */
    private Double riderLongitude;
    private List<Line> lines = new ArrayList<>();

    @Data
    public static class Line {
        private String name;
        private Integer number;
        private String type;
    }
}
