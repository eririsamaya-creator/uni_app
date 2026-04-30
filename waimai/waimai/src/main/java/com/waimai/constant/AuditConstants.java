package com.waimai.constant;

/**
 * 与平台审核相关的固定文案（前后端可据此识别“已入队待审”的成功保存）
 */
public final class AuditConstants {

    private AuditConstants() {
    }

    /** 已上架商品/套餐修改已写入审核队列、尚未落库时的提示 */
    public static final String PENDING_ENTITY_UPDATE_MESSAGE =
            "修改已提交平台审核，通过前买家仍看到原信息。请到商家后台「审核详情」查看进度。";

    /** 店铺已通过首次审核后，再次修改入队待审 */
    public static final String PENDING_SHOP_UPDATE_MESSAGE =
            "店铺信息修改已提交平台审核，通过前买家仍看到原信息。当前页可继续查看您提交的内容；请到「审核详情」查看进度。";
}
