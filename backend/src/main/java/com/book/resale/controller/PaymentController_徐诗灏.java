package com.book.resale.controller;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.dto.PayCallbackDTO_徐诗灏;
import com.book.resale.service.OrderService_徐诗灏;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付回调接口（需求 F-ORD-02）。
 * <p>
 * 当前是模拟支付：前端在"支付"弹窗里点确认后调用本接口。
 * 接入真实支付 SDK 时，本接口改为接收微信 / 支付宝的服务器通知，处理逻辑不变。
 *
 * @author 徐诗灏
 */
@Tag(name = "31 支付", description = "支付结果回调")
@RestController
@RequestMapping("/api/payments")
public class PaymentController_徐诗灏 {

    private final OrderService_徐诗灏 orderService;

    public PaymentController_徐诗灏(OrderService_徐诗灏 orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "支付结果回调", description = "模拟支付：传 payNo 和 success=true，订单即从待付款变为待发货。重复回调会被忽略（幂等）")
    @PostMapping("/callback")
    public Result_胡欣怡<String> callback(@Valid @RequestBody PayCallbackDTO_徐诗灏 dto) {
        return Result_胡欣怡.ok(orderService.handlePayCallback(dto), null);
    }
}
