package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 提交评价的入参：一次可以对订单里的多本书分别打分。
 *
 * @param isAnonymous 是否匿名评价
 * @param reviews     每本书一条评分
 * @author 徐诗灏
 */
@Schema(description = "提交评价入参")
public record ReviewSubmitDTO_徐诗灏(
        @Schema(description = "是否匿名", example = "false") boolean isAnonymous,
        @NotEmpty(message = "至少评价一本书")
        @Valid List<Item> reviews) {

    @Schema(description = "对一本书的评价")
    public record Item(
            @Schema(description = "订单明细 ID", example = "12")
            @NotNull(message = "订单明细 ID 不能为空")
            Long orderItemId,
            @Schema(description = "评分 1-5 星", example = "5")
            @NotNull(message = "请打分")
            @Min(value = 1, message = "评分为 1-5 星")
            @Max(value = 5, message = "评分为 1-5 星")
            Integer rating,
            @Schema(description = "评价内容") String content,
            @Schema(description = "图片，逗号分隔") String imageUrls) {
    }
}
