package com.book.resale.common;

/**
 * 用户资料的字段规则，注册与修改个人信息共用这一份。
 * <p>
 * 为什么单独抽一个类，而不是两个 DTO 各写一遍注解：
 * 注册和改资料校验的是同一批字段，用户名、手机号、昵称、密码。规则写两处，
 * 迟早会改成一处、漏一处。表现是注册时拦住 5 位密码，改资料时却放过去，
 * 用户改完密码再登录就进不来，排查时得先猜是哪一处的注解没同步。
 * 这里的常量是编译期常量，可以直接作为注解属性使用，两边引用的是同一份取值。
 * <p>
 * 手机号唯一性这类需要查库的规则放不进注解，统一在 AuthServiceImpl_胡欣怡 里
 * 由 assertPhoneAvailable 处理，注册与改资料同样共用那一个方法。
 */
public final class ValidationRules_胡欣怡 {

    private ValidationRules_胡欣怡() {
    }

    /** 登录名：字母开头，4 到 20 位，可含字母数字与下划线。 */
    public static final String USERNAME_REGEX = "^[a-zA-Z][a-zA-Z0-9_]{3,19}$";

    public static final String USERNAME_MESSAGE = "用户名需字母开头，长度 4 到 20 位，只能包含字母、数字与下划线";

    /** 手机号：11 位大陆号段。 */
    public static final String PHONE_REGEX = "^1[3-9]\\d{9}$";

    public static final String PHONE_MESSAGE = "手机号格式不正确";

    /** 邮箱：常规校验，不追求 RFC 5322 全覆盖，前端能提示到位置即可。 */
    public static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    /** 邮箱是选填字段，允许传空串表示清空，所以正则要放行空串。 */
    public static final String EMAIL_OPTIONAL_REGEX = "^$|" + EMAIL_REGEX;

    public static final String EMAIL_MESSAGE = "邮箱格式不正确";

    /**
     * 密码长度下限按课程演示场景取 6。
     * 上限取 20 不只是产品习惯，BCrypt 只处理前 72 字节，超出部分会被截断，
     * 而 UTF-8 下一个汉字占 3 字节，20 个汉字正好 60 字节，仍在安全范围内。
     */
    public static final int PASSWORD_MIN = 6;

    public static final int PASSWORD_MAX = 20;

    public static final String PASSWORD_MESSAGE = "密码长度需在 6 到 20 位之间";

    /** 昵称，对应 user_info.nickname 的 VARCHAR(50)。 */
    public static final int NICKNAME_MAX = 50;

    /** 学校，对应 user_info.school 的 VARCHAR(100)。 */
    public static final int SCHOOL_MAX = 100;

    /** 头像地址，对应 user_info.avatar_url 的 VARCHAR(255)。 */
    public static final int AVATAR_URL_MAX = 255;
}
