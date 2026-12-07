package com.book.resale.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 敏感字段加密与脱敏的单元测试。
 * <p>
 * 不连数据库，纯算法层验证。加密这块的 bug 有个共同特点：<b>不会报错</b>。
 * 密钥配错了、IV 写成常量、解密结果没校验，系统都能正常跑，
 * 只有真去查库、或者被人拖库时才会发现。所以这里把该有的性质一条条钉死。
 */
class DataSecurityTest_胡欣怡 {

    private static final String KEY = "book-resale-dev-data-key-change-in-production-2026";
    private static final String ID_CARD = "320102199001011234";
    private static final String BANK_NO = "6222021234567890123";

    private final AesCipher_胡欣怡 cipher = new AesCipher_胡欣怡(KEY);

    // ==================== 加密 ====================

    @Test
    @DisplayName("加密后不含明文，且带 AES1: 前缀")
    void cipherTextHidesPlain() {
        String encrypted = cipher.encrypt(ID_CARD);

        assertTrue(encrypted.startsWith(AesCipher_胡欣怡.PREFIX));
        assertFalse(encrypted.contains(ID_CARD), "密文里不能出现原文，否则等于没加密");
        assertNotEquals(ID_CARD, encrypted);
    }

    @Test
    @DisplayName("解密能还原原文")
    void decryptRestores() {
        assertEquals(ID_CARD, cipher.decrypt(cipher.encrypt(ID_CARD)));
        assertEquals(BANK_NO, cipher.decrypt(cipher.encrypt(BANK_NO)));
    }

    @Test
    @DisplayName("同一明文两次加密结果不同（IV 随机）")
    void sameTextDifferentCipher() {
        String first = cipher.encrypt(ID_CARD);
        String second = cipher.encrypt(ID_CARD);

        // 这条是 GCM 的关键性质：如果两次结果一样，说明 IV 被写死了，
        // 攻击者可以通过对比密文推断出"这两个用户身份证号相同"，加密失去意义。
        assertNotEquals(first, second, "随机 IV 失效：两条相同明文产生了相同密文");
        assertEquals(ID_CARD, cipher.decrypt(second), "虽然密文不同，但都要能解回原文");
    }

    @Test
    @DisplayName("18 位身份证号加密后长度不超过 VARCHAR(128)")
    void cipherLengthFitsColumn() {
        int length = cipher.encrypt(ID_CARD).length();
        // 5(前缀) + Base64(12 IV + 26 密文含 16 字节标签) ≈ 69
        assertTrue(length <= 128,
                "加密后 " + length + " 字符，超过 id_card_no 的 VARCHAR(128)。"
                        + "长度变了就必须同步改 03-数据库/init_胡欣怡.sql 与需求文档 5.2");
    }

    @Test
    @DisplayName("中文姓名也能正确加解密（UTF-8 编码正确）")
    void chineseText() {
        String name = "陈书山";
        assertEquals(name, cipher.decrypt(cipher.encrypt(name)));
    }

    @Test
    @DisplayName("null 与空串原样返回，不抛异常")
    void nullAndEmpty() {
        assertNull(cipher.encrypt(null));
        assertEquals("", cipher.encrypt(""));
        assertNull(cipher.decrypt(null));
        assertEquals("", cipher.decrypt(""));
    }

    // ==================== 兼容与容错 ====================

    @Test
    @DisplayName("不带前缀的历史明文原样返回（兼容旧数据）")
    void plainTextPassThrough() {
        // 演示数据、手工 insert 的数据都是明文。读它们不能抛异常，
        // 否则组员第一次跑起来就发现"用户列表打不开"。
        assertEquals("6222****0123", cipher.decrypt("6222****0123"));
        assertFalse(AesCipher_胡欣怡.isEncrypted("6222****0123"));
    }

    @Test
    @DisplayName("对已加密的值再次加密不叠加")
    void encryptIsIdempotent() {
        String once = cipher.encrypt(ID_CARD);
        String twice = cipher.encrypt(once);

        assertEquals(once, twice, "二次加密会变成解两层的乱码，幂等判断必须生效");
        assertEquals(ID_CARD, cipher.decrypt(twice));
    }

    @Test
    @DisplayName("密文被篡改一个字符，解密必须失败")
    void tamperedCipherRejected() {
        String encrypted = cipher.encrypt(ID_CARD);
        char last = encrypted.charAt(encrypted.length() - 1);
        // 把最后一个 Base64 字符换成另一个，模拟有人手改数据库
        String tampered = encrypted.substring(0, encrypted.length() - 1) + (last == 'A' ? 'B' : 'A');

        // GCM 的完整性校验在这里起作用：CBC 会安静地解出一段乱码，GCM 直接拒绝。
        assertThrows(IllegalStateException.class, () -> cipher.decrypt(tampered));
    }

    @Test
    @DisplayName("换密钥后旧密文解密失败，并给出可操作的提示")
    void wrongKeyFails() {
        String encrypted = cipher.encrypt(ID_CARD);
        AesCipher_胡欣怡 other = new AesCipher_胡欣怡("another-key-different-from-team");

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> other.decrypt(encrypted));
        assertTrue(e.getMessage().contains("data-key"),
                "报错信息要直接指向配置项，否则组员只会看到一串 javax.crypto 异常");
    }

    @Test
    @DisplayName("密钥为空时启动即失败，不允许静默降级成明文")
    void blankKeyRejected() {
        assertThrows(IllegalStateException.class, () -> new AesCipher_胡欣怡(""));
        assertThrows(IllegalStateException.class, () -> new AesCipher_胡欣怡(null));
    }

    // ==================== 脱敏 ====================

    @Test
    @DisplayName("身份证号保留前 4 后 4")
    void maskIdCard() {
        assertEquals("3201**********1234", MaskUtil_胡欣怡.maskIdCard(ID_CARD));
    }

    @Test
    @DisplayName("银行账号保留前 4 后 4，能认出尾号")
    void maskBankAccount() {
        assertEquals("6222***********0123", MaskUtil_胡欣怡.maskBankAccount(BANK_NO));
    }

    @Test
    @DisplayName("手机号保留前 3 后 4")
    void maskPhone() {
        assertEquals("138****0001", MaskUtil_胡欣怡.maskPhone("13800000001"));
    }

    @Test
    @DisplayName("姓名只留姓")
    void maskName() {
        assertEquals("陈**", MaskUtil_胡欣怡.maskName("陈书山"));
        assertEquals("林**", MaskUtil_胡欣怡.maskName("林小满"));
        assertEquals("张", MaskUtil_胡欣怡.maskName("张"), "单字姓名没有可打码的部分");
    }

    @Test
    @DisplayName("短串全遮，避免打码后反而能猜出原值")
    void maskShortValue() {
        // 6 位账号若保留前 4 后 4，等于原样返回；这种情况必须全遮
        assertEquals("******", MaskUtil_胡欣怡.maskBankAccount("123456"));
    }

    @Test
    @DisplayName("脱敏对 null / 空串安全")
    void maskNullSafe() {
        assertNull(MaskUtil_胡欣怡.maskIdCard(null));
        assertEquals("", MaskUtil_胡欣怡.maskBankAccount(""));
    }
}
