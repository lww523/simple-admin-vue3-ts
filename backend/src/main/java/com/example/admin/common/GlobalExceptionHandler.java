package com.example.admin.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：接口抛异常时统一返回 Result，而不是一堆报错页
 */
@Slf4j
@RestControllerAdvice//我是所有controller的异常管家
public class GlobalExceptionHandler {

    // 认证异常：登录失败（账号错误/密码错误）抛这个，返回 401
    // 前端 request 拦截器收到 code=401 → 清登录态、弹 msg、跳登录页
    @ExceptionHandler(AuthException.class)
    public Result<Void> handleAuthException(AuthException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    // 业务异常：Service 层主动抛的 msg 就是要提示前端的话
    // 接收 BusinessException 类型的异常
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class) //接所有类型的异常
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统异常：" + e.getMessage()); //统一json返回
    }
}
