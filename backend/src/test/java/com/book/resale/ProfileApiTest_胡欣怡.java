package com.book.resale;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

/**
 * 修改个人信息接口测试。
 * <p>
 * 这个接口与注册共用一套字段规则和手机号唯一校验，所以验证重点不是「能不能改」，
 * 而是三件容易出错的事：字段规则是否真的和注册一致、改手机号时有没有排除自己、
 * 请求体里塞别人的 id 能不能越权。
 * <p>
 * 用例全部使用临时账号，不碰演示数据。结束后按用户名前缀物理删除。
 */
@DisplayName("修改个人信息")
class ProfileApiTest_胡欣怡 extends BaseApiTest_胡欣怡 {

    private static final String USER = "profiletest01";
    private static final String PHONE = "13911110001";
    private static final String PWD = "abc123456";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanup() {
        jdbcTemplate.update("DELETE FROM user_info WHERE username LIKE 'profiletest%'");
    }

    /** 注册一个临时账号并返回 token，作为被测试的普通用户。 */
    private String newAccount(String username, String phone) throws Exception {
        JsonNode json = call(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"phone\":\"" + phone
                        + "\",\"password\":\"" + PWD + "\"}"));
        assertEquals(200, json.path("code").asInt(), "测试前置注册失败：" + json);
        return json.path("data").path("token").asText();
    }

    private JsonNode update(String token, String body) throws Exception {
        return call(put("/api/auth/profile")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private String column(String username, String name) {
        return jdbcTemplate.queryForObject(
                "SELECT " + name + " FROM user_info WHERE username = ?", String.class, username);
    }

    private int countByPhone(String phone) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_info WHERE phone = ?", Integer.class, phone);
        return n == null ? 0 : n;
    }

    @Test
    @DisplayName("修改昵称，库里与 /me 都返回新值")
    void updateNickname() throws Exception {
        String token = newAccount(USER, PHONE);

        JsonNode json = update(token, "{\"nickname\":\"改过的昵称\"}");

        assertEquals(200, json.path("code").asInt(), "修改昵称应成功，实际返回：" + json);
        assertEquals("改过的昵称", json.path("data").path("nickname").asText(), "响应里应带上更新后的昵称");
        assertEquals("改过的昵称", column(USER, "nickname"), "库里应写入新昵称");

        JsonNode me = call(get("/api/auth/me").header("Authorization", "Bearer " + token));
        assertEquals("改过的昵称", me.path("data").path("nickname").asText());
    }

    @Test
    @DisplayName("修改手机号后旧号释放，新号生效")
    void updatePhone() throws Exception {
        String token = newAccount(USER, PHONE);
        String newPhone = "13911110002";

        JsonNode json = update(token, "{\"phone\":\"" + newPhone + "\"}");

        assertEquals(200, json.path("code").asInt(), "修改手机号应成功，实际返回：" + json);
        assertEquals(newPhone, column(USER, "phone"));
        assertEquals(0, countByPhone(PHONE), "旧手机号应被释放，可以被其他账号使用");
    }

    @Test
    @DisplayName("改成别人的手机号返回 1006")
    void duplicatePhoneRejected() throws Exception {
        String token = newAccount(USER, PHONE);
        String otherPhone = "13911110009";
        newAccount("profiletest02", otherPhone);

        JsonNode json = update(token, "{\"phone\":\"" + otherPhone + "\"}");

        assertEquals(1006, json.path("code").asInt(), "手机号与他人重复应返回 1006，实际返回：" + json);
        assertEquals(PHONE, column(USER, "phone"), "校验失败不应改动原手机号");
    }

    @Test
    @DisplayName("不传手机号或传回自己的号不算重复")
    void keepingOwnPhonePasses() throws Exception {
        String token = newAccount(USER, PHONE);

        JsonNode json = update(token, "{\"phone\":\"" + PHONE + "\",\"nickname\":\"换个昵称\"}");

        assertEquals(200, json.path("code").asInt(),
                "提交自己的手机号应视为未变更，不能判定为重复。实际返回：" + json);
        assertEquals("换个昵称", column(USER, "nickname"));
    }

    @Test
    @DisplayName("手机号格式非法被参数校验拦下，规则与注册一致")
    void invalidPhoneRejected() throws Exception {
        String token = newAccount(USER, PHONE);

        JsonNode json = update(token, "{\"phone\":\"12345\"}");

        assertEquals(400, json.path("code").asInt(), "手机号格式非法应返回 400，实际返回：" + json);
        assertEquals(PHONE, column(USER, "phone"), "校验失败不应改动原手机号");
    }

    @Test
    @DisplayName("邮箱格式非法被拦下，传空串可清空")
    void emailRuleAndClear() throws Exception {
        String token = newAccount(USER, PHONE);

        JsonNode bad = update(token, "{\"email\":\"not-an-email\"}");
        assertEquals(400, bad.path("code").asInt(), "邮箱格式非法应返回 400，实际返回：" + bad);

        JsonNode ok = update(token, "{\"email\":\"buyer@example.com\"}");
        assertEquals(200, ok.path("code").asInt(), "合法邮箱应能写入，实际返回：" + ok);
        assertEquals("buyer@example.com", column(USER, "email"));

        JsonNode cleared = update(token, "{\"email\":\"\"}");
        assertEquals(200, cleared.path("code").asInt(), "传空串应视为清空，实际返回：" + cleared);
        assertEquals("", column(USER, "email"), "清空后落库为空串");
    }

    @Test
    @DisplayName("性别越界被拦下")
    void invalidGenderRejected() throws Exception {
        String token = newAccount(USER, PHONE);

        JsonNode json = update(token, "{\"gender\":3}");

        assertEquals(400, json.path("code").asInt(), "性别只能取 0 到 2，实际返回：" + json);
    }

    @Test
    @DisplayName("空请求体返回成功且不改动数据")
    void emptyBodyKeepsData() throws Exception {
        String token = newAccount(USER, PHONE);
        String before = column(USER, "nickname");

        JsonNode json = update(token, "{}");

        assertEquals(200, json.path("code").asInt(), "没传任何字段时不应报错，实际返回：" + json);
        assertEquals(before, column(USER, "nickname"), "未传字段不应改动数据");
    }

    @Test
    @DisplayName("未登录返回 401")
    void noTokenReturns401() throws Exception {
        MvcResult result = callRaw(put("/api/auth/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nickname\":\"匿名\"}"));

        assertEquals(401, result.getResponse().getStatus(), "未登录必须是 401");
        assertEquals(401, json(result).path("code").asInt());
    }

    @Test
    @DisplayName("请求体里塞别人的 id 也改不到别人")
    void bodyIdIsIgnored() throws Exception {
        String token = newAccount(USER, PHONE);
        Long buyerId = jdbcTemplate.queryForObject(
                "SELECT id FROM user_info WHERE username = 'buyer01'", Long.class);
        String buyerNickname = column("buyer01", "nickname");

        JsonNode json = update(token, "{\"id\":" + buyerId + ",\"nickname\":\"被改的人\"}");

        assertEquals(200, json.path("code").asInt(), "接口只认 token 里的身份，多余字段应被忽略。实际返回：" + json);
        assertEquals("被改的人", column(USER, "nickname"), "改的应该是当前登录人");
        assertEquals(buyerNickname, column("buyer01", "nickname"), "别人的昵称不能被改动");
        assertNotEquals("被改的人", column("buyer01", "nickname"));
    }

    @Test
    @DisplayName("修改后原 token 仍然可用，不需要重新登录")
    void tokenStillValidAfterUpdate() throws Exception {
        String token = newAccount(USER, PHONE);

        assertEquals(200, update(token, "{\"nickname\":\"改名后\"}").path("code").asInt());

        JsonNode me = call(get("/api/auth/me").header("Authorization", "Bearer " + token));
        assertEquals(200, me.path("code").asInt(), "token 只含 id 与角色，改资料不影响其有效性");
        assertEquals(USER, me.path("data").path("username").asText());
        assertTrue(me.path("data").path("nickname").asText().length() > 0);
    }
}
