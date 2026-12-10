package com.book.resale.statemachine;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.enums.OrderStatus_徐诗灏;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 订单状态机单元测试（对应系统测试 TC-ORD-03）。
 *
 * @author 徐诗灏
 */
class OrderStateMachineTest_徐诗灏 {

    @Test
    void mainFlowIsAllowed() {
        assertTrue(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.UNPAID, OrderStatus_徐诗灏.UNDELIVERED));
        assertTrue(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.UNDELIVERED, OrderStatus_徐诗灏.SHIPPED));
        assertTrue(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.SHIPPED, OrderStatus_徐诗灏.FINISHED));
    }

    @Test
    void unpaidCanOnlyBePaidOrCancelled() {
        assertTrue(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.UNPAID, OrderStatus_徐诗灏.CANCELLED));
        assertFalse(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.UNPAID, OrderStatus_徐诗灏.SHIPPED));
        assertFalse(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.UNPAID, OrderStatus_徐诗灏.REFUNDING));
    }

    @Test
    void refundCanStartFromDeliveredFlowAndReturnOnReject() {
        for (OrderStatus_徐诗灏 from : new OrderStatus_徐诗灏[]{
                OrderStatus_徐诗灏.UNDELIVERED, OrderStatus_徐诗灏.SHIPPED, OrderStatus_徐诗灏.FINISHED}) {
            assertTrue(OrderStateMachine_徐诗灏.canTransition(from, OrderStatus_徐诗灏.REFUNDING));
            assertTrue(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.REFUNDING, from), "驳回后应能回到 " + from);
        }
        assertTrue(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.REFUNDING, OrderStatus_徐诗灏.REFUNDED));
    }

    @Test
    void terminalStatesNeverChange() {
        for (OrderStatus_徐诗灏 target : OrderStatus_徐诗灏.values()) {
            assertFalse(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.CANCELLED, target));
            assertFalse(OrderStateMachine_徐诗灏.canTransition(OrderStatus_徐诗灏.REFUNDED, target));
        }
    }

    @Test
    void illegalTransitionThrowsReadableMessage() {
        BusinessException_胡欣怡 e = assertThrows(BusinessException_胡欣怡.class,
                () -> OrderStateMachine_徐诗灏.ensureTransition(OrderStatus_徐诗灏.UNPAID, OrderStatus_徐诗灏.FINISHED, "确认收货"));
        assertEquals(1004, e.getCode());
        assertTrue(e.getMessage().contains("待付款"));
        assertDoesNotThrow(() -> OrderStateMachine_徐诗灏.ensureTransition(
                OrderStatus_徐诗灏.UNPAID, OrderStatus_徐诗灏.CANCELLED, "取消订单"));
    }

    @Test
    void everyStatusHasSevenCodesAndChineseNames() {
        assertEquals(7, OrderStatus_徐诗灏.values().length);
        assertEquals("待收货", OrderStatus_徐诗灏.nameOf(2));
        assertEquals("已退款", OrderStatus_徐诗灏.of(6).getName());
    }
}
