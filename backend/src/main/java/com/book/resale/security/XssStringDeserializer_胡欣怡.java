package com.book.resale.security;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

/**
 * JSON 请求体里的字符串统一转义。
 * <p>
 * 挂在 Jackson 的 String 反序列化上，等于给「所有 @RequestBody 里的字符串字段」
 * 装了一道自动阀门：组员写 Controller 时不需要记得调 XSS 过滤，
 * 只要参数是从请求体反序列化来的，就已经转义过了。
 * <p>
 * 为什么不用 Filter 处理请求体：
 * Filter 拿到的是一整段 JSON 文本，只能对整段做字符串替换，分不清哪个是密码、
 * 哪个是图书简介；而且替换会改变字节长度，需要手工重设 Content-Length，
 * 一旦后续有人加了字符集转换就容易出错。挂在 Jackson 上可以精确到字段。
 * <p>
 * <b>豁免字段</b>：密码类字段不转义。原因是 BCrypt 只认原始字节，
 * 转义会改变密码内容（虽然注册和登录两侧一致也能登录成功），
 * 但会让「用户输入的密码」和「系统里存的密码」不是同一个东西，
 * 排查问题时很容易被误导。密码本身也不会回显到页面，不存在 XSS 面。
 */
public class XssStringDeserializer_胡欣怡 extends JsonDeserializer<String> {

    /**
     * 豁免转义的字段名（统一转小写比较，兼容前端传 password / Password）。
     * <p>
     * 新增登录类接口时如果字段名不在这个名单里，密码会被转义，
     * 表现为「注册能成功、登录一直失败」——遇到这个现象先查这里。
     */
    private static final Set<String> EXEMPT_FIELDS = Set.of(
            "password",
            "oldpassword",
            "newpassword",
            "confirmpassword",
            "captcha",
            "token"
    );

    @Override
    public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String raw = p.getValueAsString();
        if (raw == null) {
            return null;
        }
        String fieldName = p.currentName();
        if (fieldName != null && EXEMPT_FIELDS.contains(fieldName.toLowerCase(Locale.ROOT))) {
            return raw;
        }
        return XssEscaper_胡欣怡.escape(raw);
    }
}
