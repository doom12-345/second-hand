package com.book.resale.common.enums;

/**
 * 订单状态（对应 order_info.order_status，取值见需求文档 5.3）。
 * <p>
 * 主线：待付款 → 待发货 → 待收货 → 已完成
 * 旁支：已取消（待付款时取消或超时）、退款中、已退款
 *
 * @author 徐诗灏
 */
public enum OrderStatus_徐诗灏 {

    UNPAID(0, "待付款"),
    UNDELIVERED(1, "待发货"),
    SHIPPED(2, "待收货"),
    FINISHED(3, "已完成"),
    CANCELLED(4, "已取消"),
    REFUNDING(5, "退款中"),
    REFUNDED(6, "已退款");

    private final int code;
    private final String name;

    OrderStatus_徐诗灏(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    /** 由数据库中的数字还原成枚举；数字不合法时抛异常，避免脏数据被悄悄当成合法状态 */
    public static OrderStatus_徐诗灏 of(Integer code) {
        if (code != null) {
            for (OrderStatus_徐诗灏 s : values()) {
                if (s.code == code) {
                    return s;
                }
            }
        }
        throw new IllegalArgumentException("未知的订单状态：" + code);
    }

    /** 状态中文名，前端直接展示用 */
    public static String nameOf(Integer code) {
        try {
            return of(code).name;
        } catch (IllegalArgumentException e) {
            return "未知状态";
        }
    }

    /** 是否为终态（终态不能再变，除了"已完成"在 7 天内仍可进入退款） */
    public boolean isTerminal() {
        return this == CANCELLED || this == REFUNDED;
    }
}
