package com.waimai.dto;

import lombok.Data;

import java.util.Date;

@Data
public class OrderFeedbackDetailVo {
    private Long feedbackId;
    private String feedbackContent;
    private Date feedbackTime;

    private Long orderId;
    private String orderNumber;
    private Integer orderStatus;
    private Integer paymentStatus;
    private Double amount;
    private Date orderTime;
    private String addressSummary;

    private Long buyerId;
    private String buyerUsername;
    private String buyerNickname;
    private String buyerPhone;

    private Long sellerId;
    private String sellerUsername;
    private String sellerNickname;
    private String sellerPhone;
    private String shopName;

    private Long riderId;
    private String riderUsername;
    private String riderNickname;
    private String riderPhone;
}
