package com.book.resale.service;

import com.book.resale.service.OrderFeeCalculator_徐诗灏.Amount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 订单费用计算单元测试：满减与运费规则（对应系统测试 TC-ORD-01 的金额校验）。
 *
 * @author 徐诗灏
 */
class OrderFeeCalculatorTest_徐诗灏 {

    @Test
    void belowThresholdsPaysFullPlusFreight() {
        Amount a = OrderFeeCalculator_徐诗灏.calculate(new BigDecimal("58.99"));
        assertEquals(new BigDecimal("0.00"), a.discountAmount());
        assertEquals(new BigDecimal("6.00"), a.freightAmount());
        assertEquals(new BigDecimal("64.99"), a.payAmount());
    }

    @Test
    void fiftyNineGetsFreeFreight() {
        Amount a = OrderFeeCalculator_徐诗灏.calculate(new BigDecimal("59.00"));
        assertEquals(new BigDecimal("0.00"), a.freightAmount());
        assertEquals(new BigDecimal("59.00"), a.payAmount());
    }

    @Test
    void hundredGetsTenOff() {
        Amount a = OrderFeeCalculator_徐诗灏.calculate(new BigDecimal("100.00"));
        assertEquals(new BigDecimal("10.00"), a.discountAmount());
        assertEquals(new BigDecimal("90.00"), a.payAmount());
        assertEquals("满 100 减 10", a.discountRule());
    }

    @Test
    void twoHundredGetsTwentyFiveOffOnlyHighestTier() {
        Amount a = OrderFeeCalculator_徐诗灏.calculate(new BigDecimal("260.50"));
        assertEquals(new BigDecimal("25.00"), a.discountAmount());
        assertEquals(new BigDecimal("235.50"), a.payAmount());
    }

    @Test
    void lineTotalKeepsTwoDecimals() {
        assertEquals(new BigDecimal("41.20"), OrderFeeCalculator_徐诗灏.lineTotal(new BigDecimal("20.60"), 2));
    }
}
