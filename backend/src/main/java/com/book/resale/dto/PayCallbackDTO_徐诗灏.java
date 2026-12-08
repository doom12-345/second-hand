package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 支付结果通知（回调）的入参。当前为模拟支付：由前端或测试人员直接调用回调接口，
 * 把"支付成功"告诉后端；接入真实支付 SDK 后，这个接口接收第三方支付平台的通知，格式不变。
 *
 * @param payNo   平台支付流水号（下单支付时返回的 payNo）
 * @param tradeNo 第三方交易号，可空
 * @param success 是否支付成功，默认 true
 * @author 徐诗灏
 */
@Schema(description = "支付结果回调入参")
public record PayCallbackDTO_徐诗灏(
        @Schema(description = "支付流水号", example = "PAY20261208153045123123")
        @NotBlank(message = "支付流水号不能为空")
        String payNo,
        @Schema(description = "第三方交易号", example = "WX20261208153045")
        String tradeNo,
        @Schema(description = "是否支付成功", example = "true")
        Boolean success) {
}
