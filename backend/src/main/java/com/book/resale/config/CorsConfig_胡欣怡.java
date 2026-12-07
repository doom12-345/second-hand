package com.book.resale.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * 跨域配置。
 * <p>
 * 前端工程和后端不在同一个端口（前端 5173 / 后端 8080），不配跨域浏览器会直接拦截。
 * <p>
 * <b>原始写法有两个安全问题，这里都改掉了</b>：
 * <ol>
 *   <li>原来写 {@code allowedOriginPatterns("*")}，等于<b>任何网站</b>都能跨域调我们的接口。
 *       配合下面的 {@code allowCredentials(true)}，第三方页面可以把用户浏览器的请求
 *       带着凭证打过来，属于典型的配置层漏洞。现在改成从 {@code app.cors.allowed-origins}
 *       读白名单，只有本地开发地址放行。</li>
 *   <li>原来开着 {@code allowCredentials(true)}。本项目用 JWT 放在 Authorization 头里，
 *       <b>不依赖 Cookie</b>，这个开关没有存在的必要，关掉可以减少一大类 CSRF 风险。
 *       如果将来真的改用 Cookie 存 token，再把它打开，同时务必补 CSRF 防护。</li>
 * </ol>
 * 组员前端换端口时，改 yml 里的白名单即可，不用动这段代码。
 */
@Configuration
public class CorsConfig_胡欣怡 implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(CorsConfig_胡欣怡.class);

    private final String[] allowedOrigins;

    public CorsConfig_胡欣怡(@Value("${app.cors.allowed-origins}") String[] allowedOrigins) {
        // yml 里用逗号分隔注入数组，顺手去掉空格，
        // 避免有人写成 "http://localhost:5173, http://localhost:3000"（逗号后有空格）时对不上
        this.allowedOrigins = Arrays.stream(allowedOrigins)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        log.info("跨域白名单：{}", Arrays.toString(allowedOrigins));
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Authorization")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
