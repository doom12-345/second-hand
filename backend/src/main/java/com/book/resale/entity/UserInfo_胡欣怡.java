package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.book.resale.security.SensitiveTypeHandler_胡欣怡;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

/**
 * 用户实体，对应 user_info 表。
 * <p>
 * 本类同时作为组员的写法模板，请注意三个约定：
 * 1. 类名与表名用 @TableName 绑定，字段名用驼峰，靠 map-underscore-to-camel-case 自动转下划线；
 * 2. 主键用 @TableId(type = IdType.AUTO)，与建表语句的自增一致；
 * 3. is_deleted 加 @TableLogic，删除操作自动变成 update，查询自动排除已删数据。
 * <p>
 * 重要：实体不要直接作为接口返回值，返回前转成 VO，否则 password 等敏感字段会泄露。
 */
@TableName(value = "user_info", autoResultMap = true)
public class UserInfo_胡欣怡 {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录名 */
    private String username;

    /** BCrypt 密文，任何时候都不返回给前端 */
    @JsonIgnore
    private String password;

    private String nickname;

    private String avatarUrl;

    private String phone;

    private String email;

    /** 0 未知 1 男 2 女 */
    private Integer gender;

    /** 1 买家 2 卖家 3 管理员 */
    private Integer role;

    private String realName;

    /**
     * 身份证号：库里存 AES 密文，读出来自动解密，接口不返回。
     * <p>
     * autoResultMap = true 是必须的（见类上的 @TableName）：
     * 少了它，MyBatis-Plus 查询会走自动映射，绕开本字段的 typeHandler，
     * 表现为"库里是密文、Service 里拿到的还是密文"，而且不报错，极难排查。
     */
    @JsonIgnore
    @TableField(typeHandler = SensitiveTypeHandler_胡欣怡.class)
    private String idCardNo;

    private String school;

    /** 1 正常 0 禁用 2 待审核 */
    private Integer status;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getIdCardNo() {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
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

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "UserInfo_胡欣怡{id=" + id + ", username='" + username + "', role=" + role + ", status=" + status + '}';
    }
}
