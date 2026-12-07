package com.book.resale.config;

import com.book.resale.security.AesCipher_胡欣怡;
import com.book.resale.security.SensitiveTypeHandler_胡欣怡;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 数据加密设置。
 * <p>
 * 两件事：把配置里的密钥做成 {@link AesCipher_胡欣怡} 实例，
 * 再把它交给 {@link SensitiveTypeHandler_胡欣怡} 这个 MyBatis 类型处理器。
 * <p>
 * 必须保证这一步在第一次数据库查询<b>之前</b>完成。放在 {@code @Configuration} 的
 * {@code @Bean} 里，Spring 启动期就会执行；如果改成 {@code @PostConstruct} 或懒加载，
 * 一旦有比它更早执行的查询（例如启动自检），就会撞上"处理器尚未初始化"的异常。
 */
@Configuration
public class DataCryptoConfig_胡欣怡 {

    private static final Logger log = LoggerFactory.getLogger(DataCryptoConfig_胡欣怡.class);

    /**
     * @param dataKey 来自 application.yml 的 {@code app.security.data-key}，
     *                也可以用环境变量 DATA_KEY 覆盖。生产环境必须换成随机长字符串，
     *                且<b>绝不可提交到公开仓库</b>——密钥泄露等于加密白做。
     */
    @Bean
    public AesCipher_胡欣怡 dataCipher(@Value("${app.security.data-key:}") String dataKey) {
        AesCipher_胡欣怡 cipher = new AesCipher_胡欣怡(dataKey);
        SensitiveTypeHandler_胡欣怡.use(cipher);
        log.info("敏感字段加密已启用（AES/GCM，密钥来源 app.security.data-key）");
        return cipher;
    }
}
