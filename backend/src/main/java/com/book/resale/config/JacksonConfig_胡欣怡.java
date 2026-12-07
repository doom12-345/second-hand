package com.book.resale.config;

import com.book.resale.security.XssStringDeserializer_胡欣怡;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * JSON 序列化配置。
 * <p>
 * 这里有两套 ObjectMapper，用途完全不同，不能混用：
 * <p>
 * 1. <b>Web 层那套</b>（Spring MVC 默认的）带 XSS 转义。凡是 {@code @RequestBody}
 *    进来的字符串都会被 {@link XssStringDeserializer_胡欣怡} 处理一遍。
 * 2. <b>内部那套</b>（{@code plainObjectMapper}）不带任何改写，专门给 Redis 缓存用。
 * <p>
 * 为什么必须分开：缓存里存的本来就是「已经转义过的数据」，如果读缓存时再过一次
 * 转义，{@code &lt;p&gt;} 会变成 {@code &amp;lt;p&amp;gt;}，而且每刷一次缓存就多叠一层，
 * 页面上的文字会逐次变长且越来越乱。这个 bug 不会报错，只会在演示时表现为
 * "首页书名怎么带着一堆 &amp;"，排查成本很高，所以从源头上隔开。
 */
@Configuration
public class JacksonConfig_胡欣怡 {

    /**
     * 给 Spring MVC 的 ObjectMapper 挂上字符串转义。
     * <p>
     * 用 customizer 而不是直接 new 一个 ObjectMapper：Spring Boot 的自动配置
     * 还会往 mapper 上装 JavaTimeModule、配置日期格式、注册 Knife4j 需要的模块，
     * 自己 new 一个会把这些全丢掉，表现为接口里的时间字段变成一串数字时间戳。
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer xssStringCustomizer() {
        return builder -> builder.deserializerByType(String.class, new XssStringDeserializer_胡欣怡());
    }

    /**
     * 内部使用的 ObjectMapper：不做任何入参改写。
     * <p>
     * 目前的使用者只有 CacheService_胡欣怡（Redis 读写）、以及将来需要手工序列化
     * 到磁盘/消息队列的组件。业务接口的出入参<b>不要</b>用它。
     * <p>
     * 日期格式、时区、NON_NULL 三项刻意与 application.yml 的 jackson 配置保持一致，
     * 否则同一份数据"走接口"和"走缓存"出来的 JSON 结构不一样，联调时对不上。
     */
    @Bean("plainObjectMapper")
    public ObjectMapper plainObjectMapper() {
        ObjectMapper mapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                // 缓存里的对象可能比当前 VO 少字段（发了新版、旧缓存还没过期），
                // 遇到不认识的字段直接忽略，不要让整个缓存读取抛异常降级成回源。
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        mapper.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper;
    }
}
