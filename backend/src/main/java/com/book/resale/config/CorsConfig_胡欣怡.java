package com.book.resale.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置。
 * <p>
 * 前端工程和后端不在同一个端口（前端 5173 / 后端 8080），不配跨域浏览器会直接拦截。
 * 这里用 allowedOriginPatterns 而不是 allowedOrigins("*")，
 * 因为后者与 allowCredentials(true) 同时使用时会被浏览器拒绝。
 */
@Configuration
public class CorsConfig_胡欣怡 implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
