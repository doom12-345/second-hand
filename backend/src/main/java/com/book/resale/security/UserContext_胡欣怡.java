package com.book.resale.security;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;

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

    // ==================== 数据归属校验 ====================
    //
    // 前面 @RequireRole_胡欣怡 和前拦截器里的 URL 前缀规则，解决的是「角色对不对」：
    // 卖家能不能调卖家接口。但还有一种越权它挡不住——「卖家 A 拿着自己的合法 token，
    // 去改卖家 B 的寄售单」。两者角色相同、路径合法，角色校验全过，数据却串了。
    // 这就是横向越权（IDOR），是电商类系统最常见的漏洞，也是答辩时最容易被追问的点。
    //
    // 所以业务里凡是「按 id 改/删一条属于自己的数据」，都必须先调下面两个方法之一。
    // 校验拿的是 token 里的 userId 和数据库里查出来的 ownerId 对比，
    // 前端传什么 id 都不影响判断。

    /**
     * 要求当前登录人就是这条数据的归属人，管理员也不例外。
     * <p>
     * 适用：买家改自己的收货地址、卖家改自己的收款账户 —— 这类操作没有"代办"的业务语义，
     * 管理员也不该替用户改。
     */
    public static void requireSelf(Long ownerId) {
        CurrentUser user = requireLogin();
        if (ownerId == null || !ownerId.equals(user.userId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "只能操作自己的数据");
        }
    }

    /**
     * 要求当前登录人是归属人，或者管理员。
     * <p>
     * 适用：寄售单、订单这类需要客服/运营介入的业务。管理员放行是业务需要，
     * 但要配合审计日志记录"谁代谁操作的"，否则管理员账号就是一个无限权限的黑洞。
     */
    public static void requireSelfOrAdmin(Long ownerId) {
        CurrentUser user = requireLogin();
        if (user.isAdmin()) {
            return;
        }
        if (ownerId == null || !ownerId.equals(user.userId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "只能操作自己的数据");
        }
    }

    /**
     * 要求已登录。
     * <p>
     * 正常情况下能进到 Controller 就说明拦截器已经放行了，这里属于兜底：
     * 万一组员把接口挂到了白名单路径下（例如误挂到 /api/public/），
     * 这里还能挡住，而不是拿一个 null 的 userId 去查库。
     */
    public static CurrentUser requireLogin() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED);
        }
        return user;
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
