package com.book.resale.controller;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.service.CacheService_胡欣怡;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 系统健康检查接口。
 * <p>
 * 作用有两个：一是验证工程能否正常启动、接口是否通；
 * 二是顺手验证数据库连接，避免"服务起来了但其实连不上库"这种假成功。
 */
@Tag(name = "00 系统", description = "健康检查与运行状态")
@RestController
@RequestMapping("/api")
public class HealthController_胡欣怡 {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final DataSource dataSource;
    private final CacheService_胡欣怡 cacheService;
    private final String applicationName;

    public HealthController_胡欣怡(DataSource dataSource,
                            CacheService_胡欣怡 cacheService,
                            @Value("${spring.application.name:book-resale}") String applicationName) {
        this.dataSource = dataSource;
        this.cacheService = cacheService;
        this.applicationName = applicationName;
    }

    @Operation(summary = "健康检查", description = "返回服务状态、当前时间、数据库与缓存连接情况")
    @GetMapping("/health")
    public Result_胡欣怡<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("application", applicationName);
        data.put("status", "UP");
        data.put("serverTime", LocalDateTime.now().format(FORMATTER));
        data.put("database", checkDatabase());
        data.put("cache", checkCache());
        return Result_胡欣怡.ok("服务运行正常", data);
    }

    /**
     * 检查 Redis 连通性。
     * <p>
     * 这里不返回命中率等业务指标 —— /api/health 是公开接口（白名单），
     * 把命中率、键数量暴露给任何人都不合适。需要看命中率请用
     * POST /api/auth/login 拿管理员 token 后访问 /api/home/cache-stats。
     */
    private Map<String, Object> checkCache() {
        Map<String, Object> cache = new LinkedHashMap<>();
        boolean available = cacheService.isAvailable();
        cache.put("status", available ? "UP" : "DOWN");
        if (!available) {
            // Redis 不可用不影响服务可用性：所有缓存调用都会自动降级为直查数据库
            cache.put("impact", "无。缓存已降级，接口改为直查数据库，只是响应会慢一些");
            cache.put("hint", "检查 Redis 是否已启动（redis-cli ping 应返回 PONG）；"
                    + "Windows 便携版启动方式见 backend/README.md");
        }
        return cache;
    }

    @Operation(summary = "连通性测试", description = "最小返回，用于确认接口链路与全局返回体是否生效")
    @GetMapping("/ping")
    public Result_胡欣怡<String> ping() {
        return Result_胡欣怡.ok("pong");
    }

    /**
     * 检查数据库连通性。失败不影响服务启动，只把失败原因如实返回，
     * 便于组员快速判断是"密码错了"还是"没执行 init_胡欣怡.sql"。
     */
    private Map<String, Object> checkDatabase() {
        Map<String, Object> db = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            String catalog = conn.getCatalog();
            int tableCount = queryTableCount(conn, catalog);
            db.put("status", "UP");
            db.put("schema", catalog);
            db.put("tableCount", tableCount);
            db.put("expectedTableCount", 17);
            db.put("initialized", tableCount >= 17);
            if (tableCount < 17) {
                db.put("hint", "表数量不足，请先执行 03-数据库/init_胡欣怡.sql");
            }
        } catch (Exception e) {
            db.put("status", "DOWN");
            db.put("error", e.getClass().getSimpleName() + ": " + e.getMessage());
            db.put("hint", "请检查 backend/application-local.yml 中的数据库密码，以及 MySQL 服务是否已启动");
        }
        return db;
    }

    private int queryTableCount(Connection conn, String catalog) throws Exception {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ?";
        try (var ps = conn.prepareStatement(sql)) {
            ps.setString(1, catalog);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
