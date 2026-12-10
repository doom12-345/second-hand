package com.book.resale.common;

/**
 * 统一返回码。
 * 200 成功，4xx 客户端问题，5xx 服务端问题，1xxx 业务语义错误。
 */
public enum ResultCode_胡欣怡 {

    SUCCESS(200, "操作成功"),

    PARAM_ERROR(400, "参数校验失败"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有操作权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    LOGIN_FAILED(1001, "账号或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已被禁用"),
    STOCK_NOT_ENOUGH(1003, "库存不足"),
    STATUS_NOT_ALLOWED(1004, "当前状态不允许该操作"),
    USERNAME_TAKEN(1005, "用户名已被注册"),
    PHONE_TAKEN(1006, "手机号已被注册"),

    SYSTEM_ERROR(500, "系统繁忙，请稍后重试");

    private final int code;
    private final String message;

    ResultCode_胡欣怡(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
