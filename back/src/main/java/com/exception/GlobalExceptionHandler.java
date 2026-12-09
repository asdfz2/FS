package com.exception;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.entity.EIException;
import com.utils.R;

/**
 * 全局异常处理：把参数校验失败等客户端错误统一转成项目自己的 R 响应，
 * 避免落到 Spring 默认 /error 返回 500。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public R handleIllegalArgument(IllegalArgumentException e) {
        return R.error(400, e.getMessage() == null ? "请求参数不合法" : e.getMessage());
    }

    @ExceptionHandler(EIException.class)
    public R handleEIException(EIException e) {
        return R.error(e.getCode(), e.getMsg());
    }
}
