package com.book.resale.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密器。
 * <p>
 * 只引入 spring-security-crypto（不含整个 Spring Security 过滤器链），
 * 目的是用 BCrypt 做密码存储，鉴权交给自定义的 JWT 拦截器。
 * <p>
 * BCrypt 的特点：每次加密同一明文得到的密文都不同（随机盐内置在密文里），
 * 因此校验只能用 matches(明文, 密文)，不能用"密文相等"判断。
 */
@Configuration
public class PasswordConfig_胡欣怡 {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
