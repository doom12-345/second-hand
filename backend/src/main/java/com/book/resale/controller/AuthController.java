package com.book.resale.controller;

import com.book.resale.common.Result;
import com.book.resale.dto.LoginDTO;
import com.book.resale.security.RequireRole;
import com.book.resale.security.UserContext;
import com.book.resale.service.AuthService;
import com.book.resale.vo.LoginVO;
import com.book.resale.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。
 * <p>
 * 除 /login 外，本类其余接口都要带 token（由拦截器校验）。
 * {@code /admin-check} 是给组员看的权限样例，照它给接口加 {@code @RequireRole} 即可。
 */
@Tag(name = "01 认证", description = "登录、当前用户、退出")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "登录", description = "成功后返回 token，之后请求头加 Authorization: Bearer <token>")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        return Result.ok("登录成功", authService.login(dto, clientIp(request)));
    }

    @Operation(summary = "当前登录用户", description = "前端刷新页面后用它恢复登录态，比解析本地 token 更可靠（能拿到最新角色和状态）")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.ok(authService.currentUser(UserContext.userId()));
    }

    @Operation(summary = "退出登录",
            description = "JWT 无状态，服务端不保存会话，此接口仅返回成功；真正失效靠前端删除本地 token")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok("已退出登录", null);
    }

    @Operation(summary = "权限校验样例：仅管理员可访问",
            description = "用 buyer01 登录后调用会返回 403，用来验证角色校验生效")
    @RequireRole(3)
    @GetMapping("/admin-check")
    public Result<String> adminCheck() {
        return Result.ok("你是管理员，可以访问该接口", UserContext.get().username());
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
