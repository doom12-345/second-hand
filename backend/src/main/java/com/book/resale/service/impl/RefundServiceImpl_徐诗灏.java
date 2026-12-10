package com.book.resale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.common.enums.OrderStatus_徐诗灏;
import com.book.resale.common.enums.RefundStatus_徐诗灏;
import com.book.resale.dto.RefundApplyDTO_徐诗灏;
import com.book.resale.dto.RefundAuditDTO_徐诗灏;
import com.book.resale.entity.OrderInfo_徐诗灏;
import com.book.resale.entity.OrderItem_徐诗灏;
import com.book.resale.entity.PaymentRecord_徐诗灏;
import com.book.resale.entity.RefundApply_徐诗灏;
import com.book.resale.mapper.OrderInfoMapper_徐诗灏;
import com.book.resale.mapper.OrderItemMapper_徐诗灏;
import com.book.resale.mapper.PaymentRecordMapper_徐诗灏;
import com.book.resale.mapper.RefundApplyMapper_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.service.OrderFeeCalculator_徐诗灏;
import com.book.resale.service.OrderNoGenerator_徐诗灏;
import com.book.resale.service.OrderService_徐诗灏;
import com.book.resale.service.RefundService_徐诗灏;
import com.book.resale.vo.RefundVO_徐诗灏;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 售后退款业务实现。
 *
 * @author 徐诗灏
 */
@Service
public class RefundServiceImpl_徐诗灏 implements RefundService_徐诗灏 {

    private static final Logger log = LoggerFactory.getLogger(RefundServiceImpl_徐诗灏.class);
    private static final long MAX_PAGE_SIZE = 50;
    private static final int REFUND_WINDOW_DAYS = 7;

    private final RefundApplyMapper_徐诗灏 refundApplyMapper;
    private final PaymentRecordMapper_徐诗灏 paymentRecordMapper;
    private final OrderInfoMapper_徐诗灏 orderInfoMapper;
    private final OrderItemMapper_徐诗灏 orderItemMapper;
    private final OrderService_徐诗灏 orderService;

    public RefundServiceImpl_徐诗灏(RefundApplyMapper_徐诗灏 refundApplyMapper,
                                    PaymentRecordMapper_徐诗灏 paymentRecordMapper,
                                    OrderInfoMapper_徐诗灏 orderInfoMapper,
                                    OrderItemMapper_徐诗灏 orderItemMapper,
                                    OrderService_徐诗灏 orderService) {
        this.refundApplyMapper = refundApplyMapper;
        this.paymentRecordMapper = paymentRecordMapper;
        this.orderInfoMapper = orderInfoMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderService = orderService;
    }

    // ================================================================
    // F-ORD-09 退款申请
    // ================================================================

