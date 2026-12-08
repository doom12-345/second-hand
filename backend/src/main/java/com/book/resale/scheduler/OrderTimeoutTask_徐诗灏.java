package com.book.resale.scheduler;

import com.book.resale.mapper.OrderInfoMapper_徐诗灏;
import com.book.resale.service.OrderService_徐诗灏;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务（F-ORD-05 超时关闭、F-ORD-07 自动确认收货）。
 * <p>
 * 每分钟跑一次：
 * <ul>
 *   <li>待付款超过 N 分钟（默认 30，配置项 app.order.pay-timeout-minutes）→ 自动关闭并恢复库存</li>
 *   <li>待收货超过 7 天 → 自动确认收货并生成结算单</li>
 * </ul>
 * 每个订单单独开事务处理，一条失败不影响其他订单。
 *
 * @author 徐诗灏
 */
@Component
public class OrderTimeoutTask_徐诗灏 {

    private static final Logger log = LoggerFactory.getLogger(OrderTimeoutTask_徐诗灏.class);
    private static final int BATCH_SIZE = 50;

    private final OrderInfoMapper_徐诗灏 orderInfoMapper;
    private final OrderService_徐诗灏 orderService;
    private final long payTimeoutMinutes;
    private final long autoConfirmDays;

    public OrderTimeoutTask_徐诗灏(OrderInfoMapper_徐诗灏 orderInfoMapper,
                                   OrderService_徐诗灏 orderService,
                                   @Value("${app.order.pay-timeout-minutes:30}") long payTimeoutMinutes,
                                   @Value("${app.order.auto-confirm-days:7}") long autoConfirmDays) {
        this.orderInfoMapper = orderInfoMapper;
        this.orderService = orderService;
        this.payTimeoutMinutes = payTimeoutMinutes;
        this.autoConfirmDays = autoConfirmDays;
    }

    /** 服务启动 30 秒后开始，之后每 60 秒执行一次 */
    @Scheduled(initialDelay = 30_000, fixedDelay = 60_000)
    public void closeTimeoutUnpaidOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(payTimeoutMinutes);
        List<Long> ids = orderInfoMapper.selectTimeoutUnpaidIds(deadline, BATCH_SIZE);
        for (Long id : ids) {
            try {
                orderService.cancelBySystem(id);
            } catch (Exception e) {
                log.error("超时关闭订单失败 orderId={}", id, e);
            }
        }
    }

    @Scheduled(initialDelay = 45_000, fixedDelay = 60_000)
    public void autoConfirmReceivedOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusDays(autoConfirmDays);
        List<Long> ids = orderInfoMapper.selectAutoConfirmIds(deadline, BATCH_SIZE);
        for (Long id : ids) {
            try {
                orderService.autoConfirm(id);
            } catch (Exception e) {
                log.error("自动确认收货失败 orderId={}", id, e);
            }
        }
    }
}
