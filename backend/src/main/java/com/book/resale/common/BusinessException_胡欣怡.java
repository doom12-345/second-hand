package com.book.resale.common;

/**
 * 业务异常。业务代码中遇到"可预期的失败"时抛出，由全局异常处理器统一转成返回体。
 * <p>
 * 用法：throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STOCK_NOT_ENOUGH);
 */
public class BusinessException_胡欣怡 extends RuntimeException {

    private final int code;

    public BusinessException_胡欣怡(String message) {
        super(message);
        this.code = ResultCode_胡欣怡.SYSTEM_ERROR.getCode();
    }

    public BusinessException_胡欣怡(ResultCode_胡欣怡 resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException_胡欣怡(ResultCode_胡欣怡 resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
