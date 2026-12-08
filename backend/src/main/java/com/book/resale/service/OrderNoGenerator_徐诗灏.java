package com.book.resale.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 各类单号的生成器：前缀 + 年月日时分秒毫秒 + 3 位随机数。
 * <p>
 * 例：ORD20261208153045123123 是订单号，PAY 开头是支付流水号，RF 是退款单号，ST 是结算单号。
 * 总长度不超过 23，满足数据库 VARCHAR(32) 的限制；表上另有唯一索引兜底。
 *
 * @author 徐诗灏
 */
public final class OrderNoGenerator_徐诗灏 {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final SecureRandom RANDOM = new SecureRandom();

    private OrderNoGenerator_徐诗灏() {
    }

    public static String next(String prefix) {
        return prefix + LocalDateTime.now().format(FORMAT) + String.format("%03d", RANDOM.nextInt(1000));
    }
}
