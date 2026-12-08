package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 创建订单的入参。
 * <p>
 * 两种用法：
 * <ul>
 *   <li>结算页"提交订单"：不传 items，后端自动取购物车里已勾选的商品（与购物模块的结算试算一致）</li>
 *   <li>详情页"立即购买"：传 items（图书 ID + 数量）</li>
 * </ul>
 * 收货信息两种写法任选：传 addressId（从地址表读并保存快照），或直接传三个 receiver 字段。
 * 金额一律由后端按规则重算，前端传的金额不采信。
 *
 * @param addressId        收货地址 ID（与 receiver 三选一组）
 * @param receiverName     收货人姓名（addressId 为空时必填）
 * @param receiverPhone    收货人电话
 * @param receiverAddress  完整收货地址
 * @param remark           买家备注
 * @param items            购买明细；为空表示从购物车勾选项生成
 * @author 徐诗灏
 */
@Schema(description = "创建订单入参")
public record OrderCreateDTO_徐诗灏(
        Long addressId,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        String remark,
        @Valid List<Item> items) {

    @Schema(description = "一行购买明细")
    public record Item(
            @Schema(description = "图书 ID", example = "1")
            @NotNull(message = "图书 ID 不能为空")
            Long bookId,
            @Schema(description = "购买数量", example = "1")
            @NotNull(message = "购买数量不能为空")
            @Min(value = 1, message = "购买数量至少为 1")
            Integer quantity) {
    }
}
