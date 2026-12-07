package com.book.resale.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置。
 * <p>
 * 1. 分页插件：所有列表接口统一用 Page 对象分页，不要自己在 SQL 里写 limit。
 * 2. 防全表更新插件：拦截没有 where 条件的 update/delete，避免误删整张表。
 */
@Configuration
public class MybatisPlusConfig_胡欣怡 {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        PaginationInnerInterceptor page = new PaginationInnerInterceptor(DbType.MYSQL);
        // 单页最大条数，防止前端传 pageSize=100000 拖垮数据库
        page.setMaxLimit(200L);
        // 页码超过总页数时回到首页，而不是返回空列表
        page.setOverflow(true);
        interceptor.addInnerInterceptor(page);

        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
        return interceptor;
    }
}
