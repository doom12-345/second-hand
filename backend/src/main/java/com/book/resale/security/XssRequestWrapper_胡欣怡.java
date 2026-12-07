package com.book.resale.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 请求包装器：把 URL 参数和表单参数里的危险字符转义。
 * <p>
 * 为什么要单独做一层：{@link XssStringDeserializer_胡欣怡} 只管 {@code @RequestBody}
 * 里的 JSON，而 {@code @RequestParam} 的查询参数、表单字段走的是 Servlet 的
 * parameter 机制，根本不过 Jackson。搜索框、备注这类输入恰好常走 GET 查询参数，
 * 只做 JSON 一侧等于漏了一半。
 * <p>
 * <b>刻意不处理的两处</b>：
 * 1. <b>请求体</b>不动。请求体由 Jackson 那一层处理，这里再动就是双重转义，
 *    库里会出现 &amp;amp;lt; 这种鬼东西。所以本类只覆盖 parameter 相关方法。
 * 2. <b>请求头</b>不动。Authorization 里是 JWT，任何改写都会导致验签失败。
 */
public class XssRequestWrapper_胡欣怡 extends HttpServletRequestWrapper {

    public XssRequestWrapper_胡欣怡(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        return XssEscaper_胡欣怡.escape(super.getParameter(name));
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            escaped[i] = XssEscaper_胡欣怡.escape(values[i]);
        }
        return escaped;
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        Map<String, String[]> source = super.getParameterMap();
        Map<String, String[]> target = new LinkedHashMap<>(source.size());
        for (Map.Entry<String, String[]> entry : source.entrySet()) {
            String[] values = entry.getValue();
            String[] escaped = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                escaped[i] = XssEscaper_胡欣怡.escape(values[i]);
            }
            target.put(entry.getKey(), escaped);
        }
        return target;
    }
}
