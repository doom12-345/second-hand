package com.book.resale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * 登录入参。
 * <p>
 * 只做"非空"校验，不加长度和格式限制：
 * 登录接口对密码做格式校验，等于告诉攻击者密码规则，也会让老账号的密码
 * 在规则调整后突然登不进来。长度限制放在注册接口上。
 */
@Schema(description = "登录请求")
public class LoginDTO_胡欣怡 {

    @Schema(description = "登录名", example = "buyer01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "密码不能为空")
    private String password;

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

    @Override
    public String toString() {
        // 不打印密码，避免日志泄漏
        return "LoginDTO_胡欣怡{username='" + username + "'}";
    }
}
