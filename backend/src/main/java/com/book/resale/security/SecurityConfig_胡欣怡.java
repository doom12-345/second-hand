package com.book.resale.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 安全模块装配入口。
 * <p>
 * 本类只声明密码编码器；安全模块的其余组件按职责分布在同包下：
 * JwtUtil 负责令牌签发与校验，AuthInterceptor 负责登录与角色校验，
 * XssFilter 与 XssStringDeserializer 负责输入过滤，
 * AesCipher 与 SensitiveTypeHandler 负责敏感字段加解密。
 * <p>
 * 仅引入 spring-security-crypto 用于 BCrypt 密码存储，未启用 Spring Security 过滤器链，
 * 鉴权由自定义 JWT 拦截器完成。
 * <p>
 * BCrypt 每次加密同一明文产生的密文不同，随机盐包含在密文中，
 * 因此校验只能调用 matches 方法，不能比较密文是否相等。
 */
@Configuration
public class SecurityConfig_胡欣怡 {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