    @Override
    @Transactional
    public RefundVO_徐诗灏 apply(Long buyerId, RefundApplyDTO_徐诗灏 dto) {
        // 1. 订单明细必须存在，并且属于当前买家的订单
        OrderItem_徐诗灏 item = orderItemMapper.selectById(dto.orderItemId());
        if (item == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "订单明细不存在");
        }
        OrderInfo_徐诗灏 order = orderService.getOrder(item.getOrderId());
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "只能对自己的订单申请退款");
        }

        // 2. 同一行商品不能同时有两个进行中的退款
        Long active = refundApplyMapper.selectCount(new LambdaQueryWrapper<RefundApply_徐诗灏>()
                .eq(RefundApply_徐诗灏::getOrderItemId, item.getId())
                .in(RefundApply_徐诗灏::getApplyStatus, RefundStatus_徐诗灏.PENDING.getCode(),
                        RefundStatus_徐诗灏.APPROVED.getCode(), RefundStatus_徐诗灏.RETURNING.getCode(),
                        RefundStatus_徐诗灏.REFUNDING.getCode()));
        if (active != null && active > 0) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该商品已有进行中的退款申请");
        }
        // 已退款成功的商品，钱已经退了，不能再来一次
        Long finished = refundApplyMapper.selectCount(new LambdaQueryWrapper<RefundApply_徐诗灏>()
                .eq(RefundApply_徐诗灏::getOrderItemId, item.getId())
                .eq(RefundApply_徐诗灏::getApplyStatus, RefundStatus_徐诗灏.COMPLETED.getCode()));
        if (finished != null && finished > 0) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该商品已退款完成，不能再次申请");
        }

        // 3. 订单状态：待发货 / 待收货 / 已完成（7 天内）才能退款
        OrderStatus_徐诗灏 status = OrderStatus_徐诗灏.of(order.getOrderStatus());
        if (status != OrderStatus_徐诗灏.UNDELIVERED && status != OrderStatus_徐诗灏.SHIPPED
                && status != OrderStatus_徐诗灏.FINISHED) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED,
                    "订单当前是【" + status.getName() + "】，不能申请退款（未付款订单请直接取消）");
        }
        if (status == OrderStatus_徐诗灏.FINISHED && (order.getFinishTime() == null
                || order.getFinishTime().plusDays(REFUND_WINDOW_DAYS).isBefore(LocalDateTime.now()))) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "订单完成已超过 " + REFUND_WINDOW_DAYS + " 天，不能申请退款");
        }

        // 4. 退款类型：待发货只能仅退款；已发货 / 已完成必须退货退款
        int type = dto.refundType() == null
                ? (status == OrderStatus_徐诗灏.UNDELIVERED ? 1 : 2) : dto.refundType();
        if (type != 1 && type != 2) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "退款类型只能是 1 仅退款 或 2 退货退款");
        }
        if (status != OrderStatus_徐诗灏.UNDELIVERED && type == 1) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "订单已发货，只能选择退货退款");
        }

        // 5. 金额：不传表示该行全额，传了不能超过该行实付
        BigDecimal amount = dto.refundAmount() == null ? item.getTotalAmount() : dto.refundAmount();
        if (amount.compareTo(item.getTotalAmount()) > 0) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "退款金额不能超过该商品的成交金额 " + item.getTotalAmount());
        }

        RefundApply_徐诗灏 refund = new RefundApply_徐诗灏();
        refund.setRefundNo(OrderNoGenerator_徐诗灏.next("RF"));
        refund.setOrderId(order.getId());
        refund.setOrderItemId(item.getId());
        refund.setApplyUserId(buyerId);
        refund.setRefundType(type);
        refund.setReasonCode(dto.reasonCode().trim());
        refund.setRefundDesc(dto.refundDesc());
        refund.setImageUrls(dto.imageUrls());
        refund.setRefundAmount(OrderFeeCalculator_徐诗灏.scale(amount));
        refund.setApplyStatus(RefundStatus_徐诗灏.PENDING.getCode());
        refund.setIsArbitration(0);
        refund.setCreateTime(LocalDateTime.now());
        refundApplyMapper.insert(refund);

        // 6. 订单进入"退款中"
        orderService.moveTo(order, OrderStatus_徐诗灏.REFUNDING, "申请退款");
        log.info("退款申请 refundNo={} orderItemId={} type={} amount={}", refund.getRefundNo(), item.getId(), type, amount);
        return get(refund.getId());
    }

    // ================================================================
    // 查询
    // ================================================================

    @Override
    public Page<RefundVO_徐诗灏> myRefunds(Long buyerId, long pageNo, long pageSize) {
        Page<RefundApply_徐诗灏> page = refundApplyMapper.selectPage(new Page<>(Math.max(pageNo, 1), pageSize(pageSize)),
                new LambdaQueryWrapper<RefundApply_徐诗灏>()
                        .eq(RefundApply_徐诗灏::getApplyUserId, buyerId)
                        .orderByDesc(RefundApply_徐诗灏::getId));
        return toVOPage(page);
    }

    @Override
    public List<RefundVO_徐诗灏> listByOrder(Long orderId, LoginUser user) {
        OrderInfo_徐诗灏 order = orderService.getOrder(orderId);
        if (!user.isAdmin() && !user.userId().equals(order.getBuyerId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "无权查看他人的退款申请");
        }
        return toVOs(refundApplyMapper.selectList(new LambdaQueryWrapper<RefundApply_徐诗灏>()
                .eq(RefundApply_徐诗灏::getOrderId, orderId)
                .orderByDesc(RefundApply_徐诗灏::getId)));
    }

    @Override
    public Page<RefundVO_徐诗灏> pageForAdmin(Integer applyStatus, boolean arbitrationOnly, long pageNo, long pageSize) {
        Page<RefundApply_徐诗灏> page = refundApplyMapper.selectPage(new Page<>(Math.max(pageNo, 1), pageSize(pageSize)),
                new LambdaQueryWrapper<RefundApply_徐诗灏>()
                        .eq(applyStatus != null, RefundApply_徐诗灏::getApplyStatus, applyStatus)
                        .eq(arbitrationOnly, RefundApply_徐诗灏::getIsArbitration, 1)
                        .orderByDesc(RefundApply_徐诗灏::getId));
        return toVOPage(page);
    }

    // ================================================================
    // F-ORD-10 退款处理（初审）与仲裁
    // ================================================================

    @Override
    @Transactional
    public RefundVO_徐诗灏 audit(Long refundId, RefundAuditDTO_徐诗灏 dto, LoginUser admin) {
        RefundApply_徐诗灏 refund = requireRefund(refundId);
        if (!Integer.valueOf(0).equals(refund.getApplyStatus())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该申请已处理过，请刷新查看");
        }
        if (Integer.valueOf(1).equals(refund.getIsArbitration())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该申请已进入仲裁，请使用仲裁接口处理");
        }
        decide(refund, dto, admin);
        log.info("退款初审 refundId={} approve={} adminId={}", refundId, dto.approve(), admin.userId());
        return get(refundId);
    }

    @Override
    @Transactional
    public RefundVO_徐诗灏 arbitrate(Long refundId, RefundAuditDTO_徐诗灏 dto, LoginUser admin) {
        RefundApply_徐诗灏 refund = requireRefund(refundId);
        if (!Integer.valueOf(1).equals(refund.getIsArbitration())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该申请未进入仲裁，不能仲裁");
        }
        if (!Integer.valueOf(0).equals(refund.getApplyStatus())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该仲裁已作出判定，结果不可再次申诉");
        }
        decide(refund, dto, admin);
        log.info("退款仲裁 refundId={} approve={} adminId={}", refundId, dto.approve(), admin.userId());
        return get(refundId);
    }

    /** 审核与仲裁共用：同意就走退款，驳回就把订单恢复到退款前的状态 */
    private void decide(RefundApply_徐诗灏 refund, RefundAuditDTO_徐诗灏 dto, LoginUser admin) {
        refund.setAuditAdminId(admin.userId());
        refund.setAuditTime(LocalDateTime.now());
        refund.setAuditRemark(dto.remark() == null || dto.remark().isBlank() ? null : dto.remark().trim());

        if (Boolean.TRUE.equals(dto.approve())) {
            if (Integer.valueOf(2).equals(refund.getRefundType())) {
                // 退货退款：先让买家寄回，平台收到货后再退钱
                refund.setApplyStatus(RefundStatus_徐诗灏.RETURNING.getCode());
                refundApplyMapper.updateById(refund);
            } else {
                refundApplyMapper.updateById(refund);
                completeRefund(refund);
            }
            return;
        }

        refund.setApplyStatus(RefundStatus_徐诗灏.REJECTED.getCode());
        refundApplyMapper.updateById(refund);
        OrderInfo_徐诗灏 order = orderService.getOrder(refund.getOrderId());
        orderService.moveTo(order, statusBeforeRefund(order), "退款申请被驳回");
    }

    @Override
    @Transactional
    public RefundVO_徐诗灏 requestArbitration(Long refundId, Long buyerId) {
        RefundApply_徐诗灏 refund = requireRefund(refundId);
        if (!buyerId.equals(refund.getApplyUserId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "只能对自己的退款申请发起仲裁");
        }
        boolean rejected = Integer.valueOf(RefundStatus_徐诗灏.REJECTED.getCode()).equals(refund.getApplyStatus());
        if (!rejected || Integer.valueOf(1).equals(refund.getIsArbitration())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "只有被平台驳回的申请才能发起仲裁，且只能发起一次");
        }
        OrderInfo_徐诗灏 order = orderService.getOrder(refund.getOrderId());
        orderService.moveTo(order, OrderStatus_徐诗灏.REFUNDING, "申请仲裁");

        refund.setIsArbitration(1);
        refund.setApplyStatus(RefundStatus_徐诗灏.PENDING.getCode());
        refundApplyMapper.updateById(refund);
        return get(refundId);
    }

    @Override
    @Transactional
    public RefundVO_徐诗灏 fillReturnTracking(Long refundId, Long buyerId, String trackingNo) {
        RefundApply_徐诗灏 refund = requireRefund(refundId);
        if (!buyerId.equals(refund.getApplyUserId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "只能操作自己的退款申请");
        }
        if (refund.getApplyStatus() != RefundStatus_徐诗灏.RETURNING.getCode()) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "当前不是退货中，不能填写退货单号");
        }
        if (trackingNo == null || trackingNo.isBlank()) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "退货快递单号不能为空");
        }
        refund.setReturnTrackingNo(trackingNo.trim());
        refundApplyMapper.updateById(refund);
        return get(refundId);
    }

    @Override
    @Transactional
    public RefundVO_徐诗灏 confirmReturnReceived(Long refundId, LoginUser admin) {
        RefundApply_徐诗灏 refund = requireRefund(refundId);
        if (refund.getApplyStatus() != RefundStatus_徐诗灏.RETURNING.getCode()) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "该申请不在退货中，不能确认收货");
        }
        refund.setReceiveTime(LocalDateTime.now());
        refundApplyMapper.updateById(refund);
        completeRefund(refund);
        log.info("退货已收到并退款 refundId={} adminId={}", refundId, admin.userId());
        return get(refundId);
    }

    // ================================================================
    // 内部方法
    // ================================================================

    /** 执行退款：更新退款单、支付流水、订单状态和库存 */
    private void completeRefund(RefundApply_徐诗灏 refund) {
        OrderInfo_徐诗灏 order = orderService.getOrder(refund.getOrderId());
        List<OrderItem_徐诗灏> items = orderService.items(order.getId());

        refund.setApplyStatus(RefundStatus_徐诗灏.COMPLETED.getCode());
        refund.setRefundTime(LocalDateTime.now());
        refundApplyMapper.updateById(refund);

        // 货退回来了（或根本没发出过），库存加回去
        orderService.releaseStock(order.getId(), refund.getOrderItemId());

        List<RefundApply_徐诗灏> finished = refundApplyMapper.selectList(new LambdaQueryWrapper<RefundApply_徐诗灏>()
                .eq(RefundApply_徐诗灏::getOrderId, order.getId())
                .eq(RefundApply_徐诗灏::getApplyStatus, RefundStatus_徐诗灏.COMPLETED.getCode()));
        boolean allItemsRefunded = items.stream().allMatch(item ->
                finished.stream().anyMatch(r -> r.getOrderItemId().equals(item.getId())));

        // 整单都退了：退实付金额（含运费、已扣满减）；只退一部分：退各行退款金额之和
        BigDecimal refundTotal = allItemsRefunded
                ? order.getPayAmount()
                : OrderFeeCalculator_徐诗灏.scale(finished.stream()
                        .map(RefundApply_徐诗灏::getRefundAmount).reduce(BigDecimal.ZERO, BigDecimal::add));

        PaymentRecord_徐诗灏 payment = paymentRecordMapper.selectOne(new LambdaQueryWrapper<PaymentRecord_徐诗灏>()
                .eq(PaymentRecord_徐诗灏::getOrderId, order.getId())
                .in(PaymentRecord_徐诗灏::getPayStatus, 1, 3)
                .orderByDesc(PaymentRecord_徐诗灏::getId)
                .last("LIMIT 1"));
        if (payment != null) {
            payment.setRefundAmount(refundTotal);
            if (refundTotal.compareTo(payment.getPayAmount()) >= 0) {
                payment.setPayStatus(3);
            }
            paymentRecordMapper.updateById(payment);
        }

        if (allItemsRefunded) {
            orderService.moveTo(order, OrderStatus_徐诗灏.REFUNDED, "退款成功");
            order.setPayStatus(2);
        } else {
            orderService.moveTo(order, statusBeforeRefund(order), "部分商品退款成功");
        }
        orderInfoMapper.updateById(order);
    }

    /** 退款前的订单状态：已完成 > 待收货（已发货）> 待发货 */
    private OrderStatus_徐诗灏 statusBeforeRefund(OrderInfo_徐诗灏 order) {
        if (order.getFinishTime() != null) {
            return OrderStatus_徐诗灏.FINISHED;
        }
        if (order.getLogisticsId() != null) {
            return OrderStatus_徐诗灏.SHIPPED;
        }
        return OrderStatus_徐诗灏.UNDELIVERED;
    }

    private RefundApply_徐诗灏 requireRefund(Long refundId) {
        RefundApply_徐诗灏 refund = refundId == null ? null : refundApplyMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "退款申请不存在");
        }
        return refund;
    }

    private RefundVO_徐诗灏 get(Long refundId) {
        return toVOs(List.of(requireRefund(refundId))).get(0);
    }

    private long pageSize(long pageSize) {
        return Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
    }

    private Page<RefundVO_徐诗灏> toVOPage(Page<RefundApply_徐诗灏> page) {
        Page<RefundVO_徐诗灏> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(toVOs(page.getRecords()));
        return result;
    }

    /** 补上订单号和书名 */
    private List<RefundVO_徐诗灏> toVOs(List<RefundApply_徐诗灏> refunds) {
        if (refunds.isEmpty()) {
            return List.of();
        }
        List<Long> orderIds = refunds.stream().map(RefundApply_徐诗灏::getOrderId).distinct().toList();
        Map<Long, String> orderNoMap = new HashMap<>();
        Map<Long, String> titleMap = new HashMap<>();
        for (Long orderId : orderIds) {
            OrderInfo_徐诗灏 order = orderService.getOrder(orderId);
            orderNoMap.put(orderId, order.getOrderNo());
            for (OrderItem_徐诗灏 item : orderService.items(orderId)) {
                titleMap.put(item.getId(), item.getBookTitle());
            }
        }
        List<RefundVO_徐诗灏> result = new ArrayList<>();
        for (RefundApply_徐诗灏 refund : refunds) {
            result.add(RefundVO_徐诗灏.from(refund, orderNoMap.get(refund.getOrderId()),
                    titleMap.getOrDefault(refund.getOrderItemId(), "")));
        }
        return result;
    }
}
