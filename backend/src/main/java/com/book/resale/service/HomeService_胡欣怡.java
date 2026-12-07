package com.book.resale.service;

import com.book.resale.mapper.BookInfoMapper_胡欣怡;
import com.book.resale.vo.HotBookVO_胡欣怡;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 首页业务。目前只有热门图书列表一个接口，它是全项目 Redis 缓存的示范写法。
 *
 * <h3>缓存策略：Cache-Aside（旁路缓存）</h3>
 * 读：先查缓存 → 没有就查库 → 回填缓存 → 返回。
 * <p>
 * 为什么不用"先更新缓存"或"读写都走缓存"：缓存和数据库是两个数据源，同时写必然出现不一致窗口。
 * Cache-Aside 只有一个写入点（数据库），缓存只做"副本"，是出错概率最低的方案。
 *
 * <h3>三个必须处理的问题</h3>
 * <ol>
 *   <li><b>穿透</b>：查不到的数据每次都打库 → 缓存空标记 60 秒</li>
 *   <li><b>雪崩</b>：大量 key 同时过期 → 过期时间加 0~60 秒随机抖动</li>
 *   <li><b>击穿</b>：热点 key 刚过期，并发请求同时回源 → 同一 key 只放一个线程回源，其余等它回填</li>
 * </ol>
 */
@Service
public class HomeService_胡欣怡 {

    private static final Logger log = LoggerFactory.getLogger(HomeService_胡欣怡.class);

    /**
     * 缓存 key。末尾的 v1 是版本号：以后 VO 字段变了要改成 v2，
     * 否则 Redis 里旧格式的 JSON 反序列化会失败（改了结构却没清缓存，是很常见的事故）。
     */
    public static final String HOT_BOOK_KEY = "home:hot-books:v1";

    /** 反序列化目标类型。写成常量是为了避免每次请求都新建 TypeReference（它是不可变对象，可复用）。 */
    private static final TypeReference<List<HotBookVO_胡欣怡>> HOT_BOOK_TYPE = new TypeReference<>() {
    };

    private final BookInfoMapper_胡欣怡 bookInfoMapper;
    private final CacheService_胡欣怡 cacheService;

    private final int limit;
    private final int ttlSeconds;
    private final int jitterSeconds;
    private final int nullTtlSeconds;

    /** 每个 key 一把本地锁，用于"同一热点 key 只让一个线程回源"。key 数量很少，不会堆积。 */
    private final ConcurrentHashMap<String, Object> loadLocks = new ConcurrentHashMap<>();

    public HomeService_胡欣怡(BookInfoMapper_胡欣怡 bookInfoMapper,
                       CacheService_胡欣怡 cacheService,
                       @Value("${app.cache.hot-book.limit:10}") int limit,
                       @Value("${app.cache.hot-book.ttl-seconds:600}") int ttlSeconds,
                       @Value("${app.cache.hot-book.ttl-jitter-seconds:60}") int jitterSeconds,
                       @Value("${app.cache.hot-book.null-ttl-seconds:60}") int nullTtlSeconds) {
        this.bookInfoMapper = bookInfoMapper;
        this.cacheService = cacheService;
        this.limit = limit;
        this.ttlSeconds = ttlSeconds;
        this.jitterSeconds = jitterSeconds;
        this.nullTtlSeconds = nullTtlSeconds;
    }

    /**
     * 查询首页热门图书。
     *
     * @return 图书列表 + 本次数据来源（缓存 / 数据库）+ 耗时，来源用于响应头 X-Cache，方便演示与排查
     */
    public HotBooks getHotBooks() {
        long start = System.nanoTime();

        CacheService_胡欣怡.CacheResult<List<HotBookVO_胡欣怡>> cached = cacheService.get(HOT_BOOK_KEY, HOT_BOOK_TYPE);
        if (cached.state() == CacheService_胡欣怡.CacheResult.State.HIT) {
            // 命中真实数据：直接返回，不碰数据库
            return new HotBooks(cached.value(), Source.CACHE, elapsedMs(start));
        }
        if (cached.state() == CacheService_胡欣怡.CacheResult.State.NULL_HIT) {
            // 命中空标记：说明最近查过且确实没有数据，返回空列表，同样不碰数据库
            return new HotBooks(List.of(), Source.NULL_CACHE, elapsedMs(start));
        }

        // 未命中（或 Redis 不可用降级到这里的）→ 回源
        return new HotBooks(loadFromDbWithLock(), Source.DB, elapsedMs(start));
    }

