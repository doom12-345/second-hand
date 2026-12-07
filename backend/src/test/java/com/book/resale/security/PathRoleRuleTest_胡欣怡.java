package com.book.resale.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 路径前缀权限规则自检。
 * <p>
 * 验证的是「忘写 @RequireRole 也不会越权」这条兜底：
 * 拦截器除了看注解，还会按 URL 前缀判定角色。
 * <p>
 * 这里不走 HTTP，而是直接造请求调 preHandle——因为被测的就是拦截器本身，
 * 走 MockMvc 反而要依赖「必须已经有 /api/admin/xxx 的真实接口」这个不存在的前提。
 */
@SpringBootTest
class PathRoleRuleTest_胡欣怡 {

    @Autowired
    private JwtUtil_胡欣怡 jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    /** 与 user_info.role 的取值一致：1 买家 2 卖家 3 管理员 */
    private static final int BUYER = 1;
    private static final int SELLER = 2;
    private static final int ADMIN = 3;

    /** 探针控制器：只要有一个方法能被包装成 HandlerMethod 就够，不带任何注解。 */
    static class ProbeController {
        public void endpoint() {
        }
    }

    @AfterEach
    void clearContext() {
        // 拦截器成功时会把当前用户写进 ThreadLocal，测试之间必须清掉，否则互相污染
        UserContext_胡欣怡.clear();
    }

    /**
     * 发一次「假请求」，返回能否通过；同时把响应状态码写进 outStatus。
     */
    private boolean hit(String uri, Integer role) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
        if (role != null) {
            request.addHeader("Authorization", "Bearer " + jwtUtil.generate(1L, "probe", role));
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        Method method = ProbeController.class.getMethod("endpoint");
        HandlerMethod handlerMethod = new HandlerMethod(new ProbeController(), method);
        boolean pass = new AuthInterceptor_胡欣怡(jwtUtil, objectMapper)
                .preHandle(request, response, handlerMethod);
        lastStatus = response.getStatus();
        return pass;
    }

    private int lastStatus;

    @Test
    @DisplayName("买家访问 /api/admin/** 被拒，管理员放行")
    void adminPrefixOnlyAllowsAdmin() throws Exception {
        assertTrue(!hit("/api/admin/users", BUYER), "买家不应能访问 /api/admin/**");
        assertEquals(403, lastStatus, "越权必须返回 HTTP 403");

        assertTrue(!hit("/api/admin/users", SELLER), "卖家不应能访问 /api/admin/**");
        assertEquals(403, lastStatus);

        assertTrue(hit("/api/admin/users", ADMIN), "管理员应能访问 /api/admin/**");
    }

    @Test
    @DisplayName("买家访问 /api/seller/** 被拒，卖家与管理员放行")
    void sellerPrefixAllowsSellerAndAdmin() throws Exception {
        assertTrue(!hit("/api/seller/consignments", BUYER), "买家不应能访问 /api/seller/**");
        assertEquals(403, lastStatus);

        assertTrue(hit("/api/seller/consignments", SELLER), "卖家应能访问 /api/seller/**");
        assertTrue(hit("/api/seller/consignments", ADMIN), "管理员应能代操作 /api/seller/**");
    }

    @Test
    @DisplayName("/api/buyer/** 登录后即可访问，未登录仍被挡")
    void buyerPrefixRequiresLoginOnly() throws Exception {
        assertTrue(hit("/api/buyer/cart", BUYER), "买家应能访问 /api/buyer/**");
        assertTrue(hit("/api/buyer/cart", SELLER), "卖家浏览商品也应能访问 /api/buyer/**");
        assertTrue(hit("/api/buyer/cart", ADMIN), "管理员应能访问 /api/buyer/**");

        assertTrue(!hit("/api/buyer/cart", null), "未登录不应能访问 /api/buyer/**");
        assertEquals(401, lastStatus, "未登录必须返回 HTTP 401");
    }

    @Test
    @DisplayName("没有前缀规则的新前缀只要求登录，不做角色限制")
    void unknownPrefixOnlyRequiresLogin() throws Exception {
        assertTrue(hit("/api/order/create", BUYER), "新前缀 /api/order/** 应对已登录用户放行");
        assertTrue(!hit("/api/order/create", null), "未登录仍应被挡");
        assertEquals(401, lastStatus);
    }
}
