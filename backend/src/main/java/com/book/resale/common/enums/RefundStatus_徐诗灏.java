package com.book.resale.common.enums;

/**
 * 退款申请状态（对应 refund_apply.apply_status，取值见需求文档 5.3）。
 * <p>
 * 本模块实际走到的状态：0 待审核 → 3 退货中 → 5 已完成；或 0 → 2 已驳回 → （申请仲裁）回到 0。
 * 1 已同意、4 退款中 预留给接入真实支付渠道后的异步退款步骤，当前模拟退款在一步内完成。
 *
 * @author 徐诗灏
 */
public enum RefundStatus_徐诗灏 {

    PENDING(0, "待审核"),
    APPROVED(1, "已同意"),
    REJECTED(2, "已驳回"),
    RETURNING(3, "退货中"),
    REFUNDING(4, "退款中"),
    COMPLETED(5, "已完成"),
    CLOSED(6, "已关闭");

    private final int code;
    private final String name;

    RefundStatus_徐诗灏(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static RefundStatus_徐诗灏 of(Integer code) {
        if (code != null) {
            for (RefundStatus_徐诗灏 s : values()) {
                if (s.code == code) {
                    return s;
                }
            }
        }
        throw new IllegalArgumentException("未知的退款状态：" + code);
    }

    public static String nameOf(Integer code) {
        try {
            return of(code).name;
        } catch (IllegalArgumentException e) {
            return "未知状态";
        }
    }

    /** 该状态表示退款"正在进行中"，同一订单行不能再提一次 */
    public boolean isActive() {
        return this == PENDING || this == APPROVED || this == RETURNING || this == REFUNDING;
    }
}
