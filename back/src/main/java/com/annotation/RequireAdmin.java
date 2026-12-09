package com.annotation;

import java.lang.annotation.*;

/**
 * 要求「管理员」角色才能访问。
 * 标注在 Controller 方法或类上，由 AuthorizationInterceptor 基于注解校验，
 * 不再依赖请求 URI 字符串匹配（尾斜杠 / 矩阵参数会绕过字符串判断）。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireAdmin {
}
