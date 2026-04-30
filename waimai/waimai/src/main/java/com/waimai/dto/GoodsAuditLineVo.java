package com.waimai.dto;

import lombok.Data;

/**
 * 管理端「商品审核」列表行：新店品待审（NEW）或已上架后的修改待审（MODIFY，来自 seller_audit_item）
 */
@Data
public class GoodsAuditLineVo {

    private Long id;
    private Long sellerId;
    private String name;
    private Double price;
    /** 非空表示走 seller_audit 通过/拒绝 */
    private Long sellerAuditItemId;
    /** NEW | MODIFY */
    private String pendingType;
    /** 列表项稳定 key */
    private String rowKey;
}
