package com.book.resale.common;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器。
 * <p>
 * 作用：把各种异常统一转成 Result_胡欣怡 结构，避免前端拿到 Spring 默认的堆栈信息，
 * 同时保证服务端日志里保留完整堆栈用于排查。
 */
@RestControllerAdvice
public class GlobalExceptionHandler_胡欣怡 {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler_胡欣怡.class);

    /**
     * 业务异常：可预期，按业务码返回，记录 warn 级日志即可。
     */
    @ExceptionHandler(BusinessException_胡欣怡.class)
    public Result_胡欣怡<Void> handleBusiness(BusinessException_胡欣怡 e, HttpServletRequest request) {
        log.warn("业务异常 uri={} code={} msg={}", request.getRequestURI(), e.getCode(), e.getMessage());
        return Result_胡欣怡.fail(e.getCode(), e.getMessage());
    }

    /**
     * @RequestBody 上的 @Valid 校验失败。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result_胡欣怡<Void> handleValid(MethodArgumentNotValidException e) {
        String msg = joinFieldErrors(e.getBindingResult().getFieldErrors());
        log.warn("参数校验失败：{}", msg);
        return Result_胡欣怡.fail(ResultCode_胡欣怡.PARAM_ERROR, msg.isEmpty() ? ResultCode_胡欣怡.PARAM_ERROR.getMessage() : msg);
    }

    /**
     * 表单绑定校验失败。
     */
    @ExceptionHandler(BindException.class)
    public Result_胡欣怡<Void> handleBind(BindException e) {
        String msg = joinFieldErrors(e.getFieldErrors());
        return Result_胡欣怡.fail(ResultCode_胡欣怡.PARAM_ERROR, msg.isEmpty() ? ResultCode_胡欣怡.PARAM_ERROR.getMessage() : msg);
    }

    /**
     * 拼接多条校验错误。
     * <p>
     * 必须按字段名排序：FieldErrors 底层是无序集合，不排序时同一次请求
     * 两次调用可能给出"用户名；密码"和"密码；用户名"两种顺序，
     * 前端提示文案会莫名跳动，接口测试的断言也不好写。
     */
    private String joinFieldErrors(List<FieldError> errors) {
        return errors.stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("；"));
    }

    /**
     * 缺少必填请求参数。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result_胡欣怡<Void> handleMissingParam(MissingServletRequestParameterException e) {
        return Result_胡欣怡.fail(ResultCode_胡欣怡.PARAM_ERROR, "缺少必填参数：" + e.getParameterName());
    }

    /**
     * 请求方法不支持，例如用 GET 调 POST 接口。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result_胡欣怡<Void> handleMethod(HttpRequestMethodNotSupportedException e) {
        return Result_胡欣怡.fail(ResultCode_胡欣怡.METHOD_NOT_ALLOWED, "不支持 " + e.getMethod() + " 请求");
    }

    /**
     * 路径不存在。
     * <p>
     * Spring Boot 3.2 中，访问未知路径时抛的是 NoResourceFoundException（静态资源未找到），
     * 不会抛 NoHandlerFoundException。若不单独处理，会落到下面的兜底分支被误判成 500。
     * <p>
     * 这里显式声明 HTTP 404：路径写错属于"请求本身无效"，和未登录(401)、无权限(403)同类，
     * 应当体现在 HTTP 状态码上，否则接口测试工具和网关会把错路径当成成功请求。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result_胡欣怡<Void> handleNoResource(NoResourceFoundException e) {
        log.warn("接口不存在 uri=/{}", e.getResourcePath());
        return Result_胡欣怡.fail(ResultCode_胡欣怡.NOT_FOUND, "接口不存在：/" + e.getResourcePath());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result_胡欣怡<Void> handleNotFound(NoHandlerFoundException e) {
        return Result_胡欣怡.fail(ResultCode_胡欣怡.NOT_FOUND, "接口不存在：" + e.getRequestURL());
    }

    /**
     * 兜底：未预料到的异常。对外只给通用提示，完整堆栈写日志，避免泄露内部实现。
     */
    @ExceptionHandler(Exception.class)
    public Result_胡欣怡<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 uri={}", request.getRequestURI(), e);
        return Result_胡欣怡.fail(ResultCode_胡欣怡.SYSTEM_ERROR);
    }
}
