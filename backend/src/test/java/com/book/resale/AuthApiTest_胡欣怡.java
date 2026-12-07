package com.book.resale;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 登录与权限的接口测试。
 * <p>
 * 覆盖三类：能不能登进来（认证）、进来以后能做什么（授权）、出错时返回什么（约定）。
 * 这些是最容易被后续改动悄悄破坏的部分，所以每次改代码都应该跑一遍。
 */
@DisplayName("认证与权限")
class AuthApiTest_胡欣怡 extends BaseApiTest_胡欣怡 {

    @Test
    @DisplayName("正确账号密码登录成功，返回 token 且不泄露密码字段")
    void loginSuccess() throws Exception {
        JsonNode json = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"buyer01\",\"password\":\"" + DEMO_PASSWORD + "\"}"));

        assertEquals(200, json.path("code").asInt(), "登录应返回业务码 200，实际返回：" + json);
        String token = json.path("data").path("token").asText();
        assertFalse(token.isBlank(), "token 不能为空");
        assertEquals("buyer01", json.path("data").path("user").path("username").asText());
        assertEquals(1, json.path("data").path("user").path("role").asInt(), "buyer01 的角色应为 1");
        assertTrue(json.path("data").path("user").path("password").isMissingNode(),
                "响应里不能出现 password 字段（哪怕是密文）");
        assertTrue(json.path("data").path("expiresIn").asLong() > 0, "应返回 token 有效期");
    }

    @Test
    @DisplayName("密码错误与账号不存在返回完全相同的提示（防账号枚举）")
    void wrongPasswordAndUnknownUserIndistinguishable() throws Exception {
        JsonNode wrongPwd = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"buyer01\",\"password\":\"definitely-wrong\"}"));
        JsonNode noSuchUser = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user_that_does_not_exist\",\"password\":\"definitely-wrong\"}"));

        assertEquals(wrongPwd.path("code").asInt(), noSuchUser.path("code").asInt(), "两种情况业务码必须一致");
        assertEquals(wrongPwd.path("message").asText(), noSuchUser.path("message").asText(),
                "两种情况提示文案必须一字不差，否则攻击者可以据此判断账号是否存在");
        assertNotEquals(200, wrongPwd.path("code").asInt(), "密码错误不应返回成功");
    }

    @Test
    @DisplayName("未带 token 访问受保护接口返回 HTTP 401")
    void noTokenReturns401() throws Exception {
        MvcResult result = callRaw(get("/api/auth/me"));
        assertEquals(401, result.getResponse().getStatus(), "HTTP 状态码必须是 401，不能是 200 + body.code=401");
        assertEquals(401, json(result).path("code").asInt());
    }

    @Test
    @DisplayName("token 被篡改返回 401")
    void tamperedTokenReturns401() throws Exception {
        String token = loginAsBuyer();
        String tampered = token.substring(0, token.length() - 5) + "AAAAA";

        MvcResult result = callRaw(get("/api/auth/me").header("Authorization", bearer(tampered)));
        assertEquals(401, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("token 缺少 Bearer 前缀返回 401")
    void tokenWithoutBearerPrefixReturns401() throws Exception {
        String token = loginAsBuyer();

        MvcResult result = callRaw(get("/api/auth/me").header("Authorization", token));
        assertEquals(401, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("带正确 token 能取到当前用户")
    void meReturnsCurrentUser() throws Exception {
        String token = loginAsBuyer();

        JsonNode json = call(get("/api/auth/me").header("Authorization", bearer(token)));
        assertEquals(200, json.path("code").asInt());
        assertEquals("buyer01", json.path("data").path("username").asText());
    }

    @Test
    @DisplayName("买家访问管理员接口返回 403")
    void buyerForbiddenOnAdminApi() throws Exception {
        String token = loginAsBuyer();

        MvcResult result = callRaw(get("/api/auth/admin-check").header("Authorization", bearer(token)));
        assertEquals(403, result.getResponse().getStatus(), "越权必须是 403（不是 401，也不是 500）");
        assertEquals(403, json(result).path("code").asInt());
    }

    @Test
    @DisplayName("卖家同样不能访问管理员接口")
    void sellerForbiddenOnAdminApi() throws Exception {
        String token = loginAsSeller();

        MvcResult result = callRaw(get("/api/auth/admin-check").header("Authorization", bearer(token)));
        assertEquals(403, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("管理员访问管理员接口返回 200")
    void adminAllowedOnAdminApi() throws Exception {
        String token = loginAsAdmin();

        JsonNode json = call(get("/api/auth/admin-check").header("Authorization", bearer(token)));
        assertEquals(200, json.path("code").asInt(), "管理员应能访问，实际返回：" + json);
    }

    @Test
    @DisplayName("用户名密码为空返回业务码 400")
    void blankCredentialsReturn400() throws Exception {
        JsonNode json = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"password\":\"\"}"));

        assertEquals(400, json.path("code").asInt(), "参数校验失败应返回业务码 400，实际：" + json);
    }

    @Test
    @DisplayName("重复校验时提示顺序稳定（不会这次用户名在前、下次密码在前）")
    void validationMessageOrderIsStable() throws Exception {
        String first = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content("{}")).path("message").asText();
        String second = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON).content("{}")).path("message").asText();

        assertEquals(first, second, "同一份参数两次请求，提示顺序必须一致");
    }

    @Test
    @DisplayName("访问不存在的路径返回真实 HTTP 404")
    void unknownPathReturns404() throws Exception {
        MvcResult result = callRaw(get("/api/no-such-endpoint"));
        assertEquals(404, result.getResponse().getStatus(),
                "HTTP 状态码必须是 404。若这里是 200，说明请求被兜底成了'成功'，接口测试工具会误判");
    }

    @Test
    @DisplayName("请求方法不对返回真实 HTTP 405")
    void wrongMethodReturns405() throws Exception {
        MvcResult result = callRaw(delete("/api/auth/login"));
        assertEquals(405, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("跨域预检 OPTIONS 不带 token 也要放行（否则前端所有请求挂掉）")
    void optionsPreflightPasses() throws Exception {
        MvcResult result = callRaw(options("/api/auth/me")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET"));
        assertEquals(200, result.getResponse().getStatus(), "OPTIONS 预检不能被 401 拦住");
    }

    @Test
    @DisplayName("健康检查在白名单里，不需要 token")
    void healthIsPublic() throws Exception {
        JsonNode json = call(get("/api/health"));
        assertEquals(200, json.path("code").asInt());
    }

    @Test
    @DisplayName("退出登录返回 200")
    void logoutReturns200() throws Exception {
        String token = loginAsBuyer();

        JsonNode json = call(post("/api/auth/logout").header("Authorization", bearer(token)));
        assertEquals(200, json.path("code").asInt());
    }
}
