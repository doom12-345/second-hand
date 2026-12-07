package com.book.resale;

import com.book.resale.service.CacheService_胡欣怡;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 首页热门图书接口测试。
 * <p>
 * 除了功能是否正确，重点验证缓存的三件可观测事实：
 * 第一次回源、第二次命中、清缓存后重新回源。
 * 与 Redis 有关的用例在没有 Redis 时会跳过（不算失败），保证组员不装 Redis 也能跑通其余测试。
 */
@DisplayName("首页热门图书")
class HomeApiTest_胡欣怡 extends BaseApiTest_胡欣怡 {

    @Autowired
    private CacheService_胡欣怡 cacheService;

    private void assumeRedis() {
        Assumptions.assumeTrue(cacheService.isAvailable(),
                "Redis 未启动，已跳过缓存相关用例（启动方式见 README 第 4 步）");
    }

    @BeforeEach
    void setUp() throws Exception {
        // 每个用例都从"缓存已清空"开始，避免用例之间互相影响
        if (cacheService.isAvailable()) {
            call(post("/api/home/hot-books/refresh")
                    .header("Authorization", bearer(loginAsAdmin())));
        }
    }

    @Test
    @DisplayName("游客不登录也能看到热门图书")
    void guestCanViewHotBooks() throws Exception {
        JsonNode json = call(get("/api/home/hot-books"));

        assertEquals(200, json.path("code").asInt(), "首页是公开接口，游客应能访问：" + json);
        assertTrue(json.path("data").isArray(), "data 应是数组");
        assertTrue(json.path("data").size() > 0, "演示数据里有热门图书，不应为空");
    }

    @Test
    @DisplayName("热门图书只包含可展示字段，不泄露卖家与审核信息")
    void hotBooksDoNotLeakInternalFields() throws Exception {
        JsonNode books = call(get("/api/home/hot-books")).path("data");
        JsonNode first = books.get(0);

        assertNotNull(first, "至少应有一条热门图书");
        for (String internal : new String[]{"sellerId", "consignmentId", "auditStatus", "rejectReason", "isHot", "isDeleted"}) {
            assertTrue(first.path(internal).isMissingNode(),
                    "公开接口不应返回 " + internal + " 这类内部字段");
        }
        assertFalse(first.path("title").asText().isBlank(), "书名不能为空");
    }

    @Test
    @DisplayName("第一次请求回源，第二次请求命中缓存")
    void firstMissThenHit() throws Exception {
        assumeRedis();

        MvcResult first = callRaw(get("/api/home/hot-books"));
        assertEquals("MISS", first.getResponse().getHeader("X-Cache"), "缓存已清空，第一次应回源查库");

        MvcResult second = callRaw(get("/api/home/hot-books"));
        assertEquals("HIT", second.getResponse().getHeader("X-Cache"), "第二次应命中缓存");
    }

    @Test
    @DisplayName("管理员清缓存后，下一次请求重新回源")
    void refreshEvictsCache() throws Exception {
        assumeRedis();

        assertEquals("MISS", callRaw(get("/api/home/hot-books")).getResponse().getHeader("X-Cache"));
        assertEquals("HIT", callRaw(get("/api/home/hot-books")).getResponse().getHeader("X-Cache"));

        String adminToken = loginAsAdmin();
        JsonNode refresh = call(post("/api/home/hot-books/refresh").header("Authorization", bearer(adminToken)));
        assertEquals(200, refresh.path("code").asInt());

        assertEquals("MISS", callRaw(get("/api/home/hot-books")).getResponse().getHeader("X-Cache"),
                "清缓存后必须重新回源，否则组员改了数据首页还是旧的");
    }

    @Test
    @DisplayName("缓存返回的数据与直接查库一致（缓存没有把数据改坏）")
    void cachedDataMatchesDatabase() throws Exception {
        assumeRedis();

        JsonNode fromDb = call(get("/api/home/hot-books")).path("data");
        JsonNode fromCache = call(get("/api/home/hot-books")).path("data");

        assertEquals(fromDb.size(), fromCache.size(), "缓存与查库返回的条数应一致");
        for (int i = 0; i < fromDb.size(); i++) {
            assertEquals(fromDb.get(i).path("id").asLong(), fromCache.get(i).path("id").asLong(),
                    "第 " + i + " 条的顺序与 ID 应完全一致，说明反序列化没有丢字段或换类型");
            assertEquals(fromDb.get(i).path("title").asText(), fromCache.get(i).path("title").asText());
        }
    }

    @Test
    @DisplayName("买家无权查看缓存统计（403）")
    void buyerForbiddenOnCacheStats() throws Exception {
        String token = loginAsBuyer();

        MvcResult result = callRaw(get("/api/home/cache-stats").header("Authorization", bearer(token)));
        assertEquals(403, result.getResponse().getStatus());
    }

    @Test
    @DisplayName("未登录不能查看缓存统计（401）")
    void guestCannotViewCacheStats() throws Exception {
        MvcResult result = callRaw(get("/api/home/cache-stats"));
        assertEquals(401, result.getResponse().getStatus(),
                "管理接口不能被白名单放行。若这里是 200，说明白名单写成了 /api/home/**");
    }

    @Test
    @DisplayName("管理员能查看命中率统计")
    void adminCanViewCacheStats() throws Exception {
        assumeRedis();

        JsonNode stats = call(get("/api/home/cache-stats").header("Authorization", bearer(loginAsAdmin())))
                .path("data");

        assertEquals(true, stats.path("available").asBoolean(), "Redis 可用时 available 应为 true");
        assertTrue(stats.has("hit") && stats.has("miss") && stats.has("hitRate"), "统计应包含命中、未命中、命中率");
    }
}
