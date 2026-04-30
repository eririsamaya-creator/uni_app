package com.waimai.entity;

import lombok.Data;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.Set;

/**
 * 角色实体类
 */
@Data
@Entity
@Table(name = "role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 角色名称
    @Column(name = "name", unique = true, nullable = false)
    private String name;

    // 角色描述
    @Column(name = "description")
    private String description;

    // 角色用户关系
    @JsonIgnore
    @ManyToMany(mappedBy = "roles")
    private Set<User> users;
}