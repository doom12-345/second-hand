package com.book.resale;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 注册接口测试。
 * <p>
 * 注册是全系统唯一一个不登录就能写入用户表的入口，风险集中在三处：
 * 密码是否真的以密文落库、注册出来的账号能不能立刻登录、重复注册和非法输入是否被挡住。
 * 三类各有用例，另有一条串起 BCrypt 与 JWT 的完整链路。
 * <p>
 * 用例会往 user_info 写数据，结束后按用户名前缀物理删除，不影响演示数据。
 */
@DisplayName("注册")
class RegisterApiTest_胡欣怡 extends BaseApiTest_胡欣怡 {

    private static final String USER = "regtest01";
    private static final String PHONE = "13900000001";
    private static final String PWD = "abc123456";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanup() {
        // 走 JDBC 直接删，绕开 @TableLogic 的逻辑删除，避免残留记录影响重复运行
        jdbcTemplate.update("DELETE FROM user_info WHERE username LIKE 'regtest%'");
    }

    private JsonNode register(String username, String phone, String password, String extraJson) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"phone\":\"" + phone
                + "\",\"password\":\"" + password + "\"" + extraJson + "}";
        return call(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    @DisplayName("注册成功，返回 token 且响应体不含密码")
    void registerSuccess() throws Exception {
        JsonNode json = register(USER, PHONE, PWD, "");

        assertEquals(200, json.path("code").asInt(), "注册应成功，实际返回：" + json);
        assertFalse(json.path("data").path("token").asText().isBlank(), "注册后应直接返回 token");
        assertEquals(USER, json.path("data").path("user").path("username").asText());
        assertEquals(1, json.path("data").path("user").path("role").asInt(), "不传 role 时默认注册为买家");
        assertTrue(json.path("data").path("user").path("password").isMissingNode(),
                "响应里不能出现 password 字段");
    }

    @Test
    @DisplayName("密码以 BCrypt 密文落库，不是明文")
    void passwordStoredAsBcrypt() throws Exception {
        assertEquals(200, register(USER, PHONE, PWD, "").path("code").asInt());

        String stored = jdbcTemplate.queryForObject(
                "SELECT password FROM user_info WHERE username = ?", String.class, USER);

        assertNotEquals(PWD, stored, "库里不能存明文密码");
        assertTrue(stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"),
                "BCrypt 密文应以 $2a/$2b/$2y 开头，实际为：" + stored);
        assertEquals(60, stored.length(), "BCrypt 密文固定 60 个字符");
    }

    @Test
    @DisplayName("注册后可以用新账号和新密码登录")
    void canLoginAfterRegister() throws Exception {
        assertEquals(200, register(USER, PHONE, PWD, "").path("code").asInt());

        JsonNode login = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + USER + "\",\"password\":\"" + PWD + "\"}"));

        assertEquals(200, login.path("code").asInt(), "刚注册的账号应能登录，实际返回：" + login);
        assertEquals(USER, login.path("data").path("user").path("username").asText());
    }

    @Test
    @DisplayName("注册返回的 token 能直接访问需要登录的接口")
    void registerTokenWorks() throws Exception {
        String token = register(USER, PHONE, PWD, "").path("data").path("token").asText();
        assertFalse(token.isBlank(), "注册未返回 token");

        JsonNode me = call(get("/api/auth/me").header("Authorization", "Bearer " + token));

        assertEquals(200, me.path("code").asInt(), "注册签发的 token 应通过拦截器校验，实际返回：" + me);
        assertEquals(USER, me.path("data").path("username").asText());
    }

    @Test
    @DisplayName("用户名重复返回 1005")
    void duplicateUsername() throws Exception {
        assertEquals(200, register(USER, PHONE, PWD, "").path("code").asInt());

        JsonNode again = register(USER, "13900000002", PWD, "");

        assertEquals(1005, again.path("code").asInt(), "用户名重复应返回 1005，实际返回：" + again);
    }

    @Test
    @DisplayName("手机号重复返回 1006")
    void duplicatePhone() throws Exception {
        assertEquals(200, register(USER, PHONE, PWD, "").path("code").asInt());

        JsonNode again = register("regtest02", PHONE, PWD, "");

        assertEquals(1006, again.path("code").asInt(), "手机号重复应返回 1006，实际返回：" + again);
    }

    @Test
    @DisplayName("密码过短被参数校验拦下")
    void tooShortPassword() throws Exception {
        JsonNode json = register(USER, PHONE, "12345", "");

        assertEquals(400, json.path("code").asInt(), "密码不足 6 位应被拦截，实际返回：" + json);
        assertEquals(0, countUser(USER), "校验失败不应写入数据库");
    }

    @Test
    @DisplayName("用户名格式不合规被参数校验拦下")
    void invalidUsername() throws Exception {
        JsonNode json = register("a", PHONE, PWD, "");

        assertEquals(400, json.path("code").asInt(), "用户名过短应被拦截，实际返回：" + json);
        assertEquals(0, countUser("a"), "校验失败不应写入数据库");
    }

    @Test
    @DisplayName("不接受注册管理员账号")
    void cannotRegisterAsAdmin() throws Exception {
        JsonNode json = register(USER, PHONE, PWD, ",\"role\":3");

        assertEquals(400, json.path("code").asInt(), "role=3 应被拦截，实际返回：" + json);
        assertEquals(0, countUser(USER), "越权注册不应写入数据库");
    }

    @Test
    @DisplayName("注册卖家账号时角色为 2")
    void registerAsSeller() throws Exception {
        JsonNode json = register(USER, PHONE, PWD, ",\"role\":2");

        assertEquals(200, json.path("code").asInt(), "注册卖家应成功，实际返回：" + json);
        assertEquals(2, json.path("data").path("user").path("role").asInt());
    }

    private int countUser(String username) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_info WHERE username = ?", Integer.class, username);
        return n == null ? 0 : n;
    }
}
