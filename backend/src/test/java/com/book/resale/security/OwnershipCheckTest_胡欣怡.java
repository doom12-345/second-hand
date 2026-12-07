package com.book.resale.security;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 数据归属校验测试（横向越权防护）。
 * <p>
 * 这类漏洞的场景很具体：卖家 A 拿到自己的 token，把请求里的寄售单 id 改成卖家 B 的。
 * 角色校验全过（他就是合法卖家）、路径校验全过（就是卖家接口），
 * 如果业务代码不比对"这条数据是不是他的"，B 的寄售单就被改了。
 * <p>
 * 这里不连数据库，直接构造上下文验证规则本身。
 */
class OwnershipCheckTest_胡欣怡 {

    private static final Long SELLER_A = 4L;
    private static final Long SELLER_B = 5L;

    @AfterEach
    void clearContext() {
        // 必须清理：ThreadLocal 在测试间会残留，后面用例会读到前一个的身份
        UserContext_胡欣怡.clear();
    }

    private void loginAs(Long userId, Integer role) {
        UserContext_胡欣怡.set(new UserContext_胡欣怡.CurrentUser(userId, "u" + userId, role));
    }

    @Test
    @DisplayName("操作自己的数据：通过")
    void ownDataAllowed() {
        loginAs(SELLER_A, 2);

        assertDoesNotThrow(() -> UserContext_胡欣怡.requireSelf(SELLER_A));
        assertDoesNotThrow(() -> UserContext_胡欣怡.requireSelfOrAdmin(SELLER_A));
    }

    @Test
    @DisplayName("操作他人的数据：拒绝（这是横向越权的核心防线）")
    void othersDataRejected() {
        loginAs(SELLER_A, 2);

        BusinessException_胡欣怡 e = assertThrows(BusinessException_胡欣怡.class,
                () -> UserContext_胡欣怡.requireSelf(SELLER_B));
        assertEquals(ResultCode_胡欣怡.FORBIDDEN.getCode(), e.getCode());

        BusinessException_胡欣怡 e2 = assertThrows(BusinessException_胡欣怡.class,
                () -> UserContext_胡欣怡.requireSelfOrAdmin(SELLER_B));
        assertEquals(ResultCode_胡欣怡.FORBIDDEN.getCode(), e2.getCode());
    }

    @Test
    @DisplayName("管理员代办：requireSelfOrAdmin 放行，requireSelf 仍拒绝")
    void adminCanActOnBehalfButNotAlways() {
        loginAs(1L, 3);

        // 客服代卖家处理寄售单是业务需要
        assertDoesNotThrow(() -> UserContext_胡欣怡.requireSelfOrAdmin(SELLER_B));

        // 但"改别人的收货地址"这种没有代办语义，管理员也不该动
        BusinessException_胡欣怡 e = assertThrows(BusinessException_胡欣怡.class,
                () -> UserContext_胡欣怡.requireSelf(SELLER_B));
        assertEquals(ResultCode_胡欣怡.FORBIDDEN.getCode(), e.getCode());
    }

    @Test
    @DisplayName("未登录时给 401，不是 403")
    void notLoggedInIs401() {
        // 区分 401 和 403 的意义：401 提示前端跳登录页，403 提示"你没这个权限，别试了"
        BusinessException_胡欣怡 e = assertThrows(BusinessException_胡欣怡.class,
                () -> UserContext_胡欣怡.requireSelf(SELLER_A));
        assertEquals(ResultCode_胡欣怡.UNAUTHORIZED.getCode(), e.getCode());
    }

    @Test
    @DisplayName("数据归属人 id 为空时不放行（防止查不到数据却当成自己的）")
    void nullOwnerRejected() {
        loginAs(SELLER_A, 2);

        assertThrows(BusinessException_胡欣怡.class, () -> UserContext_胡欣怡.requireSelf(null));
        assertThrows(BusinessException_胡欣怡.class, () -> UserContext_胡欣怡.requireSelfOrAdmin(null));
    }

    @Test
    @DisplayName("登录信息只放 id/用户名/角色，角色判断正确")
    void roleFlags() {
        loginAs(1L, 3);
        assertEquals(true, UserContext_胡欣怡.requireLogin().isAdmin());
        assertEquals(false, UserContext_胡欣怡.requireLogin().isSeller());
        assertEquals(false, UserContext_胡欣怡.requireLogin().isBuyer());
    }
}
