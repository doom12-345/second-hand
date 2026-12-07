package com.book.resale.security;

/**
 * 当前登录用户上下文。
 * <p>
 * 拦截器校验 token 通过后，把用户信息放进 ThreadLocal，Controller 里直接
 * {@code UserContext_胡欣怡.userId()} 就能取到当前操作人，不用每个接口都从参数里传。
 * <p>
 * 两个必须遵守的点：
 * 1. 拦截器的 afterCompletion 里必须调用 {@link #clear()}。Tomcat 线程是复用的，
 * 不清就会串号——A 的请求读到了 B 的身份，这是最隐蔽也最严重的权限 bug。
 * 2. 只放最小信息（id / username / role），不要把整个 UserInfo_胡欣怡 塞进来，
 * 否则改密码后旧上下文里还留着旧密文。
 */
public final class UserContext_胡欣怡 {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext_胡欣怡() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    /** 未登录时返回 null */
    public static CurrentUser get() {
        return HOLDER.get();
    }

    public static Long userId() {
        CurrentUser user = HOLDER.get();
        return user == null ? null : user.userId();
    }

    public static Integer role() {
        CurrentUser user = HOLDER.get();
        return user == null ? null : user.role();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 当前登录用户。
     *
     * @param userId   用户主键
     * @param username 登录名
     * @param role     1 买家 2 卖家 3 管理员
     */
    public record CurrentUser(Long userId, String username, Integer role) {

        public boolean isAdmin() {
            return role != null && role == 3;
        }

        public boolean isSeller() {
            return role != null && role == 2;
        }

        public boolean isBuyer() {
            return role != null && role == 1;
        }
    }
}
