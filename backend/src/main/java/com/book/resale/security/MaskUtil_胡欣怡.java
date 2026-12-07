package com.book.resale.security;

/**
 * 敏感信息脱敏，用于"需要展示但不能展示全量"的场景。
 * <p>
 * 和加密的分工要分清：加密解决"库里不能是明文"，脱敏解决"接口不该返回全量"。
 * 两者缺一不可——
 * <ul>
 *   <li>只加密不脱敏：库里是密文，但接口一返回就是完整身份证号，等于白加密；</li>
 *   <li>只脱敏不加密：接口看着安全，直接查库一览无余。</li>
 * </ul>
 * <p>
 * 使用场景：管理后台的用户详情（管理员有权看，但不该看到全量）、
 * 卖家看自己的收款账户（确认是不是那张卡，不需要看全号）。
 * <p>
 * 本项目实体的这些字段都加了 {@code @JsonIgnore}，正常接口不会返回。
 * 真需要给前端看时，<b>先脱敏再放进 VO</b>，不要把实体字段改成 {@code @JsonProperty} 放出去。
 */
public final class MaskUtil_胡欣怡 {

    private MaskUtil_胡欣怡() {
    }

    /**
     * 身份证号：保留前 4 位与后 4 位。
     * <p>
     * 不保留更多位的原因：身份证号前 6 位是地区码、中间是生日，保留 6 位以上
     * 基本能反推出出生日期与户籍地，脱敏就失去意义了。
     * 例：{@code 320102199001011234} → {@code 3201**********1234}
     */
    public static String maskIdCard(String idCardNo) {
        return mask(idCardNo, 4, 4);
    }

    /**
     * 银行账号 / 支付宝账号：保留前 4 位与后 4 位，用于让用户确认"是尾号 0123 那张卡"。
     * 例：{@code 6222021234567890123} → {@code 6222*********0123}
     */
    public static String maskBankAccount(String accountNo) {
        return mask(accountNo, 4, 4);
    }

    /** 手机号：保留前 3 后 4，业界通行做法。例：{@code 13800000001} → {@code 138****0001} */
    public static String maskPhone(String phone) {
        return mask(phone, 3, 4);
    }

    /** 姓名：只留姓，其余打码。例：{@code 陈书山} → {@code 陈**} */
    public static String maskName(String name) {
        if (name == null || name.isEmpty()) {
            return name;
        }
        if (name.length() == 1) {
            return name;
        }
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }

    /** 密码类字段一律不展示，固定返回占位符，避免有人手滑把密文也打出来。 */
    public static String maskPassword(String password) {
        return password == null || password.isEmpty() ? "" : "******";
    }

    /**
     * 通用脱敏。
     * <p>
     * 长度太短（不足 head + tail 位）时一律全遮，避免"打码后反而能猜出原值"。
     * 例如 6 位账号保留前 4 后 4，会变成原样返回——这时全遮才是对的。
     */
    private static String mask(String value, int head, int tail) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        int length = value.length();
        if (length <= head + tail) {
            return "*".repeat(length);
        }
        return value.substring(0, head) + "*".repeat(length - head - tail) + value.substring(length - tail);
    }
}
