package com.book.resale.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.dto.OrderCreateDTO_徐诗灏;
import com.book.resale.dto.PayCallbackDTO_徐诗灏;
import com.book.resale.dto.RefundApplyDTO_徐诗灏;
import com.book.resale.dto.RefundAuditDTO_徐诗灏;
import com.book.resale.dto.ReviewSubmitDTO_徐诗灏;
import com.book.resale.dto.ShipDTO_徐诗灏;
import com.book.resale.entity.Settlement_徐诗灏;
import com.book.resale.mapper.OrderExternalMapper_徐诗灏;
import com.book.resale.mapper.SettlementMapper_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.vo.OrderVO_徐诗灏;
import com.book.resale.vo.PayVO_徐诗灏;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 订单主流程集成测试：直接连本机 MySQL，走"下单 → 支付 → 发货 → 收货 → 评价"和"仅退款"两条线。
 * <p>
 * 每个测试方法包在事务里，结束后回滚，不会弄脏演示数据。
 * 需要数据库，所以默认跳过；本机执行：mvn test -Dorder.it=true
 *
 * @author 徐诗灏
 */
@SpringBootTest
@EnabledIfSystemProperty(named = "order.it", matches = "true", disabledReason = "需要本机 MySQL，执行时加 -Dorder.it=true")
@Transactional
class OrderFlowIntegrationTest_徐诗灏 {

    private static final long BUYER = 2L;
    private static final long ADMIN = 1L;
    private static final long OTHER_BUYER = 3L;

    @Autowired
    private OrderService_徐诗灏 orderService;
    @Autowired
    private RefundService_徐诗灏 refundService;
    @Autowired
    private ReviewService_徐诗灏 reviewService;
    @Autowired
    private OrderExternalMapper_徐诗灏 externalMapper;
    @Autowired
    private SettlementMapper_徐诗灏 settlementMapper;

    /** 立即购买：图书 4（20 元 ×1）+ 图书 5（55 元 ×1）= 75 元，未满 100，满 59 免运费 */
    private Long createOrder() {
        return orderService.create(BUYER, new OrderCreateDTO_徐诗灏(1L, null, null, null, "尽快发货",
                List.of(new OrderCreateDTO_徐诗灏.Item(4L, 1), new OrderCreateDTO_徐诗灏.Item(5L, 1))));
    }

    private Long payOrder(Long orderId) {
        PayVO_徐诗灏 pay = orderService.pay(orderId, BUYER, 1);
        orderService.handlePayCallback(new PayCallbackDTO_徐诗灏(pay.payNo(), "MOCK-001", true));
        return orderId;
    }

    private Long shipOrder(Long orderId) {
        orderService.ship(orderId, new ShipDTO_徐诗灏("顺丰速运", "SF" + System.nanoTime()), ADMIN);
        return orderId;
    }

    @Test
    void createOrderCalculatesAmountAndDeductsStock() {
        int stockBefore = externalMapper.selectBook(5L).getStock();
        Long orderId = createOrder();
        OrderVO_徐诗灏 vo = orderService.detail(orderId, new LoginUser(BUYER, 1));
        assertEquals(0, vo.orderStatus());
        assertEquals(new BigDecimal("75.00"), vo.totalAmount());
        assertEquals(new BigDecimal("0.00"), vo.freightAmount());
        assertEquals(new BigDecimal("75.00"), vo.payAmount());
        assertEquals(2, vo.items().size());
        assertEquals(stockBefore - 1, externalMapper.selectBook(5L).getStock());
        assertEquals(Boolean.TRUE, vo.actions().get("canPay"));
    }

    @Test
    void otherBuyerCannotSeeOrCancelMyOrder() {
        Long orderId = createOrder();
        assertThrows(BusinessException_胡欣怡.class,
                () -> orderService.detail(orderId, new LoginUser(OTHER_BUYER, 1)));
        assertThrows(BusinessException_胡欣怡.class,
                () -> orderService.cancel(orderId, new LoginUser(OTHER_BUYER, 1), null));
    }

    @Test
    void cancelRestoresStock() {
        int stockBefore = externalMapper.selectBook(4L).getStock();
        Long orderId = createOrder();
        orderService.cancel(orderId, new LoginUser(BUYER, 1), "拍错了");
        assertEquals(stockBefore, externalMapper.selectBook(4L).getStock());
        assertEquals(4, orderService.detail(orderId, new LoginUser(BUYER, 1)).orderStatus());
    }

