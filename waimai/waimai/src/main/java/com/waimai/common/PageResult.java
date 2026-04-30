package com.waimai.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果类
 */
@Data
public class PageResult<T> {
    // 总记录数
    private Long total;
    // 数据列表
    private List<T> records;
    // 当前页码
    private Integer current;
    // 每页大小
    private Integer size;
    // 总页数
    private Integer pages;

    public PageResult(Long total, List<T> records, Integer current, Integer size) {
        this.total = total;
        this.records = records;
        this.current = current;
        this.size = size;
        this.pages = (int) Math.ceil((double) total / size);
    }
}