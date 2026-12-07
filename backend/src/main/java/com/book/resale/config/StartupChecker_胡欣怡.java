package com.book.resale.config;

import com.book.resale.service.CacheService_胡欣怡;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * 启动自检。
 * <p>
 * 服务启动完成后主动连一次数据库、再探一次 Redis，把结果打进控制台。
 * 这样"服务能不能跑""数据库通不通""缓存通不通"三件事就分得清，
 * 组员不会把配置错误误判成代码问题。
 * <p>
 * 两个检查各自独立 catch：数据库连不上不应导致 Redis 的检查结果被吞掉（反之亦然）。
 */
@Component
@Order(1)
public class StartupChecker_胡欣怡 implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupChecker_胡欣怡.class);

    private final DataSource dataSource;
    private final CacheService_胡欣怡 cacheService;

    public StartupChecker_胡欣怡(DataSource dataSource, CacheService_胡欣怡 cacheService) {
        this.dataSource = dataSource;
        this.cacheService = cacheService;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("==================== 启动自检 ====================");
        checkDatabase();
        checkRedis();
        log.info("接口文档：http://localhost:8080/doc.html");
        log.info("健康检查：http://localhost:8080/api/health");
        log.info("================================================");
    }

    private void checkDatabase() {
        try (Connection conn = dataSource.getConnection()) {
            log.info("数据库连接成功：{}", conn.getMetaData().getURL());
            log.info("数据库版本：{}", conn.getMetaData().getDatabaseProductVersion());
            log.info("当前库：{}", conn.getCatalog());
        } catch (Exception e) {
            log.error("数据库连接失败：{}", e.getMessage());
            log.error("请依次检查：");
            log.error("  1. MySQL 服务是否已启动（services.msc 中查看 MySQL80）");
            log.error("  2. backend/application-local.yml 中的 password 是否填了你本机 MySQL 的密码（见 README 第 2 步）");
            log.error("  3. 是否已执行 03-数据库/init_胡欣怡.sql 建库建表");
            log.error("注意：数据库不通不影响服务启动，但所有数据库相关接口都会失败");
        }
    }

    private void checkRedis() {
        if (cacheService.isAvailable()) {
            log.info("Redis 连接成功：首页热门图书走缓存");
            return;
        }
        // 这里用 WARN 而不是 ERROR：没有 Redis 系统照样能用，只是首页慢一点。
        // 用 ERROR 会让组员误以为项目坏了，实际只需要启动一下 Redis。
        log.warn("Redis 未连通：缓存已降级，接口自动改为直查数据库（不影响启动与业务功能）");
        log.warn("  启动本地 Redis 见 backend/README.md 的「Redis 环境」一节");
        log.warn("  检查命令：redis-cli ping 应返回 PONG");
        // 提前进入熔断：否则服务启动后的第一个请求会白白等一次连接重试（实测 1.5 秒）
        cacheService.markUnavailable("启动自检 ping 失败");
    }
}
