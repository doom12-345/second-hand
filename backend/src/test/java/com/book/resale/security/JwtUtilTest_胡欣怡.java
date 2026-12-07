package com.book.resale.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * JWT 签发与校验的单元测试。
 * <p>
 * 覆盖 6 种情况：正常签发、正常解析、篡改载荷、篡改签名、token 过期、算法降级攻击。
 * 这几种是 JWT 实现最容易出错、也最容易被答辩提问的地方。
 */
@DisplayName("JWT 工具")
class JwtUtilTest_胡欣怡 {

    private static final String SECRET = "unit-test-secret-key-0123456789";

    private final JwtUtil_胡欣怡 jwtUtil = new JwtUtil_胡欣怡(SECRET, 24);

    @Test
    @DisplayName("正常签发后能解析出原有信息")
    void generateAndParse() {
        String token = jwtUtil.generate(2L, "buyer01", 1);
        assertNotNull(token);
        assertEquals(3, token.split("\\.").length, "JWT 应为 header.payload.signature 三段");

        JwtUtil_胡欣怡.Payload payload = jwtUtil.parse(token);
        assertNotNull(payload);
        assertEquals(2L, payload.userId());
        assertEquals("buyer01", payload.username());
        assertEquals(1, payload.role());
    }

    @Test
    @DisplayName("篡改载荷后校验失败")
    void tamperedPayload() {
        String token = jwtUtil.generate(2L, "buyer01", 1);
        String[] parts = token.split("\\.");

        // 把 role 从 1 改成 3（试图提升为管理员）
        String forgedJson = "{\"uid\":2,\"username\":\"buyer01\",\"role\":3,\"iat\":1,\"exp\":9999999999}";
        String forgedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(forgedJson.getBytes(StandardCharsets.UTF_8));

        String forged = parts[0] + "." + forgedPayload + "." + parts[2];
        assertNull(jwtUtil.parse(forged), "载荷被改但签名没改，必须拒绝");
    }

    @Test
    @DisplayName("篡改签名后校验失败")
    void tamperedSignature() {
        String token = jwtUtil.generate(2L, "buyer01", 1);
        assertNull(jwtUtil.parse(token.substring(0, token.length() - 2) + "xx"));
    }

    @Test
    @DisplayName("已过期的 token 校验失败")
    void expiredToken() {
        // 有效期设为 -1 小时，签发即过期
        JwtUtil_胡欣怡 expired = new JwtUtil_胡欣怡(SECRET, -1);
        String token = expired.generate(2L, "buyer01", 1);
        assertNull(jwtUtil.parse(token));
    }

    @Test
    @DisplayName("alg=none 降级攻击被拒绝")
    void algorithmNoneAttack() {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"uid\":1,\"username\":\"admin\",\"role\":3,\"exp\":9999999999}"
                        .getBytes(StandardCharsets.UTF_8));
        assertNull(jwtUtil.parse(header + "." + payload + "."));
    }

    @Test
    @DisplayName("空值与格式错误返回 null，不抛异常")
    void invalidInput() {
        assertNull(jwtUtil.parse(null));
        assertNull(jwtUtil.parse(""));
        assertNull(jwtUtil.parse("abc"));
        assertNull(jwtUtil.parse("a.b.c"));
    }

    @Test
    @DisplayName("换一把密钥签发的 token 不被接受")
    void wrongSecret() {
        JwtUtil_胡欣怡 other = new JwtUtil_胡欣怡("another-secret-key-xxxxxxxxxx", 24);
        String token = other.generate(1L, "admin", 3);
        assertNull(jwtUtil.parse(token), "密钥不同，签名必然不匹配");
    }
}
