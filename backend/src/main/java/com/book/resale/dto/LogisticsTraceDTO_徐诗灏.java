package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 新增一条物流轨迹的入参（平台或快递查询服务调用）。
 *
 * @param logisticsStatus 最新物流状态：0 待揽收 1 运输中 2 派送中 3 已签收 4 异常
 * @param content         轨迹文字，如"快递已到达南京转运中心"
 * @author 徐诗灏
 */
@Schema(description = "新增物流轨迹入参")
public record LogisticsTraceDTO_徐诗灏(
        @Schema(description = "物流状态：0 待揽收 1 运输中 2 派送中 3 已签收 4 异常", example = "1")
        @NotNull(message = "物流状态不能为空")
        @Min(value = 0, message = "物流状态取值 0-4")
        @Max(value = 4, message = "物流状态取值 0-4")
        Integer logisticsStatus,
        @Schema(description = "轨迹描述", example = "快递已从南京发出")
        @NotBlank(message = "轨迹描述不能为空")
        String content) {
}
