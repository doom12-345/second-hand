package com.book.resale.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JWT 签发与校验（HS256）。
 * <p>
 * 为什么自己实现而不用第三方库：依赖更少、逻辑可讲清楚，答辩能说清"签名怎么算、过期怎么判"。
 * <p>
 * 安全要点（本项目已覆盖）：
 * 1. 签名用 HmacSHA256，密钥来自配置文件，不在代码里硬编码；
 * 2. 校验前先检查 header 中的 alg 字段，拒绝 alg=none 等降级攻击；
 * 3. 比较签名用 MessageDigest.isEqual，避免逐字节比较带来的时序攻击；
 * 4. 校验 exp，过期即失效。
 */
@Component
public class JwtUtil_胡欣怡 {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil_胡欣怡.class);

    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Base64.Encoder urlEncoder = Base64.getUrlEncoder().withoutPadding();
    private final Base64.Decoder urlDecoder = Base64.getUrlDecoder();

    private final String secret;
    private final long expireHours;

    public JwtUtil_胡欣怡(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expire-hours:24}") long expireHours) {
        this.secret = secret;
        this.expireHours = expireHours;
    }

    /**
     * 签发 token。
     *
     * @param userId   用户主键
     * @param username 登录名
     * @param role     1 买家 2 卖家 3 管理员
     */
    public String generate(Long userId, String username, Integer role) {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("uid", userId);
        claims.put("username", username);
        claims.put("role", role);

        long now = Instant.now().getEpochSecond();
        claims.put("iat", now);
        claims.put("exp", now + expireHours * 3600);

        try {
            String header = urlEncoder.encodeToString(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
            String payload = urlEncoder.encodeToString(objectMapper.writeValueAsBytes(claims));
            String signingInput = header + "." + payload;
            return signingInput + "." + sign(signingInput);
        } catch (Exception e) {
            throw new IllegalStateException("签发 token 失败", e);
        }
    }

    /**
     * 校验并解析 token。
     *
     * @return 校验通过返回载荷；非法、被篡改或已过期返回 null
     */
    public Payload parse(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }
        try {
            // 1. 校验 header 的 alg，防止 alg=none 降级攻击
            String headerJson = new String(urlDecoder.decode(parts[0]), StandardCharsets.UTF_8);
            Map<?, ?> header = objectMapper.readValue(headerJson, Map.class);
            Object alg = header.get("alg");
            if (!"HS256".equals(alg)) {
                log.warn("拒绝非法 JWT header：alg={}", alg);
                return null;
            }

            // 2. 校验签名（恒定时间比较）
            String expected = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                log.warn("JWT 签名校验失败");
                return null;
            }

            // 3. 校验过期时间
            Map<?, ?> payload = objectMapper.readValue(urlDecoder.decode(parts[1]), Map.class);
            Object expObj = payload.get("exp");
            if (!(expObj instanceof Number exp)) {
                return null;
            }
            if (Instant.now().getEpochSecond() > exp.longValue()) {
                log.debug("JWT 已过期");
                return null;
            }

            Object uid = payload.get("uid");
            Object role = payload.get("role");
            if (!(uid instanceof Number)) {
                return null;
            }
            return new Payload(((Number) uid).longValue(),
                    String.valueOf(payload.get("username")),
                    role instanceof Number r ? r.intValue() : null);
        } catch (Exception e) {
            log.warn("JWT 解析异常：{}", e.getMessage());
            return null;
        }
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return urlEncoder.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }

    /**
     * token 载荷。
     */
    public record Payload(Long userId, String username, Integer role) {
    }
}
