package com.waimai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderFeedbackListVo {
    private Long id;
    private Long orderId;
    private String orderNumber;
    private String buyerUsername;
    private String content;
    private Date createTime;
}
