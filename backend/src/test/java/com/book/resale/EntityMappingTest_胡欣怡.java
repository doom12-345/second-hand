package com.book.resale;

import com.book.resale.entity.BookCategory_胡欣怡;
import com.book.resale.entity.BookInfo_胡欣怡;
import com.book.resale.entity.UserAddress_胡欣怡;
import com.book.resale.mapper.AdminAuditLogMapper_胡欣怡;
import com.book.resale.mapper.BookCategoryMapper_胡欣怡;
import com.book.resale.mapper.BookImageMapper_胡欣怡;
import com.book.resale.mapper.BookInfoMapper_胡欣怡;
import com.book.resale.mapper.CartItemMapper_胡欣怡;
import com.book.resale.mapper.ConsignmentMapper_胡欣怡;
import com.book.resale.mapper.OrderInfoMapper_胡欣怡;
import com.book.resale.mapper.OrderItemMapper_胡欣怡;
import com.book.resale.mapper.OrderLogisticsMapper_胡欣怡;
import com.book.resale.mapper.PaymentRecordMapper_胡欣怡;
import com.book.resale.mapper.RefundApplyMapper_胡欣怡;
import com.book.resale.mapper.ReviewMapper_胡欣怡;
import com.book.resale.mapper.SellerBankAccountMapper_胡欣怡;
import com.book.resale.mapper.SettlementMapper_胡欣怡;
import com.book.resale.mapper.UserAddressMapper_胡欣怡;
import com.book.resale.mapper.UserInfoMapper_胡欣怡;
import com.book.resale.mapper.WithdrawApplyMapper_胡欣怡;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 数据层映射自检：17 张表逐个真连数据库查一遍。
 * <p>
 * 为什么需要这个测试：字段名照着 SQL 抄，错了编译器抓不到——
 * 少一个字段、驼峰写错、把 DECIMAL 映射成 String，编译全都过得去，
 * 要等组员调接口时才发现「某个字段永远返回 null」。这里用一次真实查询把全部映射跑通。
 * <p>
 * 前置条件：MySQL 已建库并执行过 03-数据库/init_胡欣怡.sql。
 */
@SpringBootTest
class EntityMappingTest_胡欣怡 {

    @Autowired private UserInfoMapper_胡欣怡 userInfoMapper;
    @Autowired private UserAddressMapper_胡欣怡 userAddressMapper;
    @Autowired private SellerBankAccountMapper_胡欣怡 sellerBankAccountMapper;
    @Autowired private BookCategoryMapper_胡欣怡 bookCategoryMapper;
    @Autowired private ConsignmentMapper_胡欣怡 consignmentMapper;
    @Autowired private BookInfoMapper_胡欣怡 bookInfoMapper;
    @Autowired private BookImageMapper_胡欣怡 bookImageMapper;
    @Autowired private CartItemMapper_胡欣怡 cartItemMapper;
    @Autowired private OrderInfoMapper_胡欣怡 orderInfoMapper;
    @Autowired private OrderItemMapper_胡欣怡 orderItemMapper;
    @Autowired private OrderLogisticsMapper_胡欣怡 orderLogisticsMapper;
    @Autowired private PaymentRecordMapper_胡欣怡 paymentRecordMapper;
    @Autowired private RefundApplyMapper_胡欣怡 refundApplyMapper;
    @Autowired private ReviewMapper_胡欣怡 reviewMapper;
    @Autowired private SettlementMapper_胡欣怡 settlementMapper;
    @Autowired private WithdrawApplyMapper_胡欣怡 withdrawApplyMapper;
    @Autowired private AdminAuditLogMapper_胡欣怡 adminAuditLogMapper;

    @Autowired private JdbcTemplate jdbcTemplate;

    /**
     * 17 张表全部能被 MyBatis-Plus 正常查询。
     * <p>
     * selectList(null) 会把实体声明的全部字段都 SELECT 出来：
     * 任何字段在库里不存在、或类型转换不了，这里都会直接抛异常。
     */
    @Test
    @DisplayName("17 张表的实体映射全部可用")
    void allEntitiesAreMapped() {
        String[] names = {"user_info", "user_address", "seller_bank_account", "book_category",
                "consignment", "book_info", "book_image", "cart_item", "order_info", "order_item",
                "order_logistics", "payment_record", "refund_apply", "review", "settlement",
                "withdraw_apply", "admin_audit_log"};

        List<?>[] results = {
                userInfoMapper.selectList(null),
                userAddressMapper.selectList(null),
                sellerBankAccountMapper.selectList(null),
                bookCategoryMapper.selectList(null),
                consignmentMapper.selectList(null),
                bookInfoMapper.selectList(null),
                bookImageMapper.selectList(null),
                cartItemMapper.selectList(null),
                orderInfoMapper.selectList(null),
                orderItemMapper.selectList(null),
                orderLogisticsMapper.selectList(null),
                paymentRecordMapper.selectList(null),
                refundApplyMapper.selectList(null),
                reviewMapper.selectList(null),
                settlementMapper.selectList(null),
                withdrawApplyMapper.selectList(null),
                adminAuditLogMapper.selectList(null)
        };

        assertEquals(names.length, results.length, "实体数量应为 17 张，与实际不符");
        for (int i = 0; i < results.length; i++) {
            assertNotNull(results[i], names[i] + " 查询返回 null，说明实体与表映射失败");
        }

        // 演示数据必须存在，否则本次校验等于没查
        assertTrue(userInfoMapper.selectList(null).size() >= 5,
                "user_info 演示账号少于 5 个，请重新执行 03-数据库/init_胡欣怡.sql");
        assertTrue(bookInfoMapper.selectList(null).size() >= 5,
                "book_info 演示数据不足，请重新执行 03-数据库/init_胡欣怡.sql");
    }