    /**
     * 回源查库并回填缓存。
     * <p>
     * 加锁的意义：key 刚过期的那一瞬间可能有 50 个请求同时走到这里，
     * 不加锁就是 50 次相同的数据库查询（缓存击穿）。加锁后只有第一个真正查库，
     * 其余请求等它回填完成、二次检查命中缓存就返回。
     * <p>
     * 这是单机锁。将来部署多台服务器时，应换成 Redis 分布式锁（Redisson），
     * 否则每台机器各放一个线程回源。5 人课设单机部署，本地锁够用。
     */
    private List<HotBookVO_胡欣怡> loadFromDbWithLock() {
        Object lock = loadLocks.computeIfAbsent(HOT_BOOK_KEY, k -> new Object());
        synchronized (lock) {
            // 双重检查：等锁期间别人可能已经回填好了。
            // 用 peek 不计入命中率统计 —— 这是同一次请求的补充检查，
            // 若也计数，每回源一次会多记一次未命中，命中率被系统性压低。
            CacheService_胡欣怡.CacheResult<List<HotBookVO_胡欣怡>> again = cacheService.peek(HOT_BOOK_KEY, HOT_BOOK_TYPE);
            if (again.state() == CacheService_胡欣怡.CacheResult.State.HIT) {
                return again.value();
            }
            if (again.state() == CacheService_胡欣怡.CacheResult.State.NULL_HIT) {
                return List.of();
            }

            List<HotBookVO_胡欣怡> books = bookInfoMapper.selectHotBooks(limit);
            if (books.isEmpty()) {
                // 查不到也要缓存，否则有人反复刷这个接口就每次都打到数据库
                cacheService.setNull(HOT_BOOK_KEY, Duration.ofSeconds(nullTtlSeconds));
                log.debug("热门图书查询为空，已写空标记 {} 秒", nullTtlSeconds);
                return books;
            }

            int ttl = ttlSeconds + (jitterSeconds > 0 ? ThreadLocalRandom.current().nextInt(jitterSeconds + 1) : 0);
            cacheService.set(HOT_BOOK_KEY, books, Duration.ofSeconds(ttl));
            log.debug("热门图书回源 {} 条，缓存 {} 秒", books.size(), ttl);
            return books;
        }
    }

    /**
     * 删除热门图书缓存。
     * <p>
     * <b>凡是会影响这个列表的写操作，都必须调用本方法</b>，否则用户最多会看到 10 分钟前的旧列表。
     * 具体包括：图书上架 / 下架 / 售出、审核通过或驳回、修改价格或封面、
     * 管理员设置或取消 is_hot 标记、图书被删除。
     * <p>
     * 采用"删除缓存"而不是"更新缓存"：更新缓存需要先查库拼出完整列表再写回，
     * 两步之间如果有并发写，写回的可能就是旧列表。删除后由下一次读请求自然回填，简单且不会写错。
     */
    public void evictHotBooks() {
        cacheService.delete(HOT_BOOK_KEY);
        log.info("已清除首页热门图书缓存 {}", HOT_BOOK_KEY);
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    /** 数据来源，仅用于调试与演示，不进接口返回体。 */
    public enum Source { CACHE, NULL_CACHE, DB }

    /** 查询结果。record 只用于服务内部传递，对外只输出 books。 */
    public record HotBooks(List<HotBookVO_胡欣怡> books, Source source, long costMs) {
    }
}
