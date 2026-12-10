package com.book.resale.statemachine;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.common.enums.OrderStatus_徐诗灏;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 订单状态机：把"哪些状态之间可以流转"集中写在一张表里。
 * <p>
 * 好处：所有要改订单状态的地方都先经过这里检查，不会出现"待付款直接变已完成"这种跳步；
 * 答辩讲"状态机驱动"时，对照下面这张表讲即可。
 * <p>
 * 流转表（当前状态 → 允许到达的状态）：
 * <pre>
 *   待付款(0)   → 待发货（支付成功）、已取消（买家取消 / 超时未支付）
 *   待发货(1)   → 待收货（平台发货）、退款中（买家申请退款）
 *   待收货(2)   → 已完成（确认收货 / 发货 7 天自动确认）、退款中
 *   已完成(3)   → 退款中（完成后 7 天内可申请）
 *   退款中(5)   → 已退款（整单退款成功）、待发货 / 待收货 / 已完成（申请被驳回，或只退了部分商品）
 *   已取消(4)、已退款(6) → 终态，不能再变
 * </pre>
 *
 * @author 徐诗灏
 */
public final class OrderStateMachine_徐诗灏 {

    private static final Map<OrderStatus_徐诗灏, Set<OrderStatus_徐诗灏>> ALLOWED = Map.of(
            OrderStatus_徐诗灏.UNPAID, EnumSet.of(OrderStatus_徐诗灏.UNDELIVERED, OrderStatus_徐诗灏.CANCELLED),
            OrderStatus_徐诗灏.UNDELIVERED, EnumSet.of(OrderStatus_徐诗灏.SHIPPED, OrderStatus_徐诗灏.REFUNDING),
            OrderStatus_徐诗灏.SHIPPED, EnumSet.of(OrderStatus_徐诗灏.FINISHED, OrderStatus_徐诗灏.REFUNDING),
            OrderStatus_徐诗灏.FINISHED, EnumSet.of(OrderStatus_徐诗灏.REFUNDING),
            OrderStatus_徐诗灏.REFUNDING, EnumSet.of(OrderStatus_徐诗灏.REFUNDED,
                    OrderStatus_徐诗灏.UNDELIVERED, OrderStatus_徐诗灏.SHIPPED, OrderStatus_徐诗灏.FINISHED),
            OrderStatus_徐诗灏.CANCELLED, EnumSet.noneOf(OrderStatus_徐诗灏.class),
            OrderStatus_徐诗灏.REFUNDED, EnumSet.noneOf(OrderStatus_徐诗灏.class)
    );

    private OrderStateMachine_徐诗灏() {
    }

    /** 当前状态能否直接流转到目标状态 */
    public static boolean canTransition(OrderStatus_徐诗灏 current, OrderStatus_徐诗灏 target) {
        return ALLOWED.getOrDefault(current, EnumSet.noneOf(OrderStatus_徐诗灏.class)).contains(target);
    }

    /**
     * 校验流转是否合法，不合法就抛业务异常。
     * 提示语里带上当前状态的中文名，前端弹出来用户能看懂。
     */
    public static void ensureTransition(OrderStatus_徐诗灏 current, OrderStatus_徐诗灏 target, String action) {
        if (!canTransition(current, target)) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED,
                    "订单当前是【" + current.getName() + "】，不能执行「" + action + "」");
        }
    }

    /** 供文档和测试读取整张流转表 */
    public static Map<OrderStatus_徐诗灏, Set<OrderStatus_徐诗灏>> transitions() {
        return ALLOWED;
    }
}
