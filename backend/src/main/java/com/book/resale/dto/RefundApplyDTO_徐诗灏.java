package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * 提交退款申请的入参。按"订单明细行"申请，一个订单买了两本书可以只退其中一本。
 * <p>
 * 待发货的订单只能"仅退款"；已发货 / 已完成的订单必须"退货退款"。传错的类型会被后端纠正。
 *
 * @param orderItemId  要退的订单明细 ID
 * @param refundType   退款类型：1 仅退款 2 退货退款；为空时由后端按订单状态决定
 * @param reasonCode   原因码：QUALITY 品相不符 / DAMAGE 破损 / WRONG 发错 / OTHER 其他
 * @param refundDesc   问题描述
 * @param imageUrls    凭证图片，多张用逗号分隔
 * @param refundAmount 申请退款金额；为空时取该行小计（全额）
 * @author 徐诗灏
 */
@Schema(description = "退款申请入参")
public record RefundApplyDTO_徐诗灏(
        @Schema(description = "订单明细 ID", example = "12")
        @NotNull(message = "订单明细 ID 不能为空")
        Long orderItemId,
        @Schema(description = "退款类型：1 仅退款 2 退货退款", example = "1")
        Integer refundType,
        @Schema(description = "原因码：QUALITY / DAMAGE / WRONG / OTHER", example = "DAMAGE")
        @NotBlank(message = "请选择退款原因")
        String reasonCode,
        @Schema(description = "问题描述") String refundDesc,
        @Schema(description = "凭证图片，逗号分隔") String imageUrls,
        @Schema(description = "退款金额，为空表示该行全额", example = "20.60")
        @DecimalMin(value = "0.01", message = "退款金额必须大于 0")
        BigDecimal refundAmount) {
}
