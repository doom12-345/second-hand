package com.book.resale.controller;

import com.book.resale.common.Result;
import com.book.resale.security.RequireRole;
import com.book.resale.service.CacheService;
import com.book.resale.service.HomeService;
import com.book.resale.vo.HotBookVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 首页接口。
 * <p>
 * 热门图书对游客开放（不需要登录），所以 {@code /api/home/hot-books} 在 WebMvcConfig 的白名单里。
 * 但刷新缓存、查看缓存统计属于运维动作，要求管理员角色。
 */
@Tag(name = "01 首页", description = "热门图书与首页数据")
@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final HomeService homeService;
    private final CacheService cacheService;

    public HomeController(HomeService homeService, CacheService cacheService) {
        this.homeService = homeService;
        this.cacheService = cacheService;
    }

    /**
     * 首页热门图书。
     * <p>
     * 响应头 X-Cache 说明这次数据从哪来：
     * HIT 走缓存、MISS 回源查库（含 Redis 不可用时的降级）、NULL_HIT 命中空标记。
     * 这是标准的缓存观测做法，前端无感，抓包和接口测试工具里能直接看见。
     */
    @Operation(summary = "首页热门图书", description = "读 Redis 缓存，未命中则查库回填。响应头 X-Cache 标记数据来源")
    @GetMapping("/hot-books")
    public Result<List<HotBookVO>> hotBooks(HttpServletResponse response) {
        HomeService.HotBooks result = homeService.getHotBooks();

        response.setHeader("X-Cache",
                result.source() == HomeService.Source.CACHE ? "HIT"
                        : result.source() == HomeService.Source.NULL_CACHE ? "NULL_HIT" : "MISS");
        response.setHeader("X-Cache-Source", result.source().name());
        response.setHeader("X-Cost-Ms", String.valueOf(result.costMs()));

        return Result.ok(result.books());
    }

    /**
     * 手动清除热门图书缓存（管理员）。
     * <p>
     * 正常情况不需要手动清：图书上架、审核、改价等写操作会自动清（见 HomeService.evictHotBooks）。
     * 这个接口用于两种场景：一是直接改数据库后想让缓存立刻生效，
     * 二是答辩演示"清缓存 → 下一次请求回源 → 列表更新"。
     */
    @Operation(summary = "清除热门图书缓存", description = "仅管理员。清空后下一次请求会重新查库并回填")
    @RequireRole(3)
    @PostMapping("/hot-books/refresh")
    public Result<String> refreshHotBooks() {
        homeService.evictHotBooks();
        return Result.ok("缓存已清除，下次请求将重新查库");
    }

    /**
     * 缓存命中率统计（管理员）。
     * <p>
     * 需求指标是"命中率不低于 80%"，这个接口就是给这个指标取数的。
     * reset=true 会先清零再返回，方便演示：清零后连打 10 次，命中率 90%。
     */
    @Operation(summary = "缓存命中率统计", description = "仅管理员。reset=true 先清零再统计，用于演示")
    @RequireRole(3)
    @GetMapping("/cache-stats")
    public Result<Map<String, Object>> cacheStats(Boolean reset) {
        if (Boolean.TRUE.equals(reset)) {
            cacheService.resetStats();
        }
        return Result.ok(cacheService.stats());
    }
}
