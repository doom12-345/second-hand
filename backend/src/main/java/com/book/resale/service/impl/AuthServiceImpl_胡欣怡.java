package com.book.resale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.dto.LoginDTO_胡欣怡;
import com.book.resale.entity.UserInfo_胡欣怡;
import com.book.resale.mapper.UserInfoMapper_胡欣怡;
import com.book.resale.security.JwtUtil_胡欣怡;
import com.book.resale.service.AuthService_胡欣怡;
import com.book.resale.vo.LoginVO_胡欣怡;
import com.book.resale.vo.UserVO_胡欣怡;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证业务实现。
 * <p>
 * 登录流程里三个容易被忽略的安全细节，本项目都做了：
 * 1. 账号不存在与密码错误返回同一句提示，攻击者无法判断账号是否存在；
 * 2. 账号不存在时也执行一次 BCrypt 比对，避免用响应时间差枚举账号（时序攻击）；
 * 3. 密码只走 BCrypt 单向比对，日志里不记录密码，任何情况下不回传密文。
 */
@Service
public class AuthServiceImpl_胡欣怡 implements AuthService_胡欣怡 {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl_胡欣怡.class);

    private final UserInfoMapper_胡欣怡 userInfoMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil_胡欣怡 jwtUtil;
    private final long expireHours;

    /**
     * 账号不存在时用来"陪跑"一次比对的假哈希。
     * 启动时随机生成，代码里不出现任何真实账号的哈希。
     */
    private final String dummyHash;

    public AuthServiceImpl_胡欣怡(UserInfoMapper_胡欣怡 userInfoMapper,
                           PasswordEncoder passwordEncoder,
                           JwtUtil_胡欣怡 jwtUtil,
                           @Value("${app.jwt.expire-hours:24}") long expireHours) {
        this.userInfoMapper = userInfoMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.expireHours = expireHours;
        this.dummyHash = passwordEncoder.encode("timing-protection-dummy");
    }

    @Override
    public LoginVO_胡欣怡 login(LoginDTO_胡欣怡 dto, String clientIp) {
        String username = dto.getUsername().trim();
        UserInfo_胡欣怡 user = userInfoMapper.selectOne(
                new LambdaQueryWrapper<UserInfo_胡欣怡>().eq(UserInfo_胡欣怡::getUsername, username));

        if (user == null) {
            passwordEncoder.matches(dto.getPassword(), dummyHash);
            log.warn("登录失败：账号不存在 username={} ip={}", username, clientIp);
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.LOGIN_FAILED);
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败：密码错误 username={} ip={}", username, clientIp);
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.LOGIN_FAILED);
        }

        // status：1 正常，0 禁用，2 待审核。非正常一律拒绝，提示统一，不透露具体状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            log.warn("登录失败：账号状态异常 username={} status={}", username, user.getStatus());
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.ACCOUNT_DISABLED, "账号不可用，请联系管理员");
        }

        LocalDateTime now = LocalDateTime.now();
        UserInfo_胡欣怡 update = new UserInfo_胡欣怡();
        update.setId(user.getId());
        update.setLastLoginTime(now);
        update.setLastLoginIp(clientIp);
        userInfoMapper.updateById(update);
        user.setLastLoginTime(now);

        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        log.info("登录成功 username={} role={} ip={}", username, user.getRole(), clientIp);
        return new LoginVO_胡欣怡(token, expireHours * 3600, UserVO_胡欣怡.from(user));
    }

    @Override
    public UserVO_胡欣怡 currentUser(Long userId) {
        if (userId == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED);
        }
        UserInfo_胡欣怡 user = userInfoMapper.selectById(userId);
        if (user == null) {
            // token 还没过期但用户已被删除，按未登录处理
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
        return UserVO_胡欣怡.from(user);
    }
}
