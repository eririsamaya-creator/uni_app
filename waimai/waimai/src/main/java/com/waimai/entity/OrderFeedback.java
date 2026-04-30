package com.waimai.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 用户对订单问题的反馈（提交给管理员）
 */
@Data
@Entity
@Table(name = "order_feedback")
public class OrderFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "content", nullable = false, length = 2000)
    private String content;

    @Column(name = "create_time")
    private Date createTime;
}
