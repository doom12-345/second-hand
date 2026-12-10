package com.book.resale.controller;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.dto.LoginDTO_胡欣怡;
import com.book.resale.dto.ProfileUpdateDTO_胡欣怡;
import com.book.resale.dto.RegisterDTO_胡欣怡;
import com.book.resale.security.RequireRole_胡欣怡;
import com.book.resale.security.UserContext_胡欣怡;
import com.book.resale.service.AuthService_胡欣怡;
import com.book.resale.vo.LoginVO_胡欣怡;
import com.book.resale.vo.UserVO_胡欣怡;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 * <p>
 * 除 /register 与 /login 外，本类其余接口都要带 token（由拦截器校验）。
 * {@code /admin-check} 是给组员看的权限样例，照它给接口加 {@code @RequireRole_胡欣怡} 即可。
 */
@Tag(name = "01 认证", description = "注册、登录、当前用户、修改资料、退出")
@RestController
@RequestMapping("/api/auth")
public class AuthController_胡欣怡 {

    private final AuthService_胡欣怡 authService;

    public AuthController_胡欣怡(AuthService_胡欣怡 authService) {
        this.authService = authService;
    }

    @Operation(summary = "注册",
            description = "注册成功直接返回 token，前端不必再跳一次登录页。默认角色为买家，可传 role=2 注册卖家")
    @PostMapping("/register")
    public Result_胡欣怡<LoginVO_胡欣怡> register(@Valid @RequestBody RegisterDTO_胡欣怡 dto,
                                          HttpServletRequest request) {
        return Result_胡欣怡.ok("注册成功", authService.register(dto, clientIp(request)));
    }

    @Operation(summary = "登录", description = "成功后返回 token，之后请求头加 Authorization: Bearer <token>")
    @PostMapping("/login")
    public Result_胡欣怡<LoginVO_胡欣怡> login(@Valid @RequestBody LoginDTO_胡欣怡 dto, HttpServletRequest request) {
        return Result_胡欣怡.ok("登录成功", authService.login(dto, clientIp(request)));
    }

    @Operation(summary = "当前登录用户", description = "前端刷新页面后用它恢复登录态，比解析本地 token 更可靠（能拿到最新角色和状态）")
    @GetMapping("/me")
    public Result_胡欣怡<UserVO_胡欣怡> me() {
        return Result_胡欣怡.ok(authService.currentUser(UserContext_胡欣怡.userId()));
    }

    @Operation(summary = "退出登录",
            description = "JWT 无状态，服务端不保存会话，此接口仅返回成功；真正失效靠前端删除本地 token")
    @PostMapping("/logout")
    public Result_胡欣怡<Void> logout() {
        return Result_胡欣怡.ok("已退出登录", null);
    }

    @Operation(summary = "修改个人信息",
            description = "只能改自己的资料，身份取自 token，请求体里没有用户 id。字段全部选填，只更新传了的")
    @PutMapping("/profile")
    public Result_胡欣怡<UserVO_胡欣怡> updateProfile(@Valid @RequestBody ProfileUpdateDTO_胡欣怡 dto) {
        // requireLogin 而不是 requireSelf：这里压根没有从请求里取的用户 id，
        // 操作对象只能是当前登录人，不存在横向越权的入口
        Long userId = UserContext_胡欣怡.requireLogin().userId();
        return Result_胡欣怡.ok("资料已更新", authService.updateProfile(userId, dto));
    }

    @Operation(summary = "权限校验样例：仅管理员可访问",
            description = "用 buyer01 登录后调用会返回 403，用来验证角色校验生效")
    @RequireRole_胡欣怡(3)
    @GetMapping("/admin-check")
    public Result_胡欣怡<String> adminCheck() {
        return Result_胡欣怡.ok("你是管理员，可以访问该接口", UserContext_胡欣怡.get().username());
    }

    /**
     * 取客户端真实 IP。经过 Nginx 等代理时 RemoteAddr 是代理地址，
     * 需读 X-Forwarded-For 的第一段。
     */
    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
