package com.waimai.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 菜品DTO类，用于避免循环引用
 */
@Data
public class DishDTO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private String image;
    private Integer status;
    private Long categoryId;
    private String categoryName;
    private Integer sort;
    private Long sortCategory;
    private Date createTime;
    private Date updateTime;
    private Long createUser;
    private Long updateUser;
    /** 平台审核：0 待审 1 通过 2 拒绝 */
    private Integer reviewStatus;
    private String auditRejectReason;
    private List<FlavorDTO> flavors;
    
    public Long getSortCategory() {
        return sortCategory;
    }
    
    public void setSortCategory(Long sortCategory) {
        this.sortCategory = sortCategory;
    }
    
    /**
     * 口味DTO内部类
     */
    @Data
    public static class FlavorDTO {
        private Long id;
        private String name;
        private String value;
    }
}
