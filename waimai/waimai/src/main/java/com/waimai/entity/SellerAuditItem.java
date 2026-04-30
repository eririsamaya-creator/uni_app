package com.waimai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 商家对已上线内容的修改申请，审核通过前不写入业务表（或仅写本条记录）
 */
@Data
@Entity
@Table(name = "seller_audit_item")
public class SellerAuditItem {

    public static final int STATUS_PENDING = 0;
    public static final int STATUS_APPROVED = 1;
    public static final int STATUS_REJECTED = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    /** DISH_UPDATE, SETMEAL_UPDATE, CATEGORY_UPDATE, SORT_CATEGORY_UPDATE, SHOP_UPDATE, CATEGORY_REORDER, SORT_CATEGORY_REORDER */
    @Column(name = "biz_type", nullable = false, length = 48)
    private String bizType;

    /** 业务主键：菜品/套餐/分类 ID；店铺用 shop_setting.id；批量排序用 seller_id 占位 */
    @Column(name = "ref_id", nullable = false)
    private Long refId;

    @Column(name = "status", nullable = false)
    private Integer status;

    @Column(name = "reject_reason", length = 500)
    private String rejectReason;

    @Column(name = "payload_json", columnDefinition = "LONGTEXT", nullable = false)
    private String payloadJson;

    @Column(name = "create_time")
    private Date createTime;

    @Column(name = "resolve_time")
    private Date resolveTime;

    @Column(name = "admin_user_id")
    private Long adminUserId;
}
