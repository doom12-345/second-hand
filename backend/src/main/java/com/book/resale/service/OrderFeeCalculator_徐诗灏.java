package com.book.resale.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 订单费用计算（纯计算，不碰数据库，方便单元测试）。
 * <p>
 * 规则来自需求文档 4.3：
 * <ul>
 *   <li>满减：商品金额满 200 减 25；满 100 减 10；两档只取最高一档</li>
 *   <li>运费：商品金额满 59 元免运费，否则 6 元</li>
 *   <li>计算顺序：商品金额 → 满减 → 运费 → 应付金额</li>
 * </ul>
 * 与购物模块 CartService_张慧文 的结算试算口径一致，所以结算页显示的金额和订单里的金额相同。
 *
 * @author 徐诗灏
 */
public final class OrderFeeCalculator_徐诗灏 {

    public static final BigDecimal FREIGHT_FEE = new BigDecimal("6.00");
    public static final BigDecimal FREE_FREIGHT_THRESHOLD = new BigDecimal("59.00");
    public static final BigDecimal DISCOUNT_LOW_THRESHOLD = new BigDecimal("100.00");
    public static final BigDecimal DISCOUNT_LOW = new BigDecimal("10.00");
    public static final BigDecimal DISCOUNT_HIGH_THRESHOLD = new BigDecimal("200.00");
    public static final BigDecimal DISCOUNT_HIGH = new BigDecimal("25.00");

    private OrderFeeCalculator_徐诗灏() {
    }

    /**
     * 一笔订单的金额构成。
     *
     * @param goodsAmount    商品金额（各行的单价 × 数量之和）
     * @param discountAmount 满减金额
     * @param freightAmount  运费
     * @param payAmount      应付金额 = 商品金额 − 满减 + 运费
     */
    public record Amount(BigDecimal goodsAmount, BigDecimal discountAmount, BigDecimal freightAmount,
                         BigDecimal payAmount, String discountRule, String freightRule) {
    }

    public static Amount calculate(BigDecimal goodsAmount) {
        BigDecimal goods = scale(goodsAmount);

        BigDecimal discount = BigDecimal.ZERO;
        String discountRule = "未满 100 元，不参与满减";
        if (goods.compareTo(DISCOUNT_HIGH_THRESHOLD) >= 0) {
            discount = DISCOUNT_HIGH;
            discountRule = "满 200 减 25";
        } else if (goods.compareTo(DISCOUNT_LOW_THRESHOLD) >= 0) {
            discount = DISCOUNT_LOW;
            discountRule = "满 100 减 10";
        }

        BigDecimal freight = goods.compareTo(FREE_FREIGHT_THRESHOLD) >= 0 ? BigDecimal.ZERO : FREIGHT_FEE;
        String freightRule = freight.signum() == 0 ? "已满 59 元，免运费" : "未满 59 元，运费 6 元";

        BigDecimal pay = scale(goods.subtract(discount).add(freight));
        return new Amount(goods, scale(discount), scale(freight), pay, discountRule, freightRule);
    }

    public static BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** 一行商品的小计 = 单价 × 数量，保留两位小数 */
    public static BigDecimal lineTotal(BigDecimal price, int quantity) {
        return scale(price.multiply(BigDecimal.valueOf(quantity)));
    }
}
