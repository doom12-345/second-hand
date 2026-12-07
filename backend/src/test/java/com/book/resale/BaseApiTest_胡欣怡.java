package com.book.resale;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 接口测试基类。
 * <p>
 * 这里只放三件所有测试都要用的东西：MockMvc、JSON 解析、登录取 token。
 * 子类不用重复写这些，专注断言自己的业务。
 *
 * <h3>前置条件</h3>
 * 测试会连真实的 MySQL（读演示数据），所以运行前必须完成 README 第 1、2 步。
 * Redis 不是硬性依赖：与缓存相关的用例在没有 Redis 时会被<b>跳过</b>（显示为 skipped），
 * 不会算失败。
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class BaseApiTest_胡欣怡 {

    /** 演示账号统一初始密码，见 03-数据库/init_胡欣怡.sql 顶部注释。 */
    protected static final String DEMO_PASSWORD = "123456";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    /** 发请求并把响应体解析成 JSON 树。 */
    protected JsonNode call(MockHttpServletRequestBuilder request) throws Exception {
        MvcResult result = mockMvc.perform(request).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    /** 发请求，返回完整响应（需要断言 HTTP 状态码时用）。 */
    protected MvcResult callRaw(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request).andReturn();
    }

    protected String body(MvcResult result) throws Exception {
        return result.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    protected JsonNode json(MvcResult result) throws Exception {
        return objectMapper.readTree(body(result));
    }

    /**
     * 登录并取 token。失败时直接让断言失败，并给出可读的原因，
     * 避免组员看到 "token 为 null" 却不知道是数据库没配好。
     */
    protected String login(String username, String password) throws Exception {
        JsonNode json = call(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"));

        JsonNode token = json.path("data").path("token");
        assertNotNull(token, "登录未返回 token，请先确认 README 第 1、2 步已完成（数据库已建、密码已配）");
        if (token.isNull() || token.isMissingNode()) {
            throw new AssertionError("登录失败，无法继续测试。返回内容：" + json
                    + "\n可能原因：1) 没执行 init_胡欣怡.sql；2) application-local.yml 里数据库密码不对；3) 演示账号被改过");
        }
        return token.asText();
    }

    protected String loginAsBuyer() throws Exception {
        return login("buyer01", DEMO_PASSWORD);
    }

    protected String loginAsSeller() throws Exception {
        return login("seller01", DEMO_PASSWORD);
    }

    protected String loginAsAdmin() throws Exception {
        return login("admin", DEMO_PASSWORD);
    }

    protected String bearer(String token) {
        return "Bearer " + token;
    }
}
