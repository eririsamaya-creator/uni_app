package com.waimai.dto;

import lombok.Data;

/**
 * 管理端「商品排序分类审核」列表项：新建待审或修改待审
 */
@Data
public class SortCategoryPendingAuditVo {
    private Long id;
    private Long sellerId;
    private String name;
    /** NEW | MODIFY */
    private String pendingType;
    /** 非空表示走 seller_audit_item 审核 */
    private Long sellerAuditItemId;
}

