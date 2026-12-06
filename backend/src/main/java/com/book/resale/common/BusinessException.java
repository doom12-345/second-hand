package com.book.resale.common;

/**
 * 业务异常。业务代码中遇到"可预期的失败"时抛出，由全局异常处理器统一转成返回体。
 * <p>
 * 用法：throw new BusinessException(ResultCode.STOCK_NOT_ENOUGH);
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.SYSTEM_ERROR.getCode();
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
