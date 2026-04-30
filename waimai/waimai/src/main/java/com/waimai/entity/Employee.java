package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Date;

/**
 * 员工实体类
 */
@Data
@Entity
@Table(name = "employee")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 员工姓名
    @Column(name = "name", nullable = false)
    private String name;

    // 手机号
    @Column(name = "phone")
    private String phone;

    // 性别：0-女，1-男
    @Column(name = "gender")
    private Integer gender;

    // 职位
    @Column(name = "position")
    private String position;

    // 商家用户 ID
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    // 创建时间
    @Column(name = "create_time")
    private Date createTime;

    // 更新时间
    @Column(name = "update_time")
    private Date updateTime;

    // 创建人
    @Column(name = "create_user")
    private Long createUser;

    // 更新人
    @Column(name = "update_user")
    private Long updateUser;
}
