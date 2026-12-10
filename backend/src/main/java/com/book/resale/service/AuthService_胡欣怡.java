package com.book.resale.service;

import com.book.resale.dto.LoginDTO_胡欣怡;
import com.book.resale.dto.ProfileUpdateDTO_胡欣怡;
import com.book.resale.dto.RegisterDTO_胡欣怡;
import com.book.resale.vo.LoginVO_胡欣怡;
import com.book.resale.vo.UserVO_胡欣怡;

/**
 * 认证业务。
 */
public interface AuthService_胡欣怡 {

    /**
     * 注册。成功后直接签发 token，前端不必再走一次登录。
     *
     * @param dto      注册入参
     * @param clientIp 客户端 IP，写入最后登录地址
     * @return token 与用户信息
     */
    LoginVO_胡欣怡 register(RegisterDTO_胡欣怡 dto, String clientIp);

    /**
     * 登录。
     *
     * @param dto      登录入参
     * @param clientIp 客户端 IP，用于记录最后登录地址
     * @return token 与用户信息
     */
    LoginVO_胡欣怡 login(LoginDTO_胡欣怡 dto, String clientIp);

    /**
     * 按 token 里的用户 ID 查当前用户。查不到（被删）说明 token 应作废。
     */
    UserVO_胡欣怡 currentUser(Long userId);

    /**
     * 修改个人信息。只更新传了的字段，未传的保持原值。
     * <p>
     * 变更手机号时做全局唯一校验，排除自己。校验逻辑与注册共用同一个方法，
     * 避免出现注册拦住重复手机号、改资料却能改成同号的情况。
     *
     * @param userId 当前登录用户 ID，必须取自 token，不能由前端传入
     * @param dto    修改入参
     * @return 更新后的用户信息
     */
    UserVO_胡欣怡 updateProfile(Long userId, ProfileUpdateDTO_胡欣怡 dto);
}
