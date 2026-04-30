package com.waimai.dto;

import lombok.Data;

/**
 * 管理员维护用户请求
 */
@Data
public class AdminUserUpdateRequest {
    private String username;
    private String nickname;
    private String phone;
    private Integer status;
    private Integer riderAuditStatus;
    private String address;
    private String hometown;
    private String tastePreference;
}

