package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 平台发货的入参。
 *
 * @param expressCompany 快递公司，如 顺丰、中通
 * @param trackingNo     快递单号
 * @author 徐诗灏
 */
@Schema(description = "发货入参")
public record ShipDTO_徐诗灏(
        @Schema(description = "快递公司", example = "顺丰速运")
        @NotBlank(message = "快递公司不能为空")
        String expressCompany,
        @Schema(description = "快递单号", example = "SF1234567890123")
        @NotBlank(message = "快递单号不能为空")
        String trackingNo) {
}
