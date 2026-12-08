package com.book.resale.service;

import com.book.resale.dto.LogisticsTraceDTO_徐诗灏;
import com.book.resale.dto.OrderCreateDTO_徐诗灏;
import com.book.resale.dto.PayCallbackDTO_徐诗灏;
import com.book.resale.dto.ShipDTO_徐诗灏;
import com.book.resale.common.enums.OrderStatus_徐诗灏;
import com.book.resale.entity.OrderInfo_徐诗灏;
import com.book.resale.entity.OrderItem_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.vo.LogisticsVO_徐诗灏;
import com.book.resale.vo.OrderVO_徐诗灏;
import com.book.resale.vo.PayVO_徐诗灏;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 订单业务接口。覆盖需求 F-ORD-01 ~ F-ORD-07：创建、支付、状态流转、列表详情、取消、物流、确认收货。
 *
 * @author 徐诗灏
 */
public interface OrderService_徐诗灏 {

    /** 创建订单，返回订单 ID */
    Long create(Long buyerId, OrderCreateDTO_徐诗灏 dto);

    /** 买家分页查看自己的订单；status 为空表示全部 */
    Page<OrderVO_徐诗灏> page(Long buyerId, Integer status, long pageNo, long pageSize);

    /** 管理员分页查看全部订单 */
    Page<OrderVO_徐诗灏> pageAll(Integer status, long pageNo, long pageSize);

    /** 订单详情：买家本人或管理员可查看 */
    OrderVO_徐诗灏 detail(Long orderId, LoginUser user);

    /** 买家取消待付款订单 */
    void cancel(Long orderId, LoginUser user, String reason);

    /** 定时任务用：超时未支付自动关闭 */
    void cancelBySystem(Long orderId);

    /** 发起支付，返回支付流水号（模拟支付） */
    PayVO_徐诗灏 pay(Long orderId, Long buyerId, Integer payType);

    /** 支付结果回调：把订单从"待付款"推进到"待发货" */
    String handlePayCallback(PayCallbackDTO_徐诗灏 dto);

    /** 管理员发货：录入快递公司与单号，创建物流记录 */
    void ship(Long orderId, ShipDTO_徐诗灏 dto, Long adminId);

    /** 查询物流轨迹 */
    LogisticsVO_徐诗灏 logistics(Long orderId, LoginUser user);

    /** 新增一条物流轨迹 */
    void pushTrace(Long orderId, LogisticsTraceDTO_徐诗灏 dto);

    /** 买家确认收货 → 订单已完成，并生成结算单 */
    void confirmReceive(Long orderId, Long buyerId);

    /** 定时任务用：发货超过 7 天自动确认收货 */
    void autoConfirm(Long orderId);

    // ---------- 以下给退款模块（RefundService_徐诗灏）复用 ----------

    OrderInfo_徐诗灏 getOrder(Long orderId);

    List<OrderItem_徐诗灏> items(Long orderId);

    /** 按状态机校验并流转订单状态（带并发保护） */
    void moveTo(OrderInfo_徐诗灏 order, OrderStatus_徐诗灏 target, String action);

    /** 恢复某订单（或其中某一行）占用的库存 */
    void releaseStock(Long orderId, Long orderItemId);
}
