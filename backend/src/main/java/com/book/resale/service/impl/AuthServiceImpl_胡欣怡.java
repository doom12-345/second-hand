package com.book.resale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.dto.LoginDTO_胡欣怡;
import com.book.resale.dto.ProfileUpdateDTO_胡欣怡;
import com.book.resale.dto.RegisterDTO_胡欣怡;
import com.book.resale.entity.UserInfo_胡欣怡;
import com.book.resale.mapper.UserInfoMapper_胡欣怡;
import com.book.resale.security.JwtUtil_胡欣怡;
import com.book.resale.security.MaskUtil_胡欣怡;
import com.book.resale.service.AuthService_胡欣怡;
import com.book.resale.vo.LoginVO_胡欣怡;
import com.book.resale.vo.UserVO_胡欣怡;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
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
    public LoginVO_胡欣怡 register(RegisterDTO_胡欣怡 dto, String clientIp) {
        String username = dto.getUsername().trim();
        String phone = dto.getPhone().trim();
        // 不填角色按买家处理。管理员只有初始化脚本和后台能创建，注册通道不给这个口子
        int role = dto.getRole() == null ? 1 : dto.getRole();

        if (userInfoMapper.selectCount(new LambdaQueryWrapper<UserInfo_胡欣怡>()
                .eq(UserInfo_胡欣怡::getUsername, username)) > 0) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.USERNAME_TAKEN);
        }
        assertPhoneAvailable(phone, null);

        UserInfo_胡欣怡 user = new UserInfo_胡欣怡();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(phone);
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank()
                ? username : dto.getNickname().trim());
        user.setRole(role);
        user.setGender(0);
        user.setStatus(1);
        user.setIsDeleted(0);

        try {
            userInfoMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 预检可能被两个并发请求同时通过，唯一索引是最后一道防线。
            // 到这一步不区分是用户名还是手机号冲突，避免为枚举账号提供接口
            log.warn("注册失败：唯一索引冲突 username={} phone={}", username, MaskUtil_胡欣怡.maskPhone(phone));
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.USERNAME_TAKEN, "用户名或手机号已被注册");
        }

        log.info("注册成功 username={} role={} ip={}", username, role, clientIp);

        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO_胡欣怡(token, expireHours * 3600, UserVO_胡欣怡.from(user));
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

    @Override
    public UserVO_胡欣怡 updateProfile(Long userId, ProfileUpdateDTO_胡欣怡 dto) {
        if (userId == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED);
        }
        UserInfo_胡欣怡 user = userInfoMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }

        UserInfo_胡欣怡 update = new UserInfo_胡欣怡();
        update.setId(userId);
        boolean touched = false;

        String phone = trimToNull(dto.getPhone());
        boolean phoneChanged = phone != null && !phone.equals(user.getPhone());
        if (phoneChanged) {
            assertPhoneAvailable(phone, userId);
            update.setPhone(phone);
            touched = true;
        }

        String nickname = trimToNull(dto.getNickname());
        if (nickname != null) {
            update.setNickname(nickname);
            touched = true;
        }

        // 邮箱、学校、头像允许传空串清空，落库为空串。不传或传 null 表示不修改
        if (dto.getEmail() != null) {
            update.setEmail(dto.getEmail().trim());
            touched = true;
        }
        if (dto.getSchool() != null) {
            update.setSchool(dto.getSchool().trim());
            touched = true;
        }
        if (dto.getAvatarUrl() != null) {
            update.setAvatarUrl(dto.getAvatarUrl().trim());
            touched = true;
        }
        if (dto.getGender() != null) {
            update.setGender(dto.getGender());
            touched = true;
        }

        // 一个字段都没传时不能执行更新。MyBatis-Plus 的 updateById 按非空字段拼 SET，
        // 全空会拼出 UPDATE user_info WHERE id=? 这种非法语句，直接抛异常
        if (!touched) {
            return UserVO_胡欣怡.from(user);
        }

        try {
            userInfoMapper.updateById(update);
        } catch (DuplicateKeyException e) {
            // 预检与更新之间可能被并发请求插入同号手机号，唯一索引兜底
            log.warn("修改资料失败：手机号唯一索引冲突 userId={} phone={}", userId,
                    MaskUtil_胡欣怡.maskPhone(phone));
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PHONE_TAKEN, "手机号已被其他账号使用");
        }

        // 重新查一次，返回库里的最终值。用本次拼出来的 update 对象返回，
        // 未修改的字段会是 null，前端拿到后会把昵称、学校都渲染成空
        UserInfo_胡欣怡 latest = userInfoMapper.selectById(userId);
        log.info("修改资料 userId={} phoneChanged={}", userId, phoneChanged);
        return UserVO_胡欣怡.from(latest);
    }

    /**
     * 手机号全局唯一校验。注册与修改个人信息共用这一个方法。
     * <p>
     * 规则只写一处的原因：两边都查 user_info.phone，唯一索引也只有一条，
     * 但「排除自己」这个条件只有改资料时才有。分开写两份，改资料那份很容易
     * 忘了排除自己，表现是用户不动手机号直接保存也会被判定为重复。
     *
     * @param phone         待校验的手机号，调用前应已 trim
     * @param excludeUserId 需要排除的用户 ID，注册时传 null，改资料时传当前用户
     */
    private void assertPhoneAvailable(String phone, Long excludeUserId) {
        LambdaQueryWrapper<UserInfo_胡欣怡> wrapper = new LambdaQueryWrapper<UserInfo_胡欣怡>()
                .eq(UserInfo_胡欣怡::getPhone, phone);
        if (excludeUserId != null) {
            wrapper.ne(UserInfo_胡欣怡::getId, excludeUserId);
        }
        if (userInfoMapper.selectCount(wrapper) > 0) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PHONE_TAKEN);
        }
    }

    /** trim 后为空串按未填处理。null 与空白的语义在入参里统一成 null。 */
    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
