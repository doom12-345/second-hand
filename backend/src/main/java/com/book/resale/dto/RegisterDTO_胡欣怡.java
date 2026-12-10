package com.book.resale.dto;

import com.book.resale.common.ValidationRules_胡欣怡;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册入参。
 * <p>
 * 与登录入参不同，这里做完整的格式校验。登录接口放宽是因为老账号不能被后加的规则挡在门外，
 * 注册接口则必须在数据落库前拦住不合规的输入，否则脏数据一旦写入，后面每条查询都要兼容它。
 * <p>
 * 密码长度上限取 20，不只是产品习惯。BCrypt 只处理前 72 字节，超出部分会被截断或者直接报错，
 * 而 UTF-8 下一个汉字占 3 字节，20 个汉字就是 60 字节，刚好在安全范围内。
 */
@Schema(description = "注册请求")
public class RegisterDTO_胡欣怡 {

    @Schema(description = "登录名，字母开头，4 到 20 位，可含字母数字与下划线", example = "buyer02",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = ValidationRules_胡欣怡.USERNAME_REGEX,
            message = ValidationRules_胡欣怡.USERNAME_MESSAGE)
    private String username;

    @Schema(description = "手机号，注册后不可重复", example = "13800138002",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = ValidationRules_胡欣怡.PHONE_REGEX,
            message = ValidationRules_胡欣怡.PHONE_MESSAGE)
    private String phone;

    @Schema(description = "密码，6 到 20 位", example = "abc123456",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    @Size(min = ValidationRules_胡欣怡.PASSWORD_MIN, max = ValidationRules_胡欣怡.PASSWORD_MAX,
            message = ValidationRules_胡欣怡.PASSWORD_MESSAGE)
    private String password;

    @Schema(description = "昵称，不填时默认与用户名相同", example = "小胡")
    @Size(max = ValidationRules_胡欣怡.NICKNAME_MAX, message = "昵称最长 50 个字符")
    private String nickname;

    @Schema(description = "注册角色，1 买家 2 卖家，不填默认 1。管理员只能由后台创建，不接受注册",
            example = "1")
    @Min(value = 1, message = "注册角色只能是 1 买家或 2 卖家")
    @Max(value = 2, message = "注册角色只能是 1 买家或 2 卖家")
    private Integer role;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    @Override
    public String toString() {
        // 不打印密码。日志里出现明文密码，等于把凭据写进了可被运维和排查者看到的文件
        return "RegisterDTO_胡欣怡{username='" + username + "', phone='" + phone
                + "', role=" + role + "}";
    }
}
