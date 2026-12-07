package com.book.resale.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * XSS 过滤器，把每个请求的参数包一层转义。
 * <p>
 * 与 {@link XssStringDeserializer_胡欣怡} 分工：本类管 URL / 表单参数，
 * 那个类管 JSON 请求体，两者互不重叠，避免同一个值被转义两次。
 * <p>
 * Order 设为最高优先级附近：必须在任何读取参数的组件（拦截器、Controller、
 * 日志切面）之前完成包装，否则它们拿到的是未转义的原值。
 * 但仍排在字符编码过滤器之后，确保参数已按 UTF-8 正确解码再转义。
 * <p>
 * 文件上传请求直接放行，不做包装 —— 一旦在这里调用 getParameterMap()，
 * 容器会提前把 multipart 请求体解析掉，后续 Controller 取文件时可能拿到空流。
 * 这也是文件上传的文本字段需要组员自己校验的原因，见 docs/安全设计说明。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class XssFilter_胡欣怡 extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(XssFilter_胡欣怡.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("multipart/")) {
            log.debug("文件上传请求跳过 XSS 参数包装 uri={}", request.getRequestURI());
            chain.doFilter(request, response);
            return;
        }
        chain.doFilter(new XssRequestWrapper_胡欣怡(request), response);
    }
}
