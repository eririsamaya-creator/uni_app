package com.waimai.dto;

import lombok.Data;

import java.util.List;

/**
 * 管理员用户维护列表项
 */
@Data
public class AdminUserManageVo {
    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private Integer status;
    private Integer riderAuditStatus;
    private String address;
    private String hometown;
    private String tastePreference;
    private List<String> roles;
}

