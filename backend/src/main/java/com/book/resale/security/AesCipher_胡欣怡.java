package com.book.resale.security;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 敏感字段加解密，用于身份证号与银行账号。
 * <p>
 * 需求 6.2 要求「身份证号与银行账号加密存储」，5.2 数据字典里这两个字段也标了"加密存储"。
 * 之前只在注释里写了这句话，代码其实没做，属于文档承诺了、实现没兑现 —— 本类把它补上。
 * <p>
 * <b>算法选择</b>：AES/GCM/NoPadding（256 位）。选 GCM 而不是 CBC 的原因：
 * GCM 自带完整性校验，密文被人改了一个字节，解密会直接失败而不是安静地解出一段乱码。
 * CBC 没有这个能力，遇到篡改只能靠额外的 HMAC 补，容易漏。代价是密文比 CBC 长 16 字节。
 * <p>
 * <b>密文格式</b>：{@code AES1:} + Base64(12 字节随机 IV + 密文 + 16 字节校验标签)。
 * 前缀有三个作用：
 * <ol>
 *   <li>识别"这条到底加没加密"。历史数据（或手工 insert 的演示数据）是明文，
 *       没有前缀就原样返回，不会因为读一条老数据就抛异常；</li>
 *   <li>预留算法升级空间。将来换算法就改成 AES2:，新旧数据可以共存；</li>
 *   <li>排查时肉眼可辨。直接查库看到 AES1: 开头就知道这条是密文。</li>
 * </ol>
 * <p>
 * <b>IV 必须随机且每次不同</b>。GCM 重复使用同一 IV 会直接摧毁安全性（可恢复明文）。
 * 所以这里用 SecureRandom 每条记录都新取一个，绝不能把 IV 写成常量省空间。
 * <p>
 * <b>长度代价</b>：18 位身份证号加密后约 69 个字符，因此 5.2 数据字典里
 * id_card_no 的 VARCHAR(64) 装不下，已调整为 VARCHAR(128)。这是加密存储的必然代价，
 * 不是设计失误。
 */
public final class AesCipher_胡欣怡 {

    /** 密文前缀，也是"是否已加密"的判定依据。 */
    public static final String PREFIX = "AES1:";

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String ALGORITHM = "AES";

    /** GCM 推荐的 IV 长度，96 位，兼顾安全与性能。 */
    private static final int IV_BYTES = 12;

    /** 校验标签长度，128 位（GCM 的标准取值）。 */
    private static final int TAG_BITS = 128;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getEncoder();
    private static final Base64.Decoder DECODER = Base64.getDecoder();

    private final SecretKeySpec key;

    /**
     * @param passphrase 配置里的密钥口令（{@code app.security.data-key}）。
     *                   不要求是 32 位十六进制，任意字符串都可以 —— 内部用 SHA-256
     *                   派生成 256 位密钥，长度永远合法。
     */
    public AesCipher_胡欣怡(String passphrase) {
        if (passphrase == null || passphrase.isBlank()) {
            throw new IllegalStateException(
                    "数据加密密钥未配置。请在 application.yml 的 app.security.data-key 中指定，"
                            + "或在环境变量 DATA_KEY 中提供。");
        }
        this.key = deriveKey(passphrase);
    }

    /**
     * 加密。null、空串、以及<b>已经是密文</b>的值原样返回。
     * <p>
     * 最后一条很重要：实体从库里读出来时已经被解密成明文，如果业务代码把同一个实体
     * 再存回去，会重新加密一次，不会叠加。但万一有人把"读出来的密文"直接塞回去
     * （例如从日志或接口里复制），幂等判断能挡住二次加密，避免出现解两层的乱码。
     */
    public String encrypt(String plain) {
        if (plain == null || plain.isEmpty() || isEncrypted(plain)) {
            return plain;
        }
        try {
            byte[] iv = new byte[IV_BYTES];
            RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cipherText = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));

            // IV 直接拼在密文前面，解密时再从头部切出来，不额外存字段
            byte[] combined = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(cipherText, 0, combined, iv.length, cipherText.length);

            return PREFIX + ENCODER.encodeToString(combined);
        } catch (Exception e) {
            throw new IllegalStateException("敏感数据加密失败", e);
        }
    }

    /**
     * 解密。null、空串、以及<b>不带前缀的明文</b>原样返回。
     * <p>
     * 解密失败一律抛异常，不做"返回 null 或空串"的静默降级。原因：解密失败只有两种可能——
     * 密钥被换了、或数据被改过。这两种都必须让人看见。静默返回空串会让界面显示"身份证号："
     * 后面一片空白，看起来像前端 bug，实际是密钥配置错了。
     */
    public String decrypt(String stored) {
        if (stored == null || stored.isEmpty() || !isEncrypted(stored)) {
            return stored;
        }
        try {
            byte[] combined = DECODER.decode(stored.substring(PREFIX.length()));
            if (combined.length <= IV_BYTES) {
                throw new IllegalStateException("密文长度异常，可能被截断");
            }
            byte[] iv = new byte[IV_BYTES];
            System.arraycopy(combined, 0, iv, 0, IV_BYTES);
            byte[] cipherText = new byte[combined.length - IV_BYTES];
            System.arraycopy(combined, IV_BYTES, cipherText, 0, cipherText.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException(
                    "敏感数据解密失败。最常见原因是 app.security.data-key 与写库时的密钥不一致——"
                            + "请确认组内统一使用同一个密钥，且没有在 init 脚本之后改过它。", e);
        }
    }

    /** 判断一个值是否已经是本类产出的密文。 */
    public static boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX);
    }

    /** 用 SHA-256 把任意口令派生成 256 位 AES 密钥。 */
    private static SecretKeySpec deriveKey(String passphrase) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] keyBytes = digest.digest(passphrase.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(keyBytes, ALGORITHM);
        } catch (Exception e) {
            throw new IllegalStateException("无法初始化加密密钥", e);
        }
    }
}
