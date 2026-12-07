package com.book.resale.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 代码级安全规约检查。
 * <p>
 * 需求 6.2 写了「所有 SQL 使用参数化查询，禁止字符串拼接」，
 * 但这句话本身没有强制力 —— 5 个人并行开发，只要有一个人为了图快写了
 * {@code ${orderBy}} 或把用户输入拼进 SQL，注入漏洞就成立了，而且代码能正常跑，
 * 不会报任何错。
 * <p>
 * 所以这里把规约变成<b>测试</b>：每次 {@code mvn test} 都扫一遍源码，
 * 出现拼接就红。组员提交前自己就能发现，不用等上线后被查。
 * <p>
 * 扫描范围只有 {@code src/main/java} 与 {@code src/main/resources/mapper}，
 * 不扫测试代码（测试里造数据用拼接无所谓，而且不该为它增加负担）。
 */
class SecurityGuardTest_胡欣怡 {

    private static final Path JAVA_SRC = Paths.get("src/main/java");
    private static final Path MAPPER_XML = Paths.get("src/main/resources/mapper");

    /**
     * 允许出现 ${} 的文件白名单（相对路径 + 理由）。
     * <p>
     * 目前为空 —— 空着才是正常状态。如果将来确实需要动态列名（比如报表导出），
     * 必须在白名单里登记，并在同处写清为什么这里的拼接是安全的（列名必须来自枚举，
     * 不能来自前端参数）。否则就是给注入留后门。
     */
    private static final List<String> ALLOWED_DOLLAR_BRACE = List.of();

    // ==================== 检查一：SQL 拼接 ====================

    /**
     * 只盯「真正承载 SQL 的位置」：注解式 SQL 与 Wrapper 的字符串入参。
     * <p>
     * 不能全文件找 ${} —— Spring 自己的 {@code @Value("${app.cache.enabled}")}
     * 用的也是同一套语法，全文件扫会把它一起判成注入，属于检查器误报。
     * 实测第一版就是这么写的，5 处全错。
     */
    private static final Pattern SQL_ANNOTATION = Pattern.compile(
            "@(?:Select|Update|Insert|Delete)\\s*\\((?:[^()\"]|\"[^\"]*\")*\\)",
            Pattern.DOTALL);

    /** Wrapper 上的自由文本口子，能塞任意 SQL 片段，是注解之外的第二个入口。 */
    private static final Pattern WRAPPER_RAW_SQL = Pattern.compile(
            "\\.(?:last|apply|inSql|having|exists)\\s*\\(\\s*\"[^\"]*\"");

    @Test
    @DisplayName("全工程不存在 MyBatis ${} 拼接")
    void noSqlConcatenation() throws IOException {
        List<String> violations = new ArrayList<>();

        for (Path file : javaFiles()) {
            String code = stripComments(read(file));

            Matcher annotation = SQL_ANNOTATION.matcher(code);
            while (annotation.find()) {
                if (annotation.group().contains("${")) {
                    violations.add(file.getFileName() + " → " + oneLine(annotation.group()));
                }
            }

            Matcher wrapper = WRAPPER_RAW_SQL.matcher(code);
            while (wrapper.find()) {
                if (wrapper.group().contains("${")) {
                    violations.add(file.getFileName() + " → " + oneLine(wrapper.group()));
                }
            }
        }

        for (Path file : xmlFiles()) {
            String xml = stripXmlComments(read(file));
            if (xml.contains("${")) {
                violations.add(file + " 出现 ${} 拼接");
            }
        }

        violations.removeIf(v -> ALLOWED_DOLLAR_BRACE.stream().anyMatch(v::contains));

        assertTrue(violations.isEmpty(),
                """
                        发现 SQL 字符串拼接，这是注入漏洞的直接来源。
                        MyBatis 里 ${} 是原样替换，#{} 才是预编译占位符。
                        正确写法：#{} 或 QueryWrapper 的 eq/like 方法（同样走预编译）。
                        错误写法：${} / last("...") 里拼变量 / apply("id = " + id)。
                        违规位置：
                        """ + String.join("\n", violations));
    }

    // ==================== 检查二：日志泄露敏感字段 ====================

    @Test
    @DisplayName("日志调用不直接打印密码、身份证、银行账号")
    void noSensitiveDataInLog() throws IOException {
        // 只认这三个词，不做泛化匹配，避免把正常变量也判成违规
        String[] sensitive = {"password", "idcardno", "accountno"};

        List<String> violations = new ArrayList<>();
        for (Path file : javaFiles()) {
            String code = stripComments(read(file));
            for (String line : code.split("\n")) {
                if (!line.contains("log.")) {
                    continue;
                }
                // 关键：先剥掉字符串字面量，只看真正参与拼接的变量。
                // 否则 log.error("password 是否填对了") 这种提示文案会被误判 ——
                // 它并没有打印任何密码值。实测第一版就是这么错的。
                String expressions = line.replaceAll("\"[^\"]*\"", "\"\"");
                String lower = expressions.toLowerCase(Locale.ROOT);
                for (String word : sensitive) {
                    if (lower.contains(word)) {
                        violations.add(file.getFileName() + " → " + line.trim());
                        break;
                    }
                }
            }
        }

        assertTrue(violations.isEmpty(),
                """
                        日志里直接打了敏感字段。控制台和日志文件是不加密的，
                        一旦截图进文档、或者日志被同事拷走，等于直接泄露。
                        做法：打印脱敏后的值（见 MaskUtil_胡欣怡.maskPassword 等），
                        或者只打用户 id，不打具体内容。
                        违规位置：
                        """ + String.join("\n", violations));
    }

    // ==================== 辅助 ====================

    private List<Path> javaFiles() throws IOException {
        if (!Files.isDirectory(JAVA_SRC)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(JAVA_SRC)) {
            return stream.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        }
    }

    private List<Path> xmlFiles() throws IOException {
        if (!Files.isDirectory(MAPPER_XML)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(MAPPER_XML)) {
            return stream.filter(p -> p.toString().endsWith(".xml")).collect(Collectors.toList());
        }
    }

    /** 把多行 SQL 压成一行，报错信息才看得清是哪一条。 */
    private String oneLine(String text) {
        return text.replaceAll("\s+", " ").trim();
    }

    private String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    /**
     * 去掉 Java 注释，避免注释里提到 ${} 触发误报。
     * <p>
     * 用正则整体删除而不是逐行判断，是因为块注释能跨行、行内也能混着注释和代码。
     * 代价是字符串字面量里的 {@code //}（例如 URL）后面的内容会被一起删掉，
     * 这只会导致<b>漏检</b>、不会误报 —— 对本检查是可接受的方向。
     */
    private String stripComments(String code) {
        return code.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("//[^\\n]*", "");
    }

    /** 去掉 XML 注释，同理。 */
    private String stripXmlComments(String xml) {
        return xml.replaceAll("(?s)<!--.*?-->", "");
    }
}
