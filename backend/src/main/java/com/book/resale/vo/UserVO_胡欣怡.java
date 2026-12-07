package com.book.resale.vo;

import com.book.resale.entity.UserInfo_胡欣怡;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 返回给前端的用户信息。
 * <p>
 * 为什么不直接返回 UserInfo_胡欣怡：
 * 实体类字段和数据库一一对应，含 password（BCrypt 密文）、idCardNo（身份证）、
 * isDeleted 等不该给前端的东西。用 VO 只挑需要的字段，是硬性约定。
 */
@Schema(description = "用户信息")
public class UserVO_胡欣怡 {

    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "登录名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatarUrl;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "0 未知 1 男 2 女")
    private Integer gender;

    @Schema(description = "1 买家 2 卖家 3 管理员")
    private Integer role;

    @Schema(description = "角色名称，前端直接展示")
    private String roleName;

    @Schema(description = "学校")
    private String school;

    @Schema(description = "1 正常 0 禁用 2 待审核")
    private Integer status;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    public static UserVO_胡欣怡 from(UserInfo_胡欣怡 user) {
        UserVO_胡欣怡 vo = new UserVO_胡欣怡();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setGender(user.getGender());
        vo.setRole(user.getRole());
        vo.setRoleName(roleName(user.getRole()));
        vo.setSchool(user.getSchool());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        return vo;
    }

    public static String roleName(Integer role) {
        if (role == null) {
            return "未知";
        }
        return switch (role) {
            case 1 -> "买家";
            case 2 -> "卖家";
            case 3 -> "管理员";
            default -> "未知";
        };
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }
}
