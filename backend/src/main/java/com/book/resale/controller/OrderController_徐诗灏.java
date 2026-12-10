package com.book.resale.controller;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.dto.CancelDTO_徐诗灏;
import com.book.resale.dto.LogisticsTraceDTO_徐诗灏;
import com.book.resale.dto.OrderCreateDTO_徐诗灏;
import com.book.resale.dto.ShipDTO_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.service.OrderService_徐诗灏;
import com.book.resale.vo.LogisticsVO_徐诗灏;
import com.book.resale.vo.OrderVO_徐诗灏;
import com.book.resale.vo.PayVO_徐诗灏;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单接口（需求 F-ORD-01 ~ F-ORD-07）。
 * <p>
 * 用户身份：请求头 X-User-Id（登录模块完成前的约定），或 Authorization: Bearer token。
 * 标注"管理员"的接口要求角色为 3。
 *
 * @author 徐诗灏
 */
@Tag(name = "30 订单", description = "订单创建、支付、状态流转、物流、确认收货")
@RestController
@RequestMapping("/api/orders")
public class OrderController_徐诗灏 {

    private final OrderService_徐诗灏 orderService;
    private final LoginUserHolder_徐诗灏 userHolder;

    public OrderController_徐诗灏(OrderService_徐诗灏 orderService, LoginUserHolder_徐诗灏 userHolder) {
        this.orderService = orderService;
        this.userHolder = userHolder;
    }

    @Operation(summary = "创建订单", description = "结算页提交订单。items 为空时自动取购物车已勾选商品；金额由后端重算。返回订单 ID")
    @PostMapping
    public Result_胡欣怡<Long> create(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody(required = false) OrderCreateDTO_徐诗灏 dto) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok("下单成功", orderService.create(user.userId(), dto));
    }

    @Operation(summary = "我的订单（分页）", description = "status 不传表示全部：0 待付款 1 待发货 2 待收货 3 已完成 4 已取消 5 退款中 6 已退款")
    @GetMapping
    public Result_胡欣怡<Page<OrderVO_徐诗灏>> page(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "10") long pageSize) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok(orderService.page(user.userId(), status, pageNo, pageSize));
    }

    @Operation(summary = "全部订单（管理员）", description = "管理后台按状态分页查看所有订单")
    @GetMapping("/all")
    public Result_胡欣怡<Page<OrderVO_徐诗灏>> pageAll(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "10") long pageSize) {
        userHolder.resolveAdmin(headerUserId, authorization);
        return Result_胡欣怡.ok(orderService.pageAll(status, pageNo, pageSize));
    }

    @Operation(summary = "订单详情", description = "含商品明细、金额构成、物流信息、退款记录和当前可做的操作 actions")
    @GetMapping("/{id}")
    public Result_胡欣怡<OrderVO_徐诗灏> detail(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        return Result_胡欣怡.ok(orderService.detail(id, userHolder.resolve(headerUserId, authorization)));
    }

    @Operation(summary = "取消订单", description = "仅待付款订单可取消；取消后库存恢复")
    @PostMapping("/{id}/cancel")
    public Result_胡欣怡<Void> cancel(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @RequestBody(required = false) CancelDTO_徐诗灏 dto) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        orderService.cancel(id, user, dto == null ? null : dto.reason());
        return Result_胡欣怡.ok("订单已取消", null);
    }

    @Operation(summary = "发起支付", description = "模拟支付第一步：生成支付流水并返回 payNo。第二步调用 POST /api/payments/callback 通知支付结果")
    @PostMapping("/{id}/pay")
    public Result_胡欣怡<PayVO_徐诗灏> pay(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Parameter(description = "支付方式：1 微信 2 支付宝") @RequestParam(defaultValue = "1") Integer payType) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok(orderService.pay(id, user.userId(), payType));
    }

    @Operation(summary = "确认收货", description = "买家确认收货，订单变为已完成，并为卖家生成结算单（售价 − 20% 抽成）")
    @PostMapping("/{id}/confirm")
    public Result_胡欣怡<Void> confirm(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        orderService.confirmReceive(id, user.userId());
        return Result_胡欣怡.ok("确认收货成功", null);
    }

    @Operation(summary = "查询物流轨迹", description = "订单未发货时 data 为 null")
    @GetMapping("/{id}/logistics")
    public Result_胡欣怡<LogisticsVO_徐诗灏> logistics(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        return Result_胡欣怡.ok(orderService.logistics(id, userHolder.resolve(headerUserId, authorization)));
    }

    // ---------------- 管理员接口 ----------------

    @Operation(summary = "订单发货（管理员）", description = "录入快递公司与单号，订单变为待收货，同时创建物流记录")
    @PostMapping("/{id}/ship")
    public Result_胡欣怡<Void> ship(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody ShipDTO_徐诗灏 dto) {
        LoginUser admin = userHolder.resolveAdmin(headerUserId, authorization);
        orderService.ship(id, dto, admin.userId());
        return Result_胡欣怡.ok("发货成功", null);
    }

    @Operation(summary = "新增物流轨迹（管理员）", description = "模拟快递公司推送轨迹：status 0 待揽收 1 运输中 2 派送中 3 已签收 4 异常")
    @PostMapping("/{id}/trace")
    public Result_胡欣怡<Void> pushTrace(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody LogisticsTraceDTO_徐诗灏 dto) {
        userHolder.resolveAdmin(headerUserId, authorization);
        orderService.pushTrace(id, dto);
        return Result_胡欣怡.ok("物流轨迹已更新", null);
    }
}
