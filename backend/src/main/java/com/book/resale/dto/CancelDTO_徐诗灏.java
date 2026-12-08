package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 取消订单的入参。
 *
 * @param reason 取消原因，可空
 * @author 徐诗灏
 */
@Schema(description = "取消订单入参")
public record CancelDTO_徐诗灏(
        @Schema(description = "取消原因", example = "拍错了")
        String reason) {
}
