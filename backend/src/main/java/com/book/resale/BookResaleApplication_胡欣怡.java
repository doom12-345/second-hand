package com.book.resale;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 二手书寄售平台 启动类。
 * <p>
 * 启动后：
 * 接口文档 http://localhost:8080/doc.html
 * 健康检查 http://localhost:8080/api/health
 */
@SpringBootApplication
@MapperScan("com.book.resale.mapper")
public class BookResaleApplication_胡欣怡 {

    public static void main(String[] args) {
        SpringApplication.run(BookResaleApplication_胡欣怡.class, args);
    }
}
