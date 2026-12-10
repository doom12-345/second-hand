package com.book.resale.config;

import com.book.resale.security.AuthInterceptor_胡欣怡;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 层配置：注册登录拦截器。
 * <p>
 * 拦截范围是 /api/**，其余路径（doc.html、v3/api-docs、swagger 静态资源）天然不拦，
 * 否则接口文档页自己就被 401 挡住了。
 * <p>
 * 白名单只有五类，新增放行路径要慎重——放行等于不需要登录：
 * 1. /api/auth/login  登录接口本身；
 * 2. /api/health、/api/ping  健康检查，给部署和监控用，不能要求带 token；
 * 3. /api/home/hot-books  首页热门图书，游客也要能看。注意这里写的是精确路径，
 *    不能写成 /api/home/** —— 那样会把 /api/home/cache-stats 这类管理接口
 *    也一起放行，@RequireRole_胡欣怡 就形同虚设；
 * 4. /api/public/**  游客可读的公开数据（首页轮播、分类树、图书详情等）。
 *    这是给组员准备的唯一一个「可以整段放行」的前缀：只有不需要登录的数据才放这里，
 *    管理类接口一律不许挂到 /api/public 下面；
 * 5. /api/auth/register  注册接口，访客还没有账号，必须放行。
 */
@Configuration
public class WebMvcConfig_胡欣怡 implements WebMvcConfigurer {

    private final AuthInterceptor_胡欣怡 authInterceptor;

    public WebMvcConfig_胡欣怡(AuthInterceptor_胡欣怡 authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/health",
                        "/api/ping",
                        "/api/home/hot-books",
                        "/api/public/**"
                );
    }
}
