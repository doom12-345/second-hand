package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * 平台审核退款申请 / 管理员仲裁的入参。
 *
 * @param approve true 同意退款，false 驳回
 * @param remark  处理意见，驳回时建议填写
 * @author 徐诗灏
 */
@Schema(description = "退款审核 / 仲裁入参")
public record RefundAuditDTO_徐诗灏(
        @Schema(description = "是否同意退款", example = "true")
        @NotNull(message = "请选择同意或驳回")
        Boolean approve,
        @Schema(description = "处理意见") String remark) {
}
