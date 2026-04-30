package com.waimai.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端店铺监管视图
 */
@Data
public class AdminShopManageVo {
    private Long shopId;
    private Long sellerId;
    private String shopName;
    private String shopImage;
    private String geoAddress;
    private Integer shopAuditStatus;
    private Integer shopStatus;

    private List<Item> dishes = new ArrayList<>();
    private List<Item> setmeals = new ArrayList<>();
    private List<Item> categories = new ArrayList<>();
    private List<Item> sortCategories = new ArrayList<>();

    @Data
    public static class Item {
        private Long id;
        private String name;
        private Integer status;
        private Integer reviewStatus;
        private String auditRejectReason;
    }
}

