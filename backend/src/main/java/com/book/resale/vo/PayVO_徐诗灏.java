package com.book.resale.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * 发起支付后返回给前端的对象。
 *
 * @param payNo     支付流水号，后续回调时用它定位到这一笔支付
 * @param payAmount 应付金额
 * @param payType   1 微信 2 支付宝
 * @param hint      给前端的提示：模拟支付时下一步该调哪个接口
 * @author 徐诗灏
 */
@Schema(description = "支付信息")
public record PayVO_徐诗灏(
        String payNo,
        BigDecimal payAmount,
        Integer payType,
        @Schema(description = "下一步操作提示") String hint) {
}
