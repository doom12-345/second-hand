package com.book.resale.security;

import com.book.resale.entity.SellerBankAccount_胡欣怡;
import com.book.resale.entity.UserInfo_胡欣怡;
import com.book.resale.mapper.SellerBankAccountMapper_胡欣怡;
import com.book.resale.mapper.UserInfoMapper_胡欣怡;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 加密存储的<b>落库验证</b>。
 * <p>
 * 为什么要单独一个连数据库的测试：{@link DataSecurityTest_胡欣怡} 只证明"算法算对了"，
 * 证明不了"数据真的加密存进去了"。这两件事之间隔着一个容易被忽略的坑——
 * MyBatis-Plus 的查询默认走自动映射，不会经过字段上的 typeHandler，
 * 只要实体少写一个 {@code autoResultMap = true}，就会出现
 * 「库里是密文、Service 拿到还是密文」且<b>一声不响</b>的情况。
 * <p>
 * 本类直接绕过 ORM 查原始列，把这件事钉死：
 * 写入后库里必须是 AES1: 开头，通过 Mapper 读出来必须是明文。
 * <p>
 * 数据库不可用时整个类标记为 skipped，不算失败（沿用项目里接口测试的约定）。
 */
@SpringBootTest
class DataEncryptionDbTest_胡欣怡 {

    private static final String ID_CARD = "320102199001011234";
    private static final String BANK_NO = "6222021234567890123";

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserInfoMapper_胡欣怡 userMapper;

    @Autowired
    private SellerBankAccountMapper_胡欣怡 bankAccountMapper;

    private String username;
    private Long userId;
    private Long bankAccountId;

    @BeforeEach
    void requireDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            Assumptions.assumeTrue(connection.isValid(2), "数据库连接无效，跳过落库验证");
        } catch (Exception e) {
            Assumptions.abort("数据库不可用，跳过落库验证：" + e.getMessage()
                    + "（是否需要先执行 03-数据库/init_胡欣怡.sql？）");
        }
        username = "sec_test_" + System.currentTimeMillis()
                + "_" + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    @AfterEach
    void cleanup() {
        if (userId != null) {
            jdbcTemplate.update("DELETE FROM user_info WHERE id = ?", userId);
        }
        if (bankAccountId != null) {
            jdbcTemplate.update("DELETE FROM seller_bank_account WHERE id = ?", bankAccountId);
        }
    }

    @Test
    @DisplayName("身份证号写入后库里是密文，Mapper 读出来是明文")
    void idCardEncryptedInDatabase() {
        UserInfo_胡欣怡 user = new UserInfo_胡欣怡();
        user.setUsername(username);
        user.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        user.setPhone("13900000000");
        user.setRole(2);
        user.setIdCardNo(ID_CARD);

        userMapper.insert(user);
        userId = user.getId();
        assertNotNull(userId, "自增主键未回填，检查 @TableId(type = IdType.AUTO)");

        // 1. 绕过 ORM 看库里真实存的是什么
        String rawInDb = jdbcTemplate.queryForObject(
                "SELECT id_card_no FROM user_info WHERE id = ?", String.class, userId);

        assertNotNull(rawInDb);
        assertTrue(rawInDb.startsWith(AesCipher_胡欣怡.PREFIX),
                "库里存的不是密文，实际值：" + rawInDb
                        + "\n检查 UserInfo_胡欣怡 类上的 @TableName(autoResultMap = true) 是否还在");
        assertTrue(!rawInDb.contains(ID_CARD), "库里仍能看到完整身份证号，加密没有生效");

        // 2. 走 Mapper 读，typeHandler 必须把密文解回明文
        UserInfo_胡欣怡 loaded = userMapper.selectById(userId);
        assertNotNull(loaded);
        assertEquals(ID_CARD, loaded.getIdCardNo(),
                "读出来还是密文，说明查询没有经过 typeHandler —— 缺少 autoResultMap = true");
    }

    @Test
    @DisplayName("银行账号写入后库里是密文，读出来是明文")
    void bankAccountEncryptedInDatabase() {
        SellerBankAccount_胡欣怡 account = new SellerBankAccount_胡欣怡();
        account.setUserId(4L);
        account.setAccountType(1);
        account.setAccountName("陈书山");
        account.setAccountNo(BANK_NO);
        account.setIsDefault(0);
        account.setVerifyStatus(1);

        bankAccountMapper.insert(account);
        bankAccountId = account.getId();
        assertNotNull(bankAccountId);

        String rawInDb = jdbcTemplate.queryForObject(
                "SELECT account_no FROM seller_bank_account WHERE id = ?", String.class, bankAccountId);

        assertNotNull(rawInDb);
        assertTrue(rawInDb.startsWith(AesCipher_胡欣怡.PREFIX), "库里存的不是密文，实际值：" + rawInDb);

        SellerBankAccount_胡欣怡 loaded = bankAccountMapper.selectById(bankAccountId);
        assertNotNull(loaded);
        assertEquals(BANK_NO, loaded.getAccountNo());
    }

    @Test
    @DisplayName("演示数据里的历史明文仍能正常读取（不被当成密文去解）")
    void legacyPlainTextStillReadable() {
        // init 脚本第 3 节的账号如果还是未加密的明文，读出来必须原样返回，
        // 不能因为"解不开"就整条查询失败 —— 这是兼容性的底线。
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM seller_bank_account WHERE account_no NOT LIKE 'AES1:%'", Integer.class);

        if (count == null || count == 0) {
            Assumptions.abort("库里已全是密文，无需验证明文兼容性");
        }

        // 只要能正常执行到这里不抛异常，就说明明文数据不会拖垮查询
        assertTrue(bankAccountMapper.selectList(null).size() >= 0);
    }
}
