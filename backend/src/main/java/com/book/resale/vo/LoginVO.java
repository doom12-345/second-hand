package com.book.resale.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录成功返回。
 * <p>
 * 前端拿到后：token 存起来（localStorage 或 sessionStorage），
 * 之后每次请求加请求头 {@code Authorization: Bearer <token>}；
 * role 决定跳到买家端、卖家端还是后台。
 */
@Schema(description = "登录结果")
public class LoginVO {

    @Schema(description = "访问令牌")
    private String token;

    @Schema(description = "令牌类型，固定 Bearer", example = "Bearer")
    private String tokenType;

    @Schema(description = "有效期（秒）", example = "86400")
    private long expiresIn;

    @Schema(description = "登录用户信息")
    private UserVO user;

    public LoginVO(String token, long expiresIn, UserVO user) {
        this.token = token;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserVO getUser() {
        return user;
    }

    public void setUser(UserVO user) {
        this.user = user;
    }
}
