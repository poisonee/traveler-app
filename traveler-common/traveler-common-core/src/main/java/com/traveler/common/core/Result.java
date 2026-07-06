package com.traveler.common.core;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应结果
 */
@Data
public class Result<T> implements Serializable {

    /** 状态码 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 返回数据 */
    private T data;

    /** 时间戳 */
    private Long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /** 成功响应 */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    /** 成功响应（无数据） */
    public static <T> Result<T> success() {
        return success(null);
    }

    /** 失败响应 */
    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /** 根据错误码枚举返回 */
    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        return fail(errorCode.getCode(), message);
    }

    /** 链式调用 - 设置数据 */
    public Result<T> data(T data) {
        this.data = data;
        return this;
    }

    /** 链式调用 - 设置消息 */
    public Result<T> message(String message) {
        this.message = message;
        return this;
    }

    /** 链式调用 - 设置状态码 */
    public Result<T> code(Integer code) {
        this.code = code;
        return this;
    }
}