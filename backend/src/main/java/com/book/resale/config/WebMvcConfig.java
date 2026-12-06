package com.book.resale.config;

import com.book.resale.security.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 层配置：注册登录拦截器。
 * <p>
 * 拦截范围是 /api/**，其余路径（doc.html、v3/api-docs、swagger 静态资源）天然不拦，
 * 否则接口文档页自己就被 401 挡住了。
 * <p>
 * 白名单只有三类，新增放行路径要慎重——放行等于不需要登录：
 * 1. /api/auth/login  登录接口本身；
 * 2. /api/health、/api/ping  健康检查，给部署和监控用，不能要求带 token；
 * 3. 以后如需开放注册，在这里加 /api/auth/register。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/health",
                        "/api/ping"
                );
    }
}
