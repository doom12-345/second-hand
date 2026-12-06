package com.book.resale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.resale.common.BusinessException;
import com.book.resale.common.ResultCode;
import com.book.resale.dto.LoginDTO;
import com.book.resale.entity.UserInfo;
import com.book.resale.mapper.UserInfoMapper;
import com.book.resale.security.JwtUtil;
import com.book.resale.service.AuthService;
import com.book.resale.vo.LoginVO;
import com.book.resale.vo.UserVO;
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
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserInfoMapper userInfoMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final long expireHours;

    /**
     * 账号不存在时用来"陪跑"一次比对的假哈希。
     * 启动时随机生成，代码里不出现任何真实账号的哈希。
     */
    private final String dummyHash;

    public AuthServiceImpl(UserInfoMapper userInfoMapper,
                           PasswordEncoder passwordEncoder,
                           JwtUtil jwtUtil,
                           @Value("${app.jwt.expire-hours:24}") long expireHours) {
        this.userInfoMapper = userInfoMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.expireHours = expireHours;
        this.dummyHash = passwordEncoder.encode("timing-protection-dummy");
    }

    @Override
    public LoginVO login(LoginDTO dto, String clientIp) {
        String username = dto.getUsername().trim();
        UserInfo user = userInfoMapper.selectOne(
                new LambdaQueryWrapper<UserInfo>().eq(UserInfo::getUsername, username));

        if (user == null) {
            passwordEncoder.matches(dto.getPassword(), dummyHash);
            log.warn("登录失败：账号不存在 username={} ip={}", username, clientIp);
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            log.warn("登录失败：密码错误 username={} ip={}", username, clientIp);
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        // status：1 正常，0 禁用，2 待审核。非正常一律拒绝，提示统一，不透露具体状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            log.warn("登录失败：账号状态异常 username={} status={}", username, user.getStatus());
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED, "账号不可用，请联系管理员");
        }

        LocalDateTime now = LocalDateTime.now();
        UserInfo update = new UserInfo();
        update.setId(user.getId());
        update.setLastLoginTime(now);
        update.setLastLoginIp(clientIp);
        userInfoMapper.updateById(update);
        user.setLastLoginTime(now);

        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        log.info("登录成功 username={} role={} ip={}", username, user.getRole(), clientIp);
        return new LoginVO(token, expireHours * 3600, UserVO.from(user));
    }

    @Override
    public UserVO currentUser(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        UserInfo user = userInfoMapper.selectById(userId);
        if (user == null) {
            // token 还没过期但用户已被删除，按未登录处理
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
        return UserVO.from(user);
    }
}
