package com.book.resale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.common.enums.OrderStatus_徐诗灏;
import com.book.resale.common.enums.RefundStatus_徐诗灏;
import com.book.resale.dto.LogisticsTraceDTO_徐诗灏;
import com.book.resale.dto.OrderBookRow_徐诗灏;
import com.book.resale.dto.OrderCreateDTO_徐诗灏;
import com.book.resale.dto.PayCallbackDTO_徐诗灏;
import com.book.resale.dto.ShipDTO_徐诗灏;
import com.book.resale.entity.OrderInfo_徐诗灏;
import com.book.resale.entity.OrderItem_徐诗灏;
import com.book.resale.entity.OrderLogistics_徐诗灏;
import com.book.resale.entity.PaymentRecord_徐诗灏;
import com.book.resale.entity.RefundApply_徐诗灏;
import com.book.resale.entity.Settlement_徐诗灏;
import com.book.resale.mapper.OrderExternalMapper_徐诗灏;
import com.book.resale.mapper.OrderInfoMapper_徐诗灏;
import com.book.resale.mapper.OrderItemMapper_徐诗灏;
import com.book.resale.mapper.OrderLogisticsMapper_徐诗灏;
import com.book.resale.mapper.PaymentRecordMapper_徐诗灏;
import com.book.resale.mapper.RefundApplyMapper_徐诗灏;
import com.book.resale.mapper.SettlementMapper_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.service.OrderFeeCalculator_徐诗灏;
import com.book.resale.service.OrderNoGenerator_徐诗灏;
import com.book.resale.service.OrderService_徐诗灏;
import com.book.resale.statemachine.OrderStateMachine_徐诗灏;
import com.book.resale.vo.LogisticsVO_徐诗灏;
import com.book.resale.vo.OrderVO_徐诗灏;
import com.book.resale.vo.PayVO_徐诗灏;
import com.book.resale.vo.RefundVO_徐诗灏;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单业务实现。
 * <p>
 * 所有"会同时改多张表"的方法都加了 @Transactional：中途任何一步失败，前面的改动全部回滚，
 * 例如扣了库存但写订单失败时，库存会自动恢复。
 *
 * @author 徐诗灏
 */
