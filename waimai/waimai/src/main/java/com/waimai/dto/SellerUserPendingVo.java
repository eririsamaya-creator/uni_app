package com.waimai.dto;

import lombok.Data;

/**
 * 待审商家用户（店铺维度 + 账号信息）
 */
@Data
public class SellerUserPendingVo {
    private Long shopId;
    private Long sellerId;
    private String username;
    private String phone;
    private String nickname;
    private String shopName;
    private String geoAddress;
}
