package com.book.resale.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 统一返回体。所有接口一律返回该结构，前端只需判断 code == 200。
 *
 * @param <T> 业务数据类型
 */
@Schema(description = "统一返回体")
public class Result_胡欣怡<T> implements Serializable {

    @Schema(description = "业务码，200 表示成功")
    private int code;

    @Schema(description = "提示信息")
    private String message;

    @Schema(description = "业务数据")
    private T data;

    @Schema(description = "服务端时间戳，毫秒")
    private long timestamp;

    public Result_胡欣怡() {
        this.timestamp = System.currentTimeMillis();
    }

    public Result_胡欣怡(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    public static <T> Result_胡欣怡<T> ok() {
        return new Result_胡欣怡<>(ResultCode_胡欣怡.SUCCESS.getCode(), ResultCode_胡欣怡.SUCCESS.getMessage(), null);
    }

    public static <T> Result_胡欣怡<T> ok(T data) {
        return new Result_胡欣怡<>(ResultCode_胡欣怡.SUCCESS.getCode(), ResultCode_胡欣怡.SUCCESS.getMessage(), data);
    }

    public static <T> Result_胡欣怡<T> ok(String message, T data) {
        return new Result_胡欣怡<>(ResultCode_胡欣怡.SUCCESS.getCode(), message, data);
    }

    public static <T> Result_胡欣怡<T> fail(ResultCode_胡欣怡 resultCode) {
        return new Result_胡欣怡<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    public static <T> Result_胡欣怡<T> fail(ResultCode_胡欣怡 resultCode, String message) {
        return new Result_胡欣怡<>(resultCode.getCode(), message, null);
    }

    public static <T> Result_胡欣怡<T> fail(int code, String message) {
        return new Result_胡欣怡<>(code, message, null);
    }

    public boolean isSuccess() {
        return this.code == ResultCode_胡欣怡.SUCCESS.getCode();
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
