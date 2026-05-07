package com.zhao.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果 - 基于ResultCode枚举管理状态码
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Result<T> {
    private Integer code;//业务状态码
    private String message;//提示信息
    private T data;//响应数据

    /**
     * 快速返回操作成功响应结果(带响应数据)
     */
    public static <E> Result<E> success(E data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 快速返回操作成功响应结果
     */
    public static Result success() {
        return new Result(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /**
     * 快速返回错误响应结果（使用默认错误码）
     */
    public static Result error(String message) {
        return new Result(ResultCode.ERROR.getCode(), message, null);
    }


    /**
     * 快速返回错误响应结果（使用指定响应码枚举）
     */
    public static Result error(ResultCode resultCode) {
        return new Result(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 快速返回错误响应结果（使用指定响应码枚举和自定义消息）
     */
    public static Result error(ResultCode resultCode, String customMessage) {
        return new Result(resultCode.getCode(), customMessage, null);
    }
}
