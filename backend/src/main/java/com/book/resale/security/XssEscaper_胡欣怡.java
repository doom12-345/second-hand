package com.book.resale.security;

/**
 * HTML 转义工具，XSS 防护的底层实现。
 * <p>
 * 需求 6.2 要求「对用户输入做 XSS 过滤」。本项目采用最经典的<b>输入转义</b>策略：
 * 用户提交的文本在进入系统时就把 &lt; &gt; &quot; &#39; &amp; 五个字符换成 HTML 实体，
 * 于是 {@code <script>alert(1)</script>} 落到库里是
 * {@code &lt;script&gt;alert(1)&lt;/script&gt;}，无论谁把它拼进页面都只是显示成一串字符，
 * 不会被执行。
 * <p>
 * 为什么选这个策略，而不是「拦关键字」：
 * 关键字黑名单永远拦不全（{@code <img onerror>}、{@code <svg onload>}、
 * 大小写混写、编码绕过），而转义是白名单思路——只允许普通字符原样通过，
 * 危险字符一律变成无害的文本，绕不过去。
 * <p>
 * 两点必须知道的取舍：
 * 1. <b>不支持富文本</b>。商品描述里如果贴了 &lt;br&gt; 换行标签，会被当成文字显示出来。
 *    本项目没有富文本编辑需求（图书描述是纯文本），所以这个代价可以接受；
 *    如果将来要做富文本，必须换成「富文本白名单过滤 + 输出编码」，不能沿用本类。
 * 2. <b>只处理一次</b>。转义结果存库，读出来原样返回，不再反向解密。
 *    因此前端拿到的 title 里如果有 &amp;lt; 这样的内容，说明当年录入时就带着实体，
 *    直接 setText 展示即可，<b>不要再用 innerHTML</b>，也不要在前端重复转义，
 *    否则会显示成 &amp;amp;lt;。
 */
public final class XssEscaper_胡欣怡 {

    private XssEscaper_胡欣怡() {
    }

    /**
     * 把 HTML 危险字符替换成实体。null 与空串原样返回。
     * <p>
     * 注意处理顺序：必须逐字符扫描一次，不能先替换 &amp; 再替换 &lt;，
     * 否则 &amp; 那一步产生的 &amp;amp; 会被后续规则再处理一遍，出现双重转义。
     * 本实现一次遍历完成，每个原字符只被消费一次，天然避免该问题。
     */
    public static String escape(String raw) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }
        if (!hasDangerousChar(raw)) {
            // 绝大多数请求（书名、昵称、地址）不含这五个字符，直接返回原对象，
            // 省掉一次字符串构造，也不改变调用方手上的引用。
            return raw;
        }
        StringBuilder sb = new StringBuilder(raw.length() + 16);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** 快速判断是否含需要转义的字符，用于跳过无谓的字符串拼接。 */
    private static boolean hasDangerousChar(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '<' || c == '>' || c == '&' || c == '"' || c == '\'') {
                return true;
            }
        }
        return false;
    }
}
