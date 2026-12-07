package com.book.resale.security;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * 登录校验 + 角色校验拦截器。
 * <p>
 * 执行顺序：
 * 1. OPTIONS 预检直接放行——跨域探测请求不带 token，拦了会让前端所有请求失败；
 * 2. 取 Authorization 头，必须是 "Bearer " 开头；
 * 3. 交给 JwtUtil_胡欣怡 校验（签名、alg、过期），失败返回 401；
 * 4. 校验通过则写入 UserContext_胡欣怡，然后做两道角色校验：
 *    先按 URL 前缀规则（PATH_ROLES），再看方法/类上的 @RequireRole_胡欣怡；
 * 5. 请求结束时清空 ThreadLocal（在 afterCompletion 里）。
 * <p>
 * 为什么直接往 response 写 JSON，而不是抛异常交给全局异常处理器：
 * 需要同时保证 HTTP 状态码是 401/403，前端和接口测试工具才能据此判断。
 * 抛异常时响应码默认为 200，只有 body 里的 code 是 401，网关和前端拦截器容易误判。
 */
@Component
public class AuthInterceptor_胡欣怡 implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor_胡欣怡.class);

    private static final String HEADER = "Authorization";
    private static final String BEARER = "Bearer ";

    /**
     * 路径前缀 → 允许访问的角色。这是「约定优于配置」的一道兜底。
     * <p>
     * 为什么要有它：@RequireRole_胡欣怡 写在方法上，靠人记。5 个人并行开发时，
     * 只要有一个人忘了写，管理接口就对所有登录用户敞开，而且不会有任何报错。
     * 这里按 URL 前缀定死权限边界，忘写注解也不会越权。
     * <p>
     * 管理员（role=3）在 seller / buyer 前缀下一律放行，方便后台代操作；
     * 但 /api/admin/ 前缀只允许管理员，反向不成立。
     * <p>
     * 前缀规则与 @RequireRole 是「同时满足」的关系，不是二选一。
     */
    private static final List<PathRole> PATH_ROLES = List.of(
            new PathRole("/api/admin/", new int[]{3}),
            new PathRole("/api/seller/", new int[]{2, 3}),
            new PathRole("/api/buyer/", new int[]{1, 2, 3})
    );

    private record PathRole(String prefix, int[] roles) {
    }

    private final JwtUtil_胡欣怡 jwtUtil;
    private final ObjectMapper objectMapper;

    public AuthInterceptor_胡欣怡(JwtUtil_胡欣怡 jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 静态资源等非 Controller 方法不做校验
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String header = request.getHeader(HEADER);
        if (header == null || !header.startsWith(BEARER)) {
            log.debug("缺少 token uri={}", request.getRequestURI());
            return reject(response, ResultCode_胡欣怡.UNAUTHORIZED);
        }

        JwtUtil_胡欣怡.Payload payload = jwtUtil.parse(header.substring(BEARER.length()).trim());
        if (payload == null) {
            return reject(response, ResultCode_胡欣怡.UNAUTHORIZED);
        }

        UserContext_胡欣怡.set(new UserContext_胡欣怡.CurrentUser(payload.userId(), payload.username(), payload.role()));

        int role = payload.role() == null ? -1 : payload.role();

        // 第一道：按 URL 前缀校验角色（不依赖注解，忘写注解也挡得住）
        for (PathRole rule : PATH_ROLES) {
            if (request.getRequestURI().startsWith(rule.prefix())) {
                if (Arrays.stream(rule.roles()).noneMatch(r -> r == role)) {
                    log.warn("拒绝越权访问（路径前缀规则） uri={} 允许角色={} 实际角色={} 用户={}",
                            request.getRequestURI(), Arrays.toString(rule.roles()), role, payload.username());
                    return reject(response, ResultCode_胡欣怡.FORBIDDEN);
                }
                break;
            }
        }

        // 第二道：方法或类上的 @RequireRole_胡欣怡
        RequireRole_胡欣怡 require = handlerMethod.getMethodAnnotation(RequireRole_胡欣怡.class);
        if (require == null) {
            require = handlerMethod.getBeanType().getAnnotation(RequireRole_胡欣怡.class);
        }
        if (require != null) {
            boolean allowed = Arrays.stream(require.value()).anyMatch(r -> r == role);
            if (!allowed) {
                log.warn("拒绝越权访问 uri={} 要求角色={} 实际角色={} 用户={}",
                        request.getRequestURI(), Arrays.toString(require.value()), role, payload.username());
                return reject(response, ResultCode_胡欣怡.FORBIDDEN);
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext_胡欣怡.clear();
    }

    private boolean reject(HttpServletResponse response, ResultCode_胡欣怡 resultCode) throws Exception {
        response.setStatus(resultCode.getCode());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(Result_胡欣怡.fail(resultCode)));
        return false;
    }
}
