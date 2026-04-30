package com.waimai.dto;

import lombok.Data;

/**
 * 待审骑手用户
 */
@Data
public class RiderUserPendingVo {
    private Long userId;
    private String username;
    private String phone;
    private String nickname;
}
