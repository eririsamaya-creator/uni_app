package com.waimai.dto;

import com.waimai.entity.Category;

import java.util.Date;
import java.util.List;

/**
 * 套餐DTO，用于避免循环引用
 */
public class SetmealDTO {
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
    private List<SetmealDishDTO> setmealDishes;
    private Integer dishCount;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Long getSortCategory() {
        return sortCategory;
    }

    public void setSortCategory(Long sortCategory) {
        this.sortCategory = sortCategory;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Long getCreateUser() {
        return createUser;
    }

    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    public Long getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(Long updateUser) {
        this.updateUser = updateUser;
    }

    public Integer getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(Integer reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getAuditRejectReason() {
        return auditRejectReason;
    }

    public void setAuditRejectReason(String auditRejectReason) {
        this.auditRejectReason = auditRejectReason;
    }

    public List<SetmealDishDTO> getSetmealDishes() {
        return setmealDishes;
    }

    public void setSetmealDishes(List<SetmealDishDTO> setmealDishes) {
        this.setmealDishes = setmealDishes;
    }

    public Integer getDishCount() {
        return dishCount;
    }

    public void setDishCount(Integer dishCount) {
        this.dishCount = dishCount;
    }
}
