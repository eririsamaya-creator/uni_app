package com.waimai.dto;

import lombok.Data;

/**
 * 管理端「店铺审核」列表：新店首次待审或已通过店再次修改待审（展示卖家提交内容）
 */
@Data
public class ShopPendingAuditVo {

    private Long id;
    private Long sellerId;
    /** FIRST_AUDIT 新店；SETTING_UPDATE 已通过后的设置修改 */
    private String auditKind;

    private String name;
    private String image;
    private String description;
    private String geoAddress;
    private String canteenAddress;
    private Double longitude;
    private Double latitude;
}