    @Test
    void payShipConfirmCreatesSettlement() {
        Long orderId = shipOrder(payOrder(createOrder()));
        OrderVO_徐诗灏 vo = orderService.detail(orderId, new LoginUser(BUYER, 1));
        assertEquals(2, vo.orderStatus());
        assertNotNull(vo.logistics());
        assertEquals("顺丰速运", vo.logistics().expressCompany());

        orderService.confirmReceive(orderId, BUYER);
        OrderVO_徐诗灏 finished = orderService.detail(orderId, new LoginUser(BUYER, 1));
        assertEquals(3, finished.orderStatus());
        assertEquals(Boolean.TRUE, finished.actions().get("canReview"));

        Settlement_徐诗灏 settlement = settlementMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Settlement_徐诗灏>()
                        .eq(Settlement_徐诗灏::getOrderId, orderId)
                        .eq(Settlement_徐诗灏::getOrderItemId, finished.items().get(0).id()));
        // 20 元 × 20% = 4 元抽成，卖家得 16 元
        assertEquals(new BigDecimal("4.00"), settlement.getCommissionAmount());
        assertEquals(new BigDecimal("16.00"), settlement.getSettleAmount());

        reviewService.submit(BUYER, orderId, new ReviewSubmitDTO_徐诗灏(true,
                List.of(new ReviewSubmitDTO_徐诗灏.Item(finished.items().get(0).id(), 5, "书很新", null))));
        assertEquals(1, reviewService.listByBook(4L).size());
        assertEquals("匿名用户", reviewService.listByBook(4L).get(0).nickname());
        assertEquals(1, reviewService.listByOrder(orderId, new LoginUser(BUYER, 1)).size());
        // 一本书只能评价一次
        assertThrows(BusinessException_胡欣怡.class, () -> reviewService.submit(BUYER, orderId,
                new ReviewSubmitDTO_徐诗灏(false, List.of(new ReviewSubmitDTO_徐诗灏.Item(finished.items().get(0).id(), 4, null, null)))));
    }

    @Test
    void refundOnlyIsApprovedImmediately() {
        Long orderId = payOrder(createOrder());
        OrderVO_徐诗灏 vo = orderService.detail(orderId, new LoginUser(BUYER, 1));
        Long itemId = vo.items().get(0).id();
        int stockBefore = externalMapper.selectBook(4L).getStock();

        refundService.apply(BUYER, new RefundApplyDTO_徐诗灏(itemId, null, "DAMAGE", "封面破损", null, null));
        assertEquals(5, orderService.detail(orderId, new LoginUser(BUYER, 1)).orderStatus());

        Long refundId = refundService.listByOrder(orderId, new LoginUser(BUYER, 1)).get(0).id();
        refundService.audit(refundId, new RefundAuditDTO_徐诗灏(true, "核实破损，同意退款"), new LoginUser(ADMIN, 3));

        OrderVO_徐诗灏 after = orderService.detail(orderId, new LoginUser(BUYER, 1));
        // 只退了两本书中的一本：订单回到待发货，库存恢复，已退的那一行不能再申请
        assertEquals(1, after.orderStatus());
        assertEquals(5, after.items().get(0).refundStatus());
        assertEquals(stockBefore + 1, externalMapper.selectBook(4L).getStock());
        assertEquals(Boolean.TRUE, after.actions().get("canRefund"), "另一本书仍可申请退款");
        assertThrows(BusinessException_胡欣怡.class,
                () -> refundService.apply(BUYER, new RefundApplyDTO_徐诗灏(itemId, 1, "DAMAGE", null, null, null)));
        // 已完成的申请不能重复审核
        assertThrows(BusinessException_胡欣怡.class,
                () -> refundService.audit(refundId, new RefundAuditDTO_徐诗灏(true, null), new LoginUser(ADMIN, 3)));
    }

    @Test
    void rejectedRefundCanBeArbitratedOnce() {
        Long orderId = payOrder(createOrder());
        OrderVO_徐诗灏 vo = orderService.detail(orderId, new LoginUser(BUYER, 1));
        Long itemId = vo.items().get(0).id();
        refundService.apply(BUYER, new RefundApplyDTO_徐诗灏(itemId, 1, "WRONG", null, null, null));
        Long refundId = refundService.listByOrder(orderId, new LoginUser(BUYER, 1)).get(0).id();

        refundService.audit(refundId, new RefundAuditDTO_徐诗灏(false, "凭证不足"), new LoginUser(ADMIN, 3));
        assertEquals(2, refundService.listByOrder(orderId, new LoginUser(BUYER, 1)).get(0).applyStatus());
        assertEquals(1, orderService.detail(orderId, new LoginUser(BUYER, 1)).orderStatus());

        refundService.requestArbitration(refundId, BUYER);
        assertEquals(5, orderService.detail(orderId, new LoginUser(BUYER, 1)).orderStatus());
        refundService.arbitrate(refundId, new RefundAuditDTO_徐诗灏(true, "仲裁：同意退款"), new LoginUser(ADMIN, 3));
        assertEquals(5, refundService.listByOrder(orderId, new LoginUser(BUYER, 1)).get(0).applyStatus());
        // 已退款的一行不能再申请，也不能再仲裁
        assertThrows(BusinessException_胡欣怡.class, () -> refundService.requestArbitration(refundId, BUYER));
        assertThrows(BusinessException_胡欣怡.class,
                () -> refundService.arbitrate(refundId, new RefundAuditDTO_徐诗灏(true, null), new LoginUser(ADMIN, 3)));
    }

    @Test
    void shippedOrderMustUseReturnRefund() {
        Long orderId = shipOrder(payOrder(createOrder()));
        OrderVO_徐诗灏 vo = orderService.detail(orderId, new LoginUser(BUYER, 1));
        Long itemId = vo.items().get(1).id();
        // 已发货：不能选仅退款
        assertThrows(BusinessException_胡欣怡.class,
                () -> refundService.apply(BUYER, new RefundApplyDTO_徐诗灏(itemId, 1, "DAMAGE", null, null, null)));

        refundService.apply(BUYER, new RefundApplyDTO_徐诗灏(itemId, null, "QUALITY", "品相不符", null, null));
        Long refundId = refundService.listByOrder(orderId, new LoginUser(BUYER, 1)).get(0).id();
        refundService.audit(refundId, new RefundAuditDTO_徐诗灏(true, "同意退货"), new LoginUser(ADMIN, 3));
        assertEquals(3, refundService.listByOrder(orderId, new LoginUser(BUYER, 1)).get(0).applyStatus(), "应进入退货中");
        assertEquals(5, orderService.detail(orderId, new LoginUser(BUYER, 1)).orderStatus());

        refundService.fillReturnTracking(refundId, BUYER, "YT9876543210");
        refundService.confirmReturnReceived(refundId, new LoginUser(ADMIN, 3));

        OrderVO_徐诗灏 after = orderService.detail(orderId, new LoginUser(BUYER, 1));
        assertEquals(5, after.refunds().get(0).applyStatus());
        assertEquals("YT9876543210", after.refunds().get(0).returnTrackingNo());
        assertEquals(2, after.orderStatus(), "退了一本书，订单回到待收货");
    }

    @Test
    void timeoutCloseOnlyAffectsUnpaidOrders() {
        Long orderId = createOrder();
        orderService.cancelBySystem(orderId);
        assertEquals(4, orderService.detail(orderId, new LoginUser(BUYER, 1)).orderStatus());
        assertEquals("超时未支付，系统自动关闭", orderService.detail(orderId, new LoginUser(BUYER, 1)).cancelReason());
        // 已取消的订单不能支付
        assertThrows(BusinessException_胡欣怡.class, () -> orderService.pay(orderId, BUYER, 1));
    }

    @Test
    void unpaidOrderCannotBeShippedOrConfirmed() {
        Long orderId = createOrder();
        assertThrows(BusinessException_胡欣怡.class,
                () -> orderService.ship(orderId, new ShipDTO_徐诗灏("顺丰", "SF000"), ADMIN));
        assertThrows(BusinessException_胡欣怡.class, () -> orderService.confirmReceive(orderId, BUYER));
    }

    @Test
    void myOrderListIsPagedAndFiltered() {
        createOrder();
        Page<OrderVO_徐诗灏> page = orderService.page(BUYER, 0, 1, 50);
        assertTrue(page.getRecords().stream().allMatch(o -> o.orderStatus() == 0));
        assertTrue(page.getTotal() >= 1);
        assertTrue(orderService.page(OTHER_BUYER, 0, 1, 50).getRecords().isEmpty());
    }
}
