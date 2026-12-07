package com.book.resale.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 接口文档配置（Knife4j 4.x，基于 OpenAPI 3）。
 * <p>
 * 启动后访问：http://localhost:8080/doc.html
 * 组员在这里能看到全部接口、字段说明，并可直接点击"调试"发请求。
 */
@Configuration
public class Knife4jConfig_胡欣怡 {

    @Bean
    public OpenAPI bookResaleOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("二手书寄售平台 接口文档")
                        .description("""
                                软件工程课程大作业。前后端分离，统一返回体 Result_胡欣怡，业务码 200 表示成功。
                                鉴权方式：登录后拿到 JWT，在请求头 Authorization 中携带 Bearer <token>。
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("胡欣怡"))
                        .license(new License().name("课程作业，仅供学习")));
    }
}