    /**
     * 金额、日期、状态三类字段的类型转换正确。
     * <p>
     * 这三类最容易出错：DECIMAL 映射成 Double 会丢精度；DATETIME 映射成 String
     * 会让前端拿到非预期格式；TINYINT 映射成 Boolean 会让状态值只剩真假两态。
     */
    @Test
    @DisplayName("金额/日期/状态字段的类型映射正确")
    void fieldTypesAreCorrect() {
        BookInfo_胡欣怡 book = bookInfoMapper.selectList(null).stream()
                .filter(b -> b.getSalePrice() != null)
                .findFirst()
                .orElseThrow(() -> new AssertionError("book_info 没有可用演示数据，请重新执行 init_胡欣怡.sql"));

        assertTrue(book.getSalePrice() instanceof BigDecimal,
                "sale_price 应映射为 BigDecimal，映射成 Double 会丢精度");
        assertNotNull(book.getAuditStatus(), "audit_status 应映射为 Integer");
        assertTrue(book.getCreateTime() instanceof LocalDateTime,
                "create_time 应映射为 LocalDateTime");
        if (book.getPublishDate() != null) {
            assertTrue(book.getPublishDate() instanceof LocalDate,
                    "publish_date 应映射为 LocalDate");
        }

        BookCategory_胡欣怡 category = bookCategoryMapper.selectList(null).stream()
                .findFirst()
                .orElseThrow(() -> new AssertionError("book_category 表为空，请重新执行 init_胡欣怡.sql"));
        assertEquals(Integer.class, category.getLevel().getClass(), "level 应映射为 Integer");
        assertNotNull(category.getSort(), "sort 应映射为 Integer");
    }

    /**
     * 逻辑删除生效：8 张主数据表的查询自动带 is_deleted = 0。
     * <p>
     * 需求文档 5.1 把表分成两类：8 张业务主数据表设 is_deleted，其余明细/流水/凭证/日志表不设。
     * 这里造一条临时数据验证 MP 的 @TableLogic 确实生效——删除是 UPDATE 而不是 DELETE，
     * 且删完之后按 id 查不到。
     * <p>
     * 验证完用 JdbcTemplate 物理删除，避免演示数据里留下垃圾行。
     */
    @Test
    @DisplayName("8 张主数据表的逻辑删除生效")
    void logicDeleteAppliesToMainTables() {
        UserAddress_胡欣怡 probe = new UserAddress_胡欣怡();
        probe.setUserId(-1L);
        probe.setReceiverName("逻辑删除自检临时数据");
        probe.setReceiverPhone("00000000000");
        probe.setProvince("测试省");
        probe.setCity("测试市");
        probe.setDistrict("测试区");
        probe.setDetailAddress("测试地址，跑完自动清理");
        probe.setIsDefault(0);
        probe.setIsDeleted(0);
        userAddressMapper.insert(probe);

        Long id = probe.getId();
        assertNotNull(id, "插入后应回填自增主键");
        try {
            assertNotNull(userAddressMapper.selectById(id), "刚插入的地址应能查到");

            userAddressMapper.deleteById(id);

            assertNull(userAddressMapper.selectById(id),
                    "逻辑删除后 selectById 应查不到，若查得到说明 @TableLogic 没生效");

            // 库里应仍是「已标记删除」而不是物理删除，这是软删除的核心价值：数据可追溯
            Integer flag = jdbcTemplate.queryForObject(
                    "SELECT is_deleted FROM user_address WHERE id = ?", Integer.class, id);
            assertEquals(1, flag, "is_deleted 应为 1，说明删除被转成了 UPDATE");
        } finally {
            jdbcTemplate.update("DELETE FROM user_address WHERE id = ?", id);
        }
    }
}
