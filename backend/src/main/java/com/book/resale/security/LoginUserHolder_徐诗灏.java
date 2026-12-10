package com.book.resale.security;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.entity.UserInfo_胡欣怡;
import com.book.resale.mapper.UserInfoMapper_胡欣怡;
import org.springframework.stereotype.Component;

/**
 * 订单模块取"当前登录人"的方式（兼容两种情况，方便和全组联调）：
 * <ol>
 *   <li>请求头带 Authorization: Bearer token（登录模块完成后）→ 从 JWT 里取用户 ID 和角色</li>
 *   <li>请求头带 X-User-Id（登录模块完成前，购物模块和卖家模块都用这种）→ 按用户 ID 查角色</li>
 * </ol>
 * 两种都没有就视为未登录（401）。
 *
 * @author 徐诗灏
 */
@Component
public class LoginUserHolder_徐诗灏 {

    public static final int ROLE_ADMIN = 3;

    private final JwtUtil_胡欣怡 jwtUtil;
    private final UserInfoMapper_胡欣怡 userInfoMapper;

    public LoginUserHolder_徐诗灏(JwtUtil_胡欣怡 jwtUtil, UserInfoMapper_胡欣怡 userInfoMapper) {
        this.jwtUtil = jwtUtil;
        this.userInfoMapper = userInfoMapper;
    }

    /** 当前登录人：用户 ID + 角色（1 买家 2 卖家 3 管理员） */
    public record LoginUser(Long userId, Integer role) {
        public boolean isAdmin() {
            return role != null && role == ROLE_ADMIN;
        }
    }

    public LoginUser resolve(Long headerUserId, String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            JwtUtil_胡欣怡.Payload payload = jwtUtil.parse(authorization.substring(7).trim());
            if (payload == null) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED, "登录已过期，请重新登录");
            }
            return new LoginUser(payload.userId(), payload.role());
        }
        if (headerUserId == null || headerUserId <= 0) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED, "请先登录（缺少 X-User-Id 请求头）");
        }
        UserInfo_胡欣怡 user = userInfoMapper.selectById(headerUserId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED, "账号不存在或已被禁用");
        }
        return new LoginUser(user.getId(), user.getRole());
    }

    /** 管理员操作（发货、退款审核等）调用这个方法，不是管理员直接拒绝 */
    public LoginUser resolveAdmin(Long headerUserId, String authorization) {
        LoginUser user = resolve(headerUserId, authorization);
        if (!user.isAdmin()) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "该操作仅管理员可执行");
        }
        return user;
    }
}
