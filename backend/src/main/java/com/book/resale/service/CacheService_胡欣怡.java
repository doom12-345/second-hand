package com.book.resale.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 缓存读写统一入口。
 * <p>
 * 业务代码只调这个类，不直接碰 RedisTemplate。这样做有三个好处：
 * <ol>
 *   <li>序列化、过期时间、key 拼装都在一处，组员不会写出读不出来的乱码 key</li>
 *   <li><b>Redis 挂掉不影响业务</b>：所有操作都在内部 catch，失败就当作"没缓存"，
 *       业务照常回源查库。首页不会因为 Redis 宕机而打不开</li>
 *   <li>命中率统计内置，答辩时能直接给出数字，不用临时算</li>
 * </ol>
 *
 * <h3>为什么存纯 JSON 字符串，不用 Spring 默认的序列化器</h3>
 * <ul>
 *   <li>默认的 JdkSerializationRedisSerializer：写进 Redis 是二进制乱码，出现问题时无法人工排查</li>
 *   <li>GenericJackson2JsonRedisSerializer：会写入 {@code @class} 类型标记，
 *       但类型标记一旦与代码不同步（类改名、包名变化）就会反序列化失败；
 *       更麻烦的是它允许反序列化任意类型，是被公开讨论过的反序列化风险点</li>
 *   <li>本项目用 {@code StringRedisTemplate} 存纯 JSON，读取时由调用方显式声明目标类型。
 *       好处是 {@code redis-cli get} 能直接看到中文书名，任何语言都能读，也不存在类型标记不同步问题</li>
 * </ul>
 *
 * <h3>命中率的定义</h3>
 * 这里统计的是"<b>没有回源查数据库的请求占比</b>"，包含两种情况：
 * 命中真实数据、命中空值标记（穿透防护写进去的）。
 * 这是需求文档里"命中率不低于 80%"真正关心的口径。
 */
@Service
public class CacheService_胡欣怡 {

    private static final Logger log = LoggerFactory.getLogger(CacheService_胡欣怡.class);

    /**
     * 空值标记。用于缓存穿透防护：查不到数据时写入这个裸字符串，
     * 下次请求看到它就直说"没有"，不再打数据库。
     * <p>
     * 用裸字符串而不是 JSON，是为了和正常数据区分开——正常数据一定是 JSON（对象或数组）。
     */
    private static final String NULL_VALUE = "__NULL__";

    /** Redis 不可用时的日志最小间隔，避免 Redis 长时间宕机把日志刷满。 */
    private static final long WARN_INTERVAL_MS = 30_000L;

    /**
     * 熔断冷却时间。
     * <p>
     * 为什么需要熔断：Redis 不可用时，Lettuce 建立连接会重试（实测单个请求被拖到 1.5 秒），
     * 缓存本来是为了加快响应，结果反而把每个请求都拖慢。
     * 熔断后 10 秒内的请求直接走数据库，不再尝试连 Redis；
     * 10 秒后自动放一个请求去试探，Redis 恢复了就正常用，没恢复就再熔断 10 秒。
     */
    private static final long CIRCUIT_COOLDOWN_MS = 10_000L;

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    private final AtomicLong hitCount = new AtomicLong();
    private final AtomicLong missCount = new AtomicLong();
    private final AtomicLong errorCount = new AtomicLong();
    private final AtomicLong lastWarnAt = new AtomicLong();

    /** 熔断到期时间戳。为 0 表示当前未熔断。 */
    private final AtomicLong circuitOpenUntil = new AtomicLong(0);
    private final AtomicLong circuitTripCount = new AtomicLong();

