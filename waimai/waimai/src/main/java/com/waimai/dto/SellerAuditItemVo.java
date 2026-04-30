package com.waimai.dto;

import lombok.Data;

import java.util.Date;

@Data
public class SellerAuditItemVo {
    private Long id;
    private Long sellerId;
    private String bizType;
    private Long refId;
    /** 0 处理中 1 已通过 2 未通过 */
    private Integer status;
    private String statusLabel;
    private String rejectReason;
    private Date createTime;
    private Date resolveTime;
    private String summary;
}
