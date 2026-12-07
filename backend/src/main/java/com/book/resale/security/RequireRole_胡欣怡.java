package com.book.resale.security;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口角色限制。不写则任何已登录用户都能访问。
 * <p>
 * 用法（组员直接照抄）：
 * <pre>
 * &#64;RequireRole_胡欣怡(3)              // 只有管理员
 * &#64;RequireRole_胡欣怡({2, 3})         // 卖家或管理员
 * </pre>
 * 写在方法上优先于写在类上；都没写表示"登录即可访问"。
 * <p>
 * 这里只做"角色够不够"的判断，不做"这条数据是不是我的"。
 * 后者必须在 Service 里按 userId 过滤查询条件，属于水平越权防护，
 * 注解管不了——例如卖家查自己的寄售单，SQL 必须带 seller_id = 当前用户。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole_胡欣怡 {

    /** 允许访问的角色：1 买家 2 卖家 3 管理员 */
    int[] value();
}
