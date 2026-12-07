package com.book.resale;

import com.book.resale.service.CacheService_胡欣怡;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 缓存读写本身的行为测试。
 * <p>
 * 这些用例不经过 HTTP，直接验证 CacheService_胡欣怡 的契约：三态返回、TTL、空标记、统计。
 * <b>没有 Redis 时会整体跳过</b>，不会因为环境缺失把构建搞成红色，
 * 组员本地不装 Redis 也能 mvn test。
 */
@DisplayName("缓存服务")
@SpringBootTest
class CacheServiceTest_胡欣怡 {

    private static final String KEY = "test:cache:v1";
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };
    private static final TypeReference<List<String>> LIST_TYPE = new TypeReference<>() {
    };

    @Autowired
    private CacheService_胡欣怡 cacheService;

    @BeforeEach
    void requireRedis() {
        Assumptions.assumeTrue(cacheService.isAvailable(),
                "Redis 未启动，已跳过缓存服务用例（启动方式见 README 第 4 步）");
        cacheService.delete(KEY);
    }

    @AfterEach
    void cleanUp() {
        cacheService.delete(KEY);
    }

    @Test
    @DisplayName("写入后能读回，且内容与原值一致")
    void setThenGet() {
        Map<String, Object> value = new LinkedHashMap<>();
        value.put("title", "Python 编程从入门到实践");
        value.put("price", 38.0);

        cacheService.set(KEY, value, Duration.ofMinutes(1));
        CacheService_胡欣怡.CacheResult<Map<String, Object>> result = cacheService.get(KEY, MAP_TYPE);

        assertEquals(CacheService_胡欣怡.CacheResult.State.HIT, result.state());
        assertNotNull(result.value());
        assertEquals("Python 编程从入门到实践", result.value().get("title"));
    }

    @Test
    @DisplayName("列表类型能完整往返（防止反序列化丢类型变成 Map）")
    void listRoundTrip() {
        List<String> books = List.of("高等数学", "算法导论", "红楼梦");

        cacheService.set(KEY, books, Duration.ofMinutes(1));
        CacheService_胡欣怡.CacheResult<List<String>> result = cacheService.get(KEY, LIST_TYPE);

        assertEquals(CacheService_胡欣怡.CacheResult.State.HIT, result.state());
        assertEquals(3, result.value().size());
        assertEquals("算法导论", result.value().get(1));
    }

    @Test
    @DisplayName("未写入的 key 返回未命中")
    void missingKeyReturnsMiss() {
        CacheService_胡欣怡.CacheResult<String> result = cacheService.get(KEY, new TypeReference<>() {
        });
        assertEquals(CacheService_胡欣怡.CacheResult.State.MISS, result.state());
    }

    @Test
    @DisplayName("空标记返回 NULL_HIT 而不是 MISS（防止反复穿透到数据库）")
    void nullMarkerReturnsNullHit() {
        cacheService.setNull(KEY, Duration.ofSeconds(30));

        CacheService_胡欣怡.CacheResult<List<String>> result = cacheService.get(KEY, LIST_TYPE);
        assertEquals(CacheService_胡欣怡.CacheResult.State.NULL_HIT, result.state(),
                "空标记必须能被识别出来。若返回 MISS，说明防穿透失效，每次请求都会打数据库");
    }

    @Test
    @DisplayName("过期后自动失效，返回未命中")
    void expiresAfterTtl() throws InterruptedException {
        cacheService.set(KEY, List.of("会过期的数据"), Duration.ofSeconds(1));
        assertEquals(CacheService_胡欣怡.CacheResult.State.HIT, cacheService.get(KEY, LIST_TYPE).state());

        Thread.sleep(1200);

        assertEquals(CacheService_胡欣怡.CacheResult.State.MISS, cacheService.get(KEY, LIST_TYPE).state(),
                "1 秒 TTL 过期后应查不到");
    }

    @Test
    @DisplayName("删除后立即查不到")
    void deleteRemovesKey() {
        cacheService.set(KEY, List.of("待删除"), Duration.ofMinutes(1));
        assertEquals(CacheService_胡欣怡.CacheResult.State.HIT, cacheService.get(KEY, LIST_TYPE).state());

        cacheService.delete(KEY);

        assertEquals(CacheService_胡欣怡.CacheResult.State.MISS, cacheService.get(KEY, LIST_TYPE).state());
    }

    @Test
    @DisplayName("命中率统计随读写正确变化")
    void statisticsCountHitsAndMisses() {
        cacheService.resetStats();
        cacheService.set(KEY, List.of("统计测试"), Duration.ofMinutes(1));

        // 一次命中
        cacheService.get(KEY, LIST_TYPE);
        // 一次未命中（换一个不存在的 key）
        cacheService.get(KEY + ":missing", LIST_TYPE);

        Map<String, Object> stats = cacheService.stats();
        assertEquals(1, ((Number) stats.get("hit")).longValue(), "应记录 1 次命中");
        assertEquals(1, ((Number) stats.get("miss")).longValue(), "应记录 1 次未命中");
        assertEquals("50.0%", stats.get("hitRate"), "1 命中 1 未命中 → 50%");
        assertTrue((Boolean) stats.get("available"), "Redis 可用时 available 应为 true");
        assertFalse((Boolean) stats.get("circuitOpen"), "Redis 正常时不应处于熔断状态");
    }

    @Test
    @DisplayName("统计快照包含总开关与熔断状态（供健康检查与演示使用）")
    void statsExposeSwitchAndCircuit() {
        Map<String, Object> stats = cacheService.stats();
        assertNotNull(stats.get("enabled"), "统计里应能看出缓存总开关是否打开");
        assertNotNull(stats.get("circuitOpen"), "统计里应能看出是否处于熔断状态");
    }
}
