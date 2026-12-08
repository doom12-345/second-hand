package com.book.resale.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单返回对象。列表和详情共用：列表里 logistics / refunds 为空，详情里才有值。
 * <p>
 * actions 告诉前端当前能做什么操作，前端不用自己判断状态数字。
 *
 * @author 徐诗灏
 */
@Schema(description = "订单")
public record OrderVO_徐诗灏(
        Long id,
        String orderNo,
        Integer orderStatus,
        @Schema(description = "状态中文名", example = "待付款") String orderStatusName,
        Integer payStatus,
        @Schema(description = "支付状态中文名", example = "未支付") String payStatusName,
        BigDecimal totalAmount,
        BigDecimal discountAmount,
        BigDecimal freightAmount,
        BigDecimal payAmount,
        Integer payType,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        String remark,
        String cancelReason,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime payTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime shipTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime finishTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createTime,
        List<ItemVO> items,
        LogisticsVO_徐诗灏 logistics,
        List<RefundVO_徐诗灏> refunds,
        @Schema(description = "当前可做的操作：canPay 支付、canCancel 取消、canConfirm 确认收货、canRefund 申请退款、canReview 评价")
        Map<String, Boolean> actions) {

    @Schema(description = "订单里的一本书")
    public record ItemVO(
            Long id,
            Long bookId,
            String bookTitle,
            String bookIsbn,
            String coverUrl,
            Integer conditionLevel,
            @Schema(description = "品相中文名", example = "七成新") String conditionLevelName,
            BigDecimal salePrice,
            Integer quantity,
            BigDecimal totalAmount,
            Integer isReviewed,
            @Schema(description = "该行退款申请状态；没有申请过为 null") Integer refundStatus,
            @Schema(description = "该行退款状态中文名") String refundStatusName) {
    }

    public static String conditionName(Integer level) {
        if (level == null) {
            return "未知";
        }
        return switch (level) {
            case 1 -> "全新";
            case 2 -> "九成新";
            case 3 -> "七成新";
            case 4 -> "五成新";
            case 5 -> "有笔记";
            default -> "未知";
        };
    }

    public static String payStatusName(Integer payStatus) {
        if (payStatus == null) {
            return "未知";
        }
        return switch (payStatus) {
            case 1 -> "已支付";
            case 2 -> "已退款";
            default -> "未支付";
        };
    }
}