@Service
public class OrderServiceImpl_徐诗灏 implements OrderService_徐诗灏 {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl_徐诗灏.class);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("20.00");
    private static final long MAX_PAGE_SIZE = 50;

    private final OrderInfoMapper_徐诗灏 orderInfoMapper;
    private final OrderItemMapper_徐诗灏 orderItemMapper;
    private final OrderLogisticsMapper_徐诗灏 orderLogisticsMapper;
    private final PaymentRecordMapper_徐诗灏 paymentRecordMapper;
    private final RefundApplyMapper_徐诗灏 refundApplyMapper;
    private final SettlementMapper_徐诗灏 settlementMapper;
    private final OrderExternalMapper_徐诗灏 externalMapper;
    private final ObjectMapper objectMapper;

    public OrderServiceImpl_徐诗灏(OrderInfoMapper_徐诗灏 orderInfoMapper,
                                  OrderItemMapper_徐诗灏 orderItemMapper,
                                  OrderLogisticsMapper_徐诗灏 orderLogisticsMapper,
                                  PaymentRecordMapper_徐诗灏 paymentRecordMapper,
                                  RefundApplyMapper_徐诗灏 refundApplyMapper,
                                  SettlementMapper_徐诗灏 settlementMapper,
                                  OrderExternalMapper_徐诗灏 externalMapper,
                                  ObjectMapper objectMapper) {
        this.orderInfoMapper = orderInfoMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderLogisticsMapper = orderLogisticsMapper;
        this.paymentRecordMapper = paymentRecordMapper;
        this.refundApplyMapper = refundApplyMapper;
        this.settlementMapper = settlementMapper;
        this.externalMapper = externalMapper;
        this.objectMapper = objectMapper;
    }

    // ================================================================
    // F-ORD-01 订单创建
    // ================================================================

    @Override
    @Transactional
    public Long create(Long buyerId, OrderCreateDTO_徐诗灏 dto) {
        Map<Long, Integer> quantities = resolveQuantities(buyerId, dto);
        String[] receiver = resolveReceiver(buyerId, dto);

        List<OrderItem_徐诗灏> items = new ArrayList<>();
        BigDecimal goodsAmount = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            OrderBookRow_徐诗灏 book = requirePurchasable(entry.getKey());
            int quantity = entry.getValue();
            // 条件更新：库存足够才会成功，0 行说明已被别人买走
            if (externalMapper.deductStock(book.getId(), quantity) != 1) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STOCK_NOT_ENOUGH, "《" + book.getTitle() + "》库存不足");
            }
            externalMapper.markSoldOut(book.getId());

            OrderItem_徐诗灏 item = new OrderItem_徐诗灏();
            item.setBookId(book.getId());
            item.setConsignmentId(book.getConsignmentId());
            item.setSellerId(book.getSellerId());
            item.setBookTitle(book.getTitle());
            item.setBookIsbn(book.getIsbn());
            item.setCoverUrl(book.getCoverUrl());
            item.setConditionLevel(book.getConditionLevel());
            item.setSalePrice(book.getSalePrice());
            item.setQuantity(quantity);
            BigDecimal lineTotal = OrderFeeCalculator_徐诗灏.lineTotal(book.getSalePrice(), quantity);
            item.setTotalAmount(lineTotal);
            item.setIsReviewed(0);
            items.add(item);
            goodsAmount = goodsAmount.add(lineTotal);
        }

        OrderFeeCalculator_徐诗灏.Amount amount = OrderFeeCalculator_徐诗灏.calculate(goodsAmount);
        LocalDateTime now = LocalDateTime.now();

        OrderInfo_徐诗灏 order = new OrderInfo_徐诗灏();
        order.setOrderNo(OrderNoGenerator_徐诗灏.next("ORD"));
        order.setBuyerId(buyerId);
        order.setTotalAmount(amount.goodsAmount());
        order.setDiscountAmount(amount.discountAmount());
        order.setFreightAmount(amount.freightAmount());
        order.setPayAmount(amount.payAmount());
        order.setPayStatus(0);
        order.setOrderStatus(OrderStatus_徐诗灏.UNPAID.getCode());
        order.setReceiverName(receiver[0]);
        order.setReceiverPhone(receiver[1]);
        order.setReceiverAddress(receiver[2]);
        order.setRemark(dto != null && dto.remark() != null && !dto.remark().isBlank() ? dto.remark().trim() : null);
        order.setCreateTime(now);
        orderInfoMapper.insert(order);

        for (OrderItem_徐诗灏 item : items) {
            item.setOrderId(order.getId());
            item.setCreateTime(now);
            orderItemMapper.insert(item);
        }

        // 从购物车结算的，下单成功后清掉已勾选的商品
        if (dto == null || dto.items() == null || dto.items().isEmpty()) {
            externalMapper.clearCheckedCart(buyerId);
        }
        log.info("订单创建成功 orderNo={} buyerId={} payAmount={}", order.getOrderNo(), buyerId, order.getPayAmount());
        return order.getId();
    }

    /** 要买的书和数量：传了 items 就用 items，否则取购物车里已勾选的 */
    private Map<Long, Integer> resolveQuantities(Long buyerId, OrderCreateDTO_徐诗灏 dto) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        boolean fromCart = dto == null || dto.items() == null || dto.items().isEmpty();
        if (fromCart) {
            List<Map<String, Object>> rows = externalMapper.selectCheckedCart(buyerId);
            for (Map<String, Object> row : rows) {
                Long bookId = ((Number) row.get("book_id")).longValue();
                int quantity = ((Number) row.get("quantity")).intValue();
                quantities.merge(bookId, quantity, Integer::sum);
            }
            if (quantities.isEmpty()) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "请先在购物车勾选要结算的图书");
            }
            return quantities;
        }
        for (OrderCreateDTO_徐诗灏.Item item : dto.items()) {
            if (item.bookId() == null || item.quantity() == null || item.quantity() < 1) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "购买明细不合法：图书 ID 和数量（≥1）必填");
            }
            quantities.merge(item.bookId(), item.quantity(), Integer::sum);
        }
        return quantities;
    }

    /** 收货信息快照：优先按 addressId 读地址表，否则用请求里直接给的三个字段 */
    private String[] resolveReceiver(Long buyerId, OrderCreateDTO_徐诗灏 dto) {
        if (dto != null && dto.addressId() != null) {
            Map<String, Object> address = externalMapper.selectAddress(dto.addressId(), buyerId);
            if (address == null) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "收货地址不存在或不属于当前用户");
            }
            return new String[]{
                    (String) address.get("receiver_name"),
                    (String) address.get("receiver_phone"),
                    (String) address.get("full_address")};
        }
        if (dto != null && notBlank(dto.receiverName()) && notBlank(dto.receiverPhone())
                && notBlank(dto.receiverAddress())) {
            return new String[]{dto.receiverName().trim(), dto.receiverPhone().trim(), dto.receiverAddress().trim()};
        }
        throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "请选择收货地址，或填写收货人、电话和地址");
    }

    private OrderBookRow_徐诗灏 requirePurchasable(Long bookId) {
        OrderBookRow_徐诗灏 book = externalMapper.selectBook(bookId);
        if (book == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "图书不存在或已下架（id=" + bookId + "）");
        }
        boolean onSale = Integer.valueOf(1).equals(book.getAuditStatus()) && Integer.valueOf(1).equals(book.getSaleStatus());
        if (!onSale) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "《" + book.getTitle() + "》当前不可购买");
        }
        return book;
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    // ================================================================
    // F-ORD-04 订单列表与详情
    // ================================================================

    @Override
    public Page<OrderVO_徐诗灏> page(Long buyerId, Integer status, long pageNo, long pageSize) {
        LambdaQueryWrapper<OrderInfo_徐诗灏> wrapper = new LambdaQueryWrapper<OrderInfo_徐诗灏>()
                .eq(OrderInfo_徐诗灏::getBuyerId, buyerId)
                .eq(status != null, OrderInfo_徐诗灏::getOrderStatus, status)
                .orderByDesc(OrderInfo_徐诗灏::getId);
        return toVOPage(orderInfoMapper.selectPage(page(pageNo, pageSize), wrapper));
    }

    @Override
    public Page<OrderVO_徐诗灏> pageAll(Integer status, long pageNo, long pageSize) {
        LambdaQueryWrapper<OrderInfo_徐诗灏> wrapper = new LambdaQueryWrapper<OrderInfo_徐诗灏>()
                .eq(status != null, OrderInfo_徐诗灏::getOrderStatus, status)
                .orderByDesc(OrderInfo_徐诗灏::getId);
        return toVOPage(orderInfoMapper.selectPage(page(pageNo, pageSize), wrapper));
    }

    @Override
    public OrderVO_徐诗灏 detail(Long orderId, LoginUser user) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        requireVisible(order, user);
        return toVO(order, items(orderId), refundsOf(orderId), logisticsOf(orderId), true);
    }

    /** 某订单下的全部退款申请 */
    private List<RefundApply_徐诗灏> refundsOf(Long orderId) {
        return refundApplyMapper.selectList(new LambdaQueryWrapper<RefundApply_徐诗灏>()
                .eq(RefundApply_徐诗灏::getOrderId, orderId)
                .orderByAsc(RefundApply_徐诗灏::getId));
    }

    private Page<OrderInfo_徐诗灏> page(long pageNo, long pageSize) {
        return new Page<>(Math.max(pageNo, 1), Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE));
    }

    private Page<OrderVO_徐诗灏> toVOPage(Page<OrderInfo_徐诗灏> page) {
        List<Long> orderIds = page.getRecords().stream().map(OrderInfo_徐诗灏::getId).toList();
        Map<Long, List<OrderItem_徐诗灏>> itemsByOrder = new HashMap<>();
        Map<Long, List<RefundApply_徐诗灏>> refundsByOrder = new HashMap<>();
        if (!orderIds.isEmpty()) {
            for (OrderItem_徐诗灏 item : orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem_徐诗灏>().in(OrderItem_徐诗灏::getOrderId, orderIds))) {
                itemsByOrder.computeIfAbsent(item.getOrderId(), k -> new ArrayList<>()).add(item);
            }
            for (RefundApply_徐诗灏 refund : refundApplyMapper.selectList(
                    new LambdaQueryWrapper<RefundApply_徐诗灏>().in(RefundApply_徐诗灏::getOrderId, orderIds))) {
                refundsByOrder.computeIfAbsent(refund.getOrderId(), k -> new ArrayList<>()).add(refund);
            }
        }
        Page<OrderVO_徐诗灏> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<OrderVO_徐诗灏> rows = new ArrayList<>();
        for (OrderInfo_徐诗灏 order : page.getRecords()) {
            Long orderId = order.getId();
            rows.add(toVO(order,
                    itemsByOrder.getOrDefault(orderId, List.of()),
                    refundsByOrder.getOrDefault(orderId, List.of()),
                    null,
                    false));
        }
        result.setRecords(rows);
        return result;
    }

    /** 把订单主表 + 明细 + 退款 + 物流拼成前端要的一个对象 */
    private OrderVO_徐诗灏 toVO(OrderInfo_徐诗灏 order, List<OrderItem_徐诗灏> items,
                                List<RefundApply_徐诗灏> refunds, OrderLogistics_徐诗灏 logistics, boolean detail) {
        // 每一行商品对应最新的一条退款申请
        Map<Long, RefundApply_徐诗灏> refundByItem = new HashMap<>();
        for (RefundApply_徐诗灏 refund : refunds) {
            refundByItem.merge(refund.getOrderItemId(), refund,
                    (a, b) -> a.getId() >= b.getId() ? a : b);
        }
        List<OrderVO_徐诗灏.ItemVO> itemVOs = new ArrayList<>();
        for (OrderItem_徐诗灏 item : items) {
            RefundApply_徐诗灏 refund = refundByItem.get(item.getId());
            itemVOs.add(new OrderVO_徐诗灏.ItemVO(
                    item.getId(), item.getBookId(), item.getBookTitle(), item.getBookIsbn(), item.getCoverUrl(),
                    item.getConditionLevel(), OrderVO_徐诗灏.conditionName(item.getConditionLevel()),
                    item.getSalePrice(), item.getQuantity(), item.getTotalAmount(), item.getIsReviewed(),
                    refund == null ? null : refund.getApplyStatus(),
                    refund == null ? null : RefundStatus_徐诗灏.nameOf(refund.getApplyStatus())));
        }

        OrderStatus_徐诗灏 status = OrderStatus_徐诗灏.of(order.getOrderStatus());
        boolean refundableItem = items.stream().anyMatch(item -> {
            RefundApply_徐诗灏 refund = refundByItem.get(item.getId());
            return refund == null || RefundStatus_徐诗灏.of(refund.getApplyStatus()) == RefundStatus_徐诗灏.REJECTED;
        });
        boolean reviewableItem = items.stream().anyMatch(item -> {
            RefundApply_徐诗灏 refund = refundByItem.get(item.getId());
            boolean refunded = refund != null && RefundStatus_徐诗灏.of(refund.getApplyStatus()) == RefundStatus_徐诗灏.COMPLETED;
            return Integer.valueOf(0).equals(item.getIsReviewed()) && !refunded;
        });
        Map<String, Boolean> actions = new LinkedHashMap<>();
        actions.put("canPay", status == OrderStatus_徐诗灏.UNPAID);
        actions.put("canCancel", status == OrderStatus_徐诗灏.UNPAID);
        actions.put("canConfirm", status == OrderStatus_徐诗灏.SHIPPED);
        actions.put("canRefund", refundableItem && (status == OrderStatus_徐诗灏.UNDELIVERED
                || status == OrderStatus_徐诗灏.SHIPPED
                || (status == OrderStatus_徐诗灏.FINISHED && withinRefundWindow(order))));
        actions.put("canReview", reviewableItem && status == OrderStatus_徐诗灏.FINISHED);

        return new OrderVO_徐诗灏(
                order.getId(), order.getOrderNo(), order.getOrderStatus(), status.getName(),
                order.getPayStatus(), OrderVO_徐诗灏.payStatusName(order.getPayStatus()),
                order.getTotalAmount(), order.getDiscountAmount(), order.getFreightAmount(), order.getPayAmount(),
                order.getPayType(), order.getReceiverName(), order.getReceiverPhone(), order.getReceiverAddress(),
                order.getRemark(), order.getCancelReason(),
                order.getPayTime(), order.getShipTime(), order.getFinishTime(), order.getCreateTime(),
                itemVOs,
                detail && logistics != null ? toLogisticsVO(logistics) : null,
                detail ? refunds.stream().map(r -> RefundVO_徐诗灏.from(r, order.getOrderNo(),
                        bookTitle(items, r.getOrderItemId()))).toList() : List.of(),
                actions);
    }

    private boolean withinRefundWindow(OrderInfo_徐诗灏 order) {
        return order.getFinishTime() != null
                && order.getFinishTime().plusDays(7).isAfter(LocalDateTime.now());
    }

    private String bookTitle(List<OrderItem_徐诗灏> items, Long orderItemId) {
        return items.stream().filter(i -> i.getId().equals(orderItemId))
                .map(OrderItem_徐诗灏::getBookTitle).findFirst().orElse("");
    }

    // ================================================================
    // F-ORD-05 取消订单
    // ================================================================

    @Override
    @Transactional
    public void cancel(Long orderId, LoginUser user, String reason) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        requireBuyer(order, user.userId());
        closeUnpaidOrder(order, reason == null || reason.isBlank() ? "买家主动取消" : reason.trim());
    }

    @Override
    @Transactional
    public void cancelBySystem(Long orderId) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        if (OrderStatus_徐诗灏.of(order.getOrderStatus()) != OrderStatus_徐诗灏.UNPAID) {
            return;
        }
        closeUnpaidOrder(order, "超时未支付，系统自动关闭");
        log.info("订单超时关闭 orderId={}", orderId);
    }

    /** 关闭待付款订单：状态 → 已取消，恢复库存，未完成的支付流水标记为失败 */
    private void closeUnpaidOrder(OrderInfo_徐诗灏 order, String reason) {
        moveTo(order, OrderStatus_徐诗灏.CANCELLED, "取消订单");
        order.setCancelReason(reason);
        order.setCloseTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);

        for (OrderItem_徐诗灏 item : items(order.getId())) {
            externalMapper.releaseStock(item.getBookId(), item.getQuantity());
        }
        LambdaUpdateWrapper<PaymentRecord_徐诗灏> paymentUpdate = new LambdaUpdateWrapper<PaymentRecord_徐诗灏>()
                .eq(PaymentRecord_徐诗灏::getOrderId, order.getId())
                .eq(PaymentRecord_徐诗灏::getPayStatus, 0)
                .set(PaymentRecord_徐诗灏::getPayStatus, 2)
                .set(PaymentRecord_徐诗灏::getRemark, "订单已关闭，支付流水作废");
        paymentRecordMapper.update(null, paymentUpdate);
    }

    // ================================================================
    // F-ORD-02 订单支付（模拟支付：发起 → 回调通知结果）
    // ================================================================

    @Override
    @Transactional
    public PayVO_徐诗灏 pay(Long orderId, Long buyerId, Integer payType) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        requireBuyer(order, buyerId);
        if (OrderStatus_徐诗灏.of(order.getOrderStatus()) != OrderStatus_徐诗灏.UNPAID) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "订单不是待付款状态，无需支付");
        }
        int type = payType == null ? 1 : payType;
        if (type != 1 && type != 2) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "支付类型只能是 1 微信 或 2 支付宝");
        }
        PaymentRecord_徐诗灏 payment = paymentRecordMapper.selectOne(new LambdaQueryWrapper<PaymentRecord_徐诗灏>()
                .eq(PaymentRecord_徐诗灏::getOrderId, orderId)
                .eq(PaymentRecord_徐诗灏::getPayStatus, 0)
                .orderByDesc(PaymentRecord_徐诗灏::getId)
                .last("LIMIT 1"));
        if (payment == null) {
            payment = new PaymentRecord_徐诗灏();
            payment.setOrderId(orderId);
            payment.setOrderNo(order.getOrderNo());
            payment.setPayNo(OrderNoGenerator_徐诗灏.next("PAY"));
            payment.setPayType(type);
            payment.setPayAmount(order.getPayAmount());
            payment.setPayStatus(0);
            payment.setRefundAmount(BigDecimal.ZERO);
            payment.setCreateTime(LocalDateTime.now());
            paymentRecordMapper.insert(payment);
        }
        return new PayVO_徐诗灏(payment.getPayNo(), payment.getPayAmount(), payment.getPayType(),
                "模拟支付：请调用 POST /api/payments/callback 通知支付结果（payNo=" + payment.getPayNo() + "）");
    }

    @Override
    @Transactional
    public String handlePayCallback(PayCallbackDTO_徐诗灏 dto) {
        PaymentRecord_徐诗灏 payment = paymentRecordMapper.selectOne(
                new LambdaQueryWrapper<PaymentRecord_徐诗灏>().eq(PaymentRecord_徐诗灏::getPayNo, dto.payNo()));
        if (payment == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "支付流水不存在：" + dto.payNo());
        }
        // 幂等：第三方可能重复通知，已成功的流水直接忽略
        if (Integer.valueOf(1).equals(payment.getPayStatus())) {
            return "该笔支付已成功，重复回调已忽略";
        }
        LocalDateTime now = LocalDateTime.now();
        payment.setCallbackTime(now);
        if (Boolean.FALSE.equals(dto.success())) {
            payment.setPayStatus(2);
            payment.setRemark("支付失败");
            paymentRecordMapper.updateById(payment);
            return "支付失败已记录";
        }
        payment.setPayStatus(1);
        payment.setPayTime(now);
        if (dto.tradeNo() != null && !dto.tradeNo().isBlank()) {
            payment.setTradeNo(dto.tradeNo());
        }
        paymentRecordMapper.updateById(payment);

        OrderInfo_徐诗灏 order = getOrder(payment.getOrderId());
        if (OrderStatus_徐诗灏.of(order.getOrderStatus()) != OrderStatus_徐诗灏.UNPAID) {
            // 例如支付前订单刚好被超时关闭：钱已收，需要人工原路退回
            payment.setRemark("订单已是【" + OrderStatus_徐诗灏.nameOf(order.getOrderStatus()) + "】，款项需原路退回");
            paymentRecordMapper.updateById(payment);
            log.warn("支付回调到达时订单已不是待付款 payNo={} orderStatus={}", dto.payNo(), order.getOrderStatus());
            return "订单已关闭，本次支付款项将原路退回";
        }
        moveTo(order, OrderStatus_徐诗灏.UNDELIVERED, "支付成功");
        order.setPayStatus(1);
        order.setPayType(payment.getPayType());
        order.setPayTime(now);
        orderInfoMapper.updateById(order);
        log.info("支付成功 orderNo={} payNo={}", order.getOrderNo(), payment.getPayNo());
        return "支付成功，订单已更新为待发货";
    }

    // ================================================================
    // F-ORD-06 物流轨迹
    // ================================================================

    @Override
    @Transactional
    public void ship(Long orderId, ShipDTO_徐诗灏 dto, Long adminId) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        if (order.getLogisticsId() != null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该订单已发货，不能重复发货");
        }
        LocalDateTime now = LocalDateTime.now();

        OrderLogistics_徐诗灏 logistics = new OrderLogistics_徐诗灏();
        logistics.setOrderId(orderId);
        logistics.setExpressCompany(dto.expressCompany().trim());
        logistics.setTrackingNo(dto.trackingNo().trim());
        logistics.setReceiverName(order.getReceiverName());
        logistics.setReceiverPhone(order.getReceiverPhone());
        logistics.setReceiverAddress(order.getReceiverAddress());
        logistics.setLogisticsStatus(0);
        logistics.setTraceDetail(writeTrace(new ArrayList<>(List.of(traceEntry(0, "平台已发货，等待快递揽收", now)))));
        logistics.setShipTime(now);
        logistics.setCreateTime(now);
        orderLogisticsMapper.insert(logistics);

        moveTo(order, OrderStatus_徐诗灏.SHIPPED, "发货");
        order.setLogisticsId(logistics.getId());
        order.setShipTime(now);
        orderInfoMapper.updateById(order);
        log.info("订单发货 orderId={} trackingNo={} adminId={}", orderId, dto.trackingNo(), adminId);
    }

    @Override
    public LogisticsVO_徐诗灏 logistics(Long orderId, LoginUser user) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        requireVisible(order, user);
        OrderLogistics_徐诗灏 logistics = logisticsOf(orderId);
        return logistics == null ? null : toLogisticsVO(logistics);
    }

    @Override
    @Transactional
    public void pushTrace(Long orderId, LogisticsTraceDTO_徐诗灏 dto) {
        getOrder(orderId);
        OrderLogistics_徐诗灏 logistics = logisticsOf(orderId);
        if (logistics == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "订单尚未发货，没有物流轨迹");
        }
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> traces = readTrace(logistics.getTraceDetail());
        traces.add(traceEntry(dto.logisticsStatus(), dto.content().trim(), now));
        logistics.setTraceDetail(writeTrace(traces));
        logistics.setLogisticsStatus(dto.logisticsStatus());
        if (dto.logisticsStatus() == 3) {
            logistics.setReceiveTime(now);
        }
        orderLogisticsMapper.updateById(logistics);
    }

    private OrderLogistics_徐诗灏 logisticsOf(Long orderId) {
        return orderLogisticsMapper.selectOne(new LambdaQueryWrapper<OrderLogistics_徐诗灏>()
                .eq(OrderLogistics_徐诗灏::getOrderId, orderId)
                .orderByDesc(OrderLogistics_徐诗灏::getId)
                .last("LIMIT 1"));
    }

    private LogisticsVO_徐诗灏 toLogisticsVO(OrderLogistics_徐诗灏 logistics) {
        return new LogisticsVO_徐诗灏(
                logistics.getOrderId(), logistics.getExpressCompany(), logistics.getTrackingNo(),
                logistics.getLogisticsStatus(), OrderLogistics_徐诗灏.statusName(logistics.getLogisticsStatus()),
                logistics.getReceiverName(), logistics.getReceiverPhone(), logistics.getReceiverAddress(),
                logistics.getShipTime(), logistics.getReceiveTime(), readTrace(logistics.getTraceDetail()));
    }

    private Map<String, Object> traceEntry(Integer status, String content, LocalDateTime time) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("time", time.format(TIME));
        entry.put("status", status);
        entry.put("statusName", OrderLogistics_徐诗灏.statusName(status));
        entry.put("content", content);
        return entry;
    }

    private List<Map<String, Object>> readTrace(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (IOException e) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.SYSTEM_ERROR, "物流轨迹数据格式错误");
        }
    }

    private String writeTrace(List<Map<String, Object>> traces) {
        try {
            return objectMapper.writeValueAsString(traces);
        } catch (IOException e) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.SYSTEM_ERROR, "物流轨迹序列化失败");
        }
    }

    // ================================================================
    // F-ORD-07 确认收货 → 已完成 + 生成结算单
    // ================================================================

    @Override
    @Transactional
    public void confirmReceive(Long orderId, Long buyerId) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        requireBuyer(order, buyerId);
        finishOrder(order, "确认收货");
    }

    @Override
    @Transactional
    public void autoConfirm(Long orderId) {
        OrderInfo_徐诗灏 order = getOrder(orderId);
        if (OrderStatus_徐诗灏.of(order.getOrderStatus()) != OrderStatus_徐诗灏.SHIPPED) {
            return;
        }
        finishOrder(order, "自动确认收货");
        log.info("发货超过 7 天，系统自动确认收货 orderId={}", orderId);
    }

    private void finishOrder(OrderInfo_徐诗灏 order, String action) {
        moveTo(order, OrderStatus_徐诗灏.FINISHED, action);
        LocalDateTime now = LocalDateTime.now();
        order.setFinishTime(now);
        orderInfoMapper.updateById(order);

        OrderLogistics_徐诗灏 logistics = logisticsOf(order.getId());
        if (logistics != null && logistics.getLogisticsStatus() != null && logistics.getLogisticsStatus() != 3) {
            logistics.setLogisticsStatus(3);
            logistics.setReceiveTime(now);
            orderLogisticsMapper.updateById(logistics);
        }
        generateSettlements(order.getId());
    }

    /** 一行明细生成一张结算单：应付卖家 = 成交金额 − 平台抽成（抽成比例取寄售单上的值，默认 20%） */
    private void generateSettlements(Long orderId) {
        for (OrderItem_徐诗灏 item : items(orderId)) {
            Long exists = settlementMapper.selectCount(new LambdaQueryWrapper<Settlement_徐诗灏>()
                    .eq(Settlement_徐诗灏::getOrderItemId, item.getId()));
            if (exists != null && exists > 0) {
                continue;
            }
            BigDecimal rate = item.getConsignmentId() == null ? null
                    : externalMapper.selectCommissionRate(item.getConsignmentId());
            if (rate == null) {
                rate = DEFAULT_COMMISSION_RATE;
            }
            BigDecimal commission = OrderFeeCalculator_徐诗灏.scale(
                    item.getTotalAmount().multiply(rate).divide(new BigDecimal("100"), 4, java.math.RoundingMode.HALF_UP));
            BigDecimal settleAmount = item.getTotalAmount().subtract(commission);

            Settlement_徐诗灏 settlement = new Settlement_徐诗灏();
            settlement.setSettlementNo(OrderNoGenerator_徐诗灏.next("ST"));
            settlement.setSellerId(item.getSellerId());
            settlement.setConsignmentId(item.getConsignmentId() == null ? 0L : item.getConsignmentId());
            settlement.setOrderId(orderId);
            settlement.setOrderItemId(item.getId());
            settlement.setSalePrice(item.getTotalAmount());
            settlement.setCommissionRate(rate);
            settlement.setCommissionAmount(commission);
            settlement.setSettleAmount(settleAmount);
            settlement.setSettleStatus(0);
            settlement.setCreateTime(LocalDateTime.now());
            settlementMapper.insert(settlement);
        }
    }

    // ================================================================
    // 供退款模块复用的基础方法
    // ================================================================

    @Override
    public OrderInfo_徐诗灏 getOrder(Long orderId) {
        OrderInfo_徐诗灏 order = orderId == null ? null : orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    @Override
    public List<OrderItem_徐诗灏> items(Long orderId) {
        return orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem_徐诗灏>()
                .eq(OrderItem_徐诗灏::getOrderId, orderId)
                .orderByAsc(OrderItem_徐诗灏::getId));
    }

    @Override
    @Transactional
    public void moveTo(OrderInfo_徐诗灏 order, OrderStatus_徐诗灏 target, String action) {
        OrderStatus_徐诗灏 current = OrderStatus_徐诗灏.of(order.getOrderStatus());
        OrderStateMachine_徐诗灏.ensureTransition(current, target, action);
        // 带原状态条件的更新：如果别人刚改过状态，这里 0 行受影响，直接报错，防止并发下跳步
        int rows = orderInfoMapper.update(null, new LambdaUpdateWrapper<OrderInfo_徐诗灏>()
                .eq(OrderInfo_徐诗灏::getId, order.getId())
                .eq(OrderInfo_徐诗灏::getOrderStatus, current.getCode())
                .set(OrderInfo_徐诗灏::getOrderStatus, target.getCode()));
        if (rows != 1) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "订单状态刚被其他操作改变，请刷新后重试");
        }
        order.setOrderStatus(target.getCode());
    }

    @Override
    public void releaseStock(Long orderId, Long orderItemId) {
        for (OrderItem_徐诗灏 item : items(orderId)) {
            if (orderItemId == null || orderItemId.equals(item.getId())) {
                externalMapper.releaseStock(item.getBookId(), item.getQuantity());
            }
        }
    }

    private void requireBuyer(OrderInfo_徐诗灏 order, Long userId) {
        if (userId == null || !userId.equals(order.getBuyerId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "无权操作他人的订单");
        }
    }

    private void requireVisible(OrderInfo_徐诗灏 order, LoginUser user) {
        if (user.isAdmin() || user.userId().equals(order.getBuyerId())) {
            return;
        }
        throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "无权查看他人的订单");
    }
}
