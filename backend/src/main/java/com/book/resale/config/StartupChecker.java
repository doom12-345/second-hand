package com.book.resale.config;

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
 * 服务启动完成后主动连一次数据库，把结果打进控制台。
 * 这样"服务能不能跑"和"数据库通不通"两件事就分得清，组员不会把配置错误误判成代码问题。
 */
@Component
@Order(1)
public class StartupChecker implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupChecker.class);

    private final DataSource dataSource;

    public StartupChecker(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(ApplicationArguments args) {
        try (Connection conn = dataSource.getConnection()) {
            log.info("==================== 启动自检 ====================");
            log.info("数据库连接成功：{}", conn.getMetaData().getURL());
            log.info("数据库版本：{}", conn.getMetaData().getDatabaseProductVersion());
            log.info("当前库：{}", conn.getCatalog());
            log.info("接口文档：http://localhost:8080/doc.html");
            log.info("健康检查：http://localhost:8080/api/health");
            log.info("================================================");
        } catch (Exception e) {
            log.error("==================== 启动自检 ====================");
            log.error("数据库连接失败：{}", e.getMessage());
            log.error("请依次检查：");
            log.error("  1. MySQL 服务是否已启动（services.msc 中查看 MySQL80）");
            log.error("  2. backend/application-local.yml 中的 password 是否填了你本机 MySQL 的密码（见 README 第 2 步）");
            log.error("  3. 是否已执行 03-数据库/init.sql 建库建表");
            log.error("注意：数据库不通不影响服务启动，但所有数据库相关接口都会失败");
            log.error("================================================");
        }
    }
}
