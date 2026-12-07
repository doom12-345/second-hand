package com.book.resale.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * XSS 防护单元测试。
 * <p>
 * 全类不连数据库、不连 Redis、不起 Spring 容器，目标是一秒钟内跑完，
 * 任何人 clone 下来 {@code mvn test} 都能看到结果，不会因为环境没配而被跳过。
 * <p>
 * 覆盖三个入口：转义工具本身、JSON 请求体（Jackson 层）、URL 与表单参数（Filter 层）。
 */
class XssProtectionTest_胡欣怡 {

    // ==================== 1. 转义工具 ====================

    @Test
    @DisplayName("五个 HTML 危险字符全部转义")
    void escapeAllDangerousChars() {
        assertEquals("&lt;", XssEscaper_胡欣怡.escape("<"));
        assertEquals("&gt;", XssEscaper_胡欣怡.escape(">"));
        assertEquals("&amp;", XssEscaper_胡欣怡.escape("&"));
        assertEquals("&quot;", XssEscaper_胡欣怡.escape("\""));
        assertEquals("&#39;", XssEscaper_胡欣怡.escape("'"));
    }

    @Test
    @DisplayName("典型脚本注入串被整段转义")
    void escapeScriptTag() {
        String evil = "<script>alert('xss')</script>";
        String safe = XssEscaper_胡欣怡.escape(evil);
        assertEquals("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;", safe);
        // 转义后不再含任何可执行的标签起始符，这是本方案的核心保证
        assertEquals(false, safe.contains("<"));
    }

    @Test
    @DisplayName("无危险字符的文本原样返回，且不新建对象")
    void plainTextPassThrough() {
        String title = "Python 编程从入门到实践";
        assertSame(title, XssEscaper_胡欣怡.escape(title),
                "普通文本应直接返回原对象，避免每次请求都无谓地新建 StringBuilder");
    }

    @Test
    @DisplayName("null 与空串不报错")
    void nullAndEmpty() {
        assertNull(XssEscaper_胡欣怡.escape(null));
        assertEquals("", XssEscaper_胡欣怡.escape(""));
    }

    @Test
    @DisplayName("只转义一次：已含实体的文本会被再转义，不会出现三层")
    void escapeOnlyOnce() {
        // 一次：& 变 &amp;
        assertEquals("a&amp;lt;b", XssEscaper_胡欣怡.escape("a&lt;b"),
                "原串里的 & 被转义成 &amp;，说明只扫描了一遍，没有对生成结果二次处理");
        // 这也意味着转义不幂等：同一段文本过两次会变成 &amp;amp;。
        // 因此后端只转义一次，前端不要再转义 —— 这条约定写在 XssEscaper 类注释里。
    }

    // ==================== 2. JSON 请求体 ====================

    @Test
    @DisplayName("请求体字符串字段自动转义")
    void jsonBodyStringEscaped() throws Exception {
        ObjectMapper mapper = mapperWithXss();
        Account body = mapper.readValue(
                "{\"nickname\":\"<img src=x onerror=alert(1)>\",\"password\":\"p@ss\"}", Account.class);

        assertEquals("&lt;img src=x onerror=alert(1)&gt;", body.nickname);
    }

    @Test
    @DisplayName("密码字段豁免转义")
    void passwordNotEscaped() throws Exception {
        ObjectMapper mapper = mapperWithXss();
        // 密码里带 < 是合法字符，转义会改变其字节，BCrypt 校验时就对不上原文了
        Account body = mapper.readValue("{\"nickname\":\"ok\",\"password\":\"a<b>c&d\"}", Account.class);

        assertEquals("a<b>c&d", body.password, "密码必须原样保留，否则注册与登录两侧的哈希不一致");
    }

    @Test
    @DisplayName("嵌套对象与数组里的字符串同样被转义")
    void nestedFieldsEscaped() throws Exception {
        ObjectMapper mapper = mapperWithXss();
        Wrapper wrapper = mapper.readValue(
                "{\"items\":[{\"nickname\":\"<b>x</b>\"}],\"remark\":\"a&b\"}", Wrapper.class);

        assertNotNull(wrapper.items);
        assertEquals("&lt;b&gt;x&lt;/b&gt;", wrapper.items[0].nickname);
        assertEquals("a&amp;b", wrapper.remark);
    }

    // ==================== 3. URL / 表单参数 ====================

    @Test
    @DisplayName("查询参数被转义")
    void queryParamEscaped() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/books/search");
        request.addParameter("keyword", "<script>alert(1)</script>");

        XssRequestWrapper_胡欣怡 wrapper = new XssRequestWrapper_胡欣怡(request);

        assertEquals("&lt;script&gt;alert(1)&lt;/script&gt;", wrapper.getParameter("keyword"));
    }

    @Test
    @DisplayName("同名多值参数逐个转义")
    void multiValueParamEscaped() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/books/search");
        request.addParameter("tag", new String[]{"<a>", "b&c"});

        XssRequestWrapper_胡欣怡 wrapper = new XssRequestWrapper_胡欣怡(request);

        String[] values = wrapper.getParameterValues("tag");
        assertNotNull(values);
        assertEquals("&lt;a&gt;", values[0]);
        assertEquals("b&amp;c", values[1]);
    }

    @Test
    @DisplayName("getParameterMap 里所有值都已转义")
    void parameterMapEscaped() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/register");
        request.addParameter("username", "<i>x</i>");
        request.addParameter("nickname", "正常昵称");

        XssRequestWrapper_胡欣怡 wrapper = new XssRequestWrapper_胡欣怡(request);

        Map<String, String[]> map = wrapper.getParameterMap();
        assertEquals("&lt;i&gt;x&lt;/i&gt;", map.get("username")[0]);
        assertEquals("正常昵称", map.get("nickname")[0], "无危险字符的值不应被改动");
    }

    @Test
    @DisplayName("请求头不被改写（否则 JWT 验签必失败）")
    void headerUntouched() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/buyer/cart");
        String token = "Bearer eyJhbGciOiJIUzI1NiJ9.a<b>c";
        request.addHeader("Authorization", token);

        XssRequestWrapper_胡欣怡 wrapper = new XssRequestWrapper_胡欣怡(request);

        assertEquals(token, wrapper.getHeader("Authorization"));
    }

    // ==================== 测试辅助 ====================

    private ObjectMapper mapperWithXss() {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(String.class, new XssStringDeserializer_胡欣怡());
        return new ObjectMapper().registerModule(module);
    }

    /** 模拟请求体：只取两个字段，够验证豁免逻辑即可。 */
    public static class Account {
        public String nickname;
        public String password;
    }

    /** 模拟嵌套结构，验证 currentName 在嵌套层级下仍能取到真实字段名。 */
    public static class Wrapper {
        public Account[] items;
        public String remark;
    }
}