    /**
     * 后台探测线程。
     * <p>
     * 熔断到期后需要确认 Redis 是否恢复。如果这件事放在用户请求里做，
     * 那每次"到期后的第一个请求"都要承担一次连接重试（实测约 1.5 秒），
     * 熔断本来是为了保护响应速度，结果每个周期还是有一个用户被拖慢。
     * 所以改成后台单线程定时探测：用户请求永远不被探测拖累。
     */
    private final ScheduledExecutorService probeExecutor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "redis-probe");
                t.setDaemon(true);
                return t;
            });

    public CacheService_胡欣怡(StringRedisTemplate redis,
                        @Qualifier("plainObjectMapper") ObjectMapper objectMapper,
                        @Value("${app.cache.enabled:true}") boolean enabled) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.enabled = enabled;
    }

    /**
     * 查询缓存并反序列化成指定类型。返回三态，调用方据此决定是否回源查库。
     * <p>
     * 会命中率统计。每次请求只应调用一次本方法。
     *
     * @param key  完整 key（含业务前缀与版本号，见各 Service 里的常量）
     * @param type 目标类型，例如 {@code new TypeReference<List<HotBookVO_胡欣怡>>() {}}
     */
    public <T> CacheResult<T> get(String key, TypeReference<T> type) {
        return doGet(key, type, true);
    }

    /**
     * 查询缓存但不计入命中率统计。
     * <p>
     * 用于"回源加锁后的二次检查"：那一次查缓存是同一次请求的补充动作，
     * 若也计入统计，每回源一次就多记一次未命中，命中率会被系统性压低
     * （实测同一次回源被记成 2 次未命中，命中率从 90% 掉到 81.8%）。
     */
    public <T> CacheResult<T> peek(String key, TypeReference<T> type) {
        return doGet(key, type, false);
    }

    private <T> CacheResult<T> doGet(String key, TypeReference<T> type, boolean countStats) {
        if (!enabled) {
            if (countStats) {
                missCount.incrementAndGet();
            }
            return CacheResult.miss();
        }
        // 熔断期内直接回源，不再尝试连接 Redis（避免每个请求都吃一次连接重试的延迟）
        if (isCircuitOpen()) {
            if (countStats) {
                missCount.incrementAndGet();
            }
            return CacheResult.miss();
        }
        String raw;
        try {
            raw = redis.opsForValue().get(key);
        } catch (Exception e) {
            // 降级：Redis 有问题就当作没缓存，让业务去查库。
            // 这里绝不能抛异常 —— 抛了就等于把"缓存不可用"升级成"接口不可用"。
            errorCount.incrementAndGet();
            warnThrottled(e);
            if (countStats) {
                missCount.incrementAndGet();
            }
            return CacheResult.miss();
        }

        if (raw == null) {
            if (countStats) {
                missCount.incrementAndGet();
            }
            return CacheResult.miss();
        }
        if (NULL_VALUE.equals(raw)) {
            // 命中空标记：Redis 里确实有东西，但没有真实数据。仍算命中（不回源）。
            if (countStats) {
                hitCount.incrementAndGet();
            }
            return CacheResult.nullHit();
        }

        try {
            T value = objectMapper.readValue(raw, type);
            if (countStats) {
                hitCount.incrementAndGet();
            }
            return CacheResult.hit(value);
        } catch (Exception e) {
            // 缓存内容与当前类型对不上（改了 VO 结构却没改 key 版本号，就是这种情况）。
            // 删掉这个脏 key，当作未命中回源，而不是让接口报错。
            log.warn("缓存内容无法反序列化，已删除脏 key {}：{}", key, e.getMessage());
            errorCount.incrementAndGet();
            if (countStats) {
                missCount.incrementAndGet();
            }
            delete(key);
            return CacheResult.miss();
        }
    }

    /**
     * 写入缓存（序列化成 JSON）。
     *
     * @param ttl 过期时间，必须显式传，防止有人写出永不过期的 key
     */
    public void set(String key, Object value, Duration ttl) {
        if (!enabled || isCircuitOpen() || value == null || ttl == null || ttl.isZero() || ttl.isNegative()) {
            return;
        }
        try {
            redis.opsForValue().set(key, objectMapper.writeValueAsString(value), ttl);
        } catch (Exception e) {
            errorCount.incrementAndGet();
            warnThrottled(e);
        }
    }

    /**
     * 写入空值标记（缓存穿透防护）。TTL 应显著短于正常数据，
     * 否则数据刚创建出来也会一直显示"没有"。
     */
    public void setNull(String key, Duration ttl) {
        if (!enabled || isCircuitOpen() || ttl == null || ttl.isZero() || ttl.isNegative()) {
            return;
        }
        try {
            redis.opsForValue().set(key, NULL_VALUE, ttl);
        } catch (Exception e) {
            errorCount.incrementAndGet();
            warnThrottled(e);
        }
    }

    /**
     * 删除缓存。写操作（上架、下架、审核、改价、热门标记变化）必须调它，
     * 否则用户会看到过期数据。
     */
    public void delete(String key) {
        if (!enabled || isCircuitOpen()) {
            return;
        }
        try {
            redis.delete(key);
        } catch (Exception e) {
            errorCount.incrementAndGet();
            warnThrottled(e);
        }
    }

    /** Redis 是否真的可用（会发一次 PING）。给健康检查与测试用。 */
    public boolean isAvailable() {
        if (!enabled || isCircuitOpen()) {
            return false;
        }
        var factory = redis.getConnectionFactory();
        if (factory == null) {
            return false;
        }
        // 必须 close：连接池的连接不还回去，几次之后池就耗尽了
        try (var conn = factory.getConnection()) {
            return "PONG".equalsIgnoreCase(conn.ping());
        } catch (Exception e) {
            return false;
        }
    }

    /** 命中率统计快照。 */
    public Map<String, Object> stats() {
        long hit = hitCount.get();
        long miss = missCount.get();
        long total = hit + miss;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("enabled", enabled);
        map.put("available", isAvailable());
        map.put("hit", hit);
        map.put("miss", miss);
        map.put("total", total);
        map.put("hitRate", total == 0 ? "-" : String.format("%.1f%%", hit * 100.0 / total));
        map.put("redisErrors", errorCount.get());
        // 熔断状态：true 表示近期连不上 Redis，正在直接走数据库
        map.put("circuitOpen", isCircuitOpen());
        map.put("circuitTripCount", circuitTripCount.get());
        return map;
    }

    /** 清零统计。用于演示：先清零，再打 10 次请求，看前 1 次未命中、后 9 次命中。 */
    public void resetStats() {
        hitCount.set(0);
        missCount.set(0);
        errorCount.set(0);
    }

    private void warnThrottled(Exception e) {
        tripCircuit(e.getMessage());
        long now = System.currentTimeMillis();
        long prev = lastWarnAt.get();
        if (now - prev >= WARN_INTERVAL_MS && lastWarnAt.compareAndSet(prev, now)) {
            log.warn("Redis 不可用，已降级为直查数据库（同类日志 30 秒内不再重复）：{}", e.getMessage());
        }
    }

    /** 当前是否处于熔断中。 */
    public boolean isCircuitOpen() {
        return System.currentTimeMillis() < circuitOpenUntil.get();
    }

    /**
     * 主动标记 Redis 不可用（启动自检发现连不上时调用）。
     * <p>
     * 这样做的好处：服务刚启动、Redis 本来就挂着的情况下，
     * 第一个请求不会白白去尝试连接（那一次会被拖慢 1 秒以上），直接走熔断路径。
     */
    public void markUnavailable(String reason) {
        tripCircuit(reason);
    }

    private void tripCircuit(String reason) {
        long now = System.currentTimeMillis();
        long prev = circuitOpenUntil.get();
        if (prev < now && circuitOpenUntil.compareAndSet(prev, now + CIRCUIT_COOLDOWN_MS)) {
            circuitTripCount.incrementAndGet();
            log.warn("缓存熔断 {} 秒：{}。期间直接查库，由后台线程自动探测恢复",
                    CIRCUIT_COOLDOWN_MS / 1000, reason);
            scheduleProbe();
        }
    }

    /** 到期后在后台探一次，成功就解除熔断，失败就再熔断一轮。 */
    private void scheduleProbe() {
        try {
            probeExecutor.schedule(this::probe,
                    CIRCUIT_COOLDOWN_MS + 500, TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            // 线程池已关闭（应用正在停止），忽略即可
        }
    }

    private void probe() {
        var factory = redis.getConnectionFactory();
        if (factory == null) {
            return;
        }
        try (var conn = factory.getConnection()) {
            if ("PONG".equalsIgnoreCase(conn.ping())) {
                circuitOpenUntil.set(0);
                log.info("Redis 已恢复，缓存解除熔断，恢复使用缓存");
            } else {
                tripCircuit("探测 ping 未返回 PONG");
            }
        } catch (Exception e) {
            tripCircuit("探测失败：" + e.getMessage());
        }
    }

    /** 应用停止时关闭探测线程，避免线程泄漏。 */
    @PreDestroy
    public void shutdown() {
        probeExecutor.shutdownNow();
    }

    /** 缓存查询结果。三态：命中真实数据 / 命中空标记 / 未命中（含 Redis 降级）。 */
    public record CacheResult<T>(State state, T value) {

        public enum State { HIT, NULL_HIT, MISS }

        public static <T> CacheResult<T> hit(T value) {
            return new CacheResult<>(State.HIT, value);
        }

        public static <T> CacheResult<T> nullHit() {
            return new CacheResult<>(State.NULL_HIT, null);
        }

        public static <T> CacheResult<T> miss() {
            return new CacheResult<>(State.MISS, null);
        }
    }
}
