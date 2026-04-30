package com.waimai.common;

import lombok.Data;

/**
 * 通用响应类
 */
@Data
public class Result<T> {
    // 状态码
    private Integer code;
    // 消息
    private String message;
    // 数据
    private T data;

    // 成功响应
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("成功");
        result.setData(data);
        return result;
    }

    // 成功响应（无数据）
    public static Result<?> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data, String message) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message != null && !message.isEmpty() ? message : "成功");
        result.setData(data);
        return result;
    }

    // 失败响应
    public static Result<?> error(Integer code, String message) {
        Result<?> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    // 失败响应（默认状态码）
    public static Result<?> error(String message) {
        return error(500, message);
    }
}