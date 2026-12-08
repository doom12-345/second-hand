package com.book.resale.vo;

import com.book.resale.common.enums.RefundStatus_徐诗灏;
import com.book.resale.entity.RefundApply_徐诗灏;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 退款申请返回对象。
 *
 * @author 徐诗灏
 */
@Schema(description = "退款申请")
public record RefundVO_徐诗灏(
        Long id,
        String refundNo,
        Long orderId,
        String orderNo,
        Long orderItemId,
        String bookTitle,
        Integer refundType,
        @Schema(description = "退款类型中文名", example = "仅退款") String refundTypeName,
        String reasonCode,
        @Schema(description = "原因中文名", example = "破损") String reasonName,
        String refundDesc,
        List<String> imageUrls,
        BigDecimal refundAmount,
        Integer applyStatus,
        @Schema(description = "申请状态中文名", example = "待审核") String applyStatusName,
        Integer isArbitration,
        String auditRemark,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime auditTime,
        String returnTrackingNo,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime refundTime,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createTime) {

    /** 由实体转成返回对象；orderNo、bookTitle 由调用方从订单里带过来 */
    public static RefundVO_徐诗灏 from(RefundApply_徐诗灏 r, String orderNo, String bookTitle) {
        return new RefundVO_徐诗灏(
                r.getId(), r.getRefundNo(), r.getOrderId(), orderNo, r.getOrderItemId(), bookTitle,
                r.getRefundType(), RefundApply_徐诗灏.typeName(r.getRefundType()),
                r.getReasonCode(), RefundApply_徐诗灏.reasonName(r.getReasonCode()),
                r.getRefundDesc(), split(r.getImageUrls()), r.getRefundAmount(),
                r.getApplyStatus(), RefundStatus_徐诗灏.nameOf(r.getApplyStatus()),
                r.getIsArbitration(), r.getAuditRemark(), r.getAuditTime(),
                r.getReturnTrackingNo(), r.getRefundTime(), r.getCreateTime());
    }

    /** "a.jpg,b.jpg" → [a.jpg, b.jpg] */
    public static List<String> split(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(csv.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
