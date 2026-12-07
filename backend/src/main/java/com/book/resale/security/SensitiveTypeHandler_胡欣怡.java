package com.book.resale.security;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 敏感字段的 MyBatis 类型处理器：写库时自动加密，读库时自动解密。
 * <p>
 * 挂在实体字段上即可（见 UserInfo_胡欣怡 的 idCardNo、SellerBankAccount_胡欣怡 的 accountNo）：
 * <pre>
 * &#64;TableField(typeHandler = SensitiveTypeHandler_胡欣怡.class)
 * private String idCardNo;
 * </pre>
 * 挂上之后，业务代码里 {@code user.setIdCardNo("320102199001011234")} 就是普通赋值，
 * 不用自己调加密方法，也不会有人忘记调用——这正是把安全做在数据层而不是业务层的原因。
 * <p>
 * <b>三个必须知道的限制</b>：
 * <ol>
 *   <li>实体类必须加 {@code @TableName(autoResultMap = true)}，否则查询时走的是
 *       MyBatis 的自动映射，<b>不会</b>经过本类，读出来还是密文。这不是可选优化，
 *       是功能前提。见 UserInfo_胡欣怡 类上的注解。</li>
 *   <li>加密字段<b>不能作为查询条件</b>。Wrapper 的 eq/like 用的是原值去比对密文，
 *       永远匹配不上（每次加密的 IV 不同，同一明文两次加密结果都不一样）。
 *       需要按手机号、身份证号查人时，只能先按其它字段定位，再在内存里比对。</li>
 *   <li>自己写的 {@code @Select} 手写 SQL 要用 resultMap 显式声明本处理器，
 *       不能只写 resultType。</li>
 * </ol>
 */
public class SensitiveTypeHandler_胡欣怡 extends BaseTypeHandler<String> {

    /**
     * 由 DataCryptoConfig_胡欣怡 在容器启动时注入。
     * <p>
     * 为什么用静态字段而不是 Spring 注入：TypeHandler 是 MyBatis 自己 new 出来的
     * （反射实例化），不经过 Spring 容器，构造参数注入拿不到。这是 MyBatis 生态里的
     * 通行做法，代价是一个可变的静态字段，用 volatile + 一次性设置把风险降到最低。
     */
    private static volatile AesCipher_胡欣怡 cipher;

    /** 容器启动时调用一次。重复调用无副作用。 */
    public static void use(AesCipher_胡欣怡 aesCipher) {
        cipher = aesCipher;
    }

    private static AesCipher_胡欣怡 requireCipher() {
        AesCipher_胡欣怡 current = cipher;
        if (current == null) {
            throw new IllegalStateException(
                    "敏感字段处理器尚未初始化。请确认 DataCryptoConfig_胡欣怡 已被 Spring 扫描到，"
                            + "且 app.security.data-key 已配置。");
        }
        return current;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType)
            throws SQLException {
        // 加密后再落库。空串不加密，保持"没填"和"填了空"在库里的区别。
        ps.setString(i, requireCipher().encrypt(parameter));
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return requireCipher().decrypt(rs.getString(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return requireCipher().decrypt(rs.getString(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return requireCipher().decrypt(cs.getString(columnIndex));
    }
}
