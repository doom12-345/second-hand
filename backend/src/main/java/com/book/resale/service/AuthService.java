package com.book.resale.service;

import com.book.resale.dto.LoginDTO;
import com.book.resale.vo.LoginVO;
import com.book.resale.vo.UserVO;

/**
 * 认证业务。
 */
public interface AuthService {

    /**
     * 登录。
     *
     * @param dto      登录入参
     * @param clientIp 客户端 IP，用于记录最后登录地址
     * @return token 与用户信息
     */
    LoginVO login(LoginDTO dto, String clientIp);

    /**
     * 按 token 里的用户 ID 查当前用户。查不到（被删）说明 token 应作废。
     */
    UserVO currentUser(Long userId);
}
