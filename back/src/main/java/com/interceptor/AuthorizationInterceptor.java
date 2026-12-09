package com.interceptor;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.alibaba.fastjson.JSONObject;
import com.annotation.IgnoreAuth;
import com.annotation.RequireAdmin;
import com.entity.TokenEntity;
import com.service.TokenService;
import com.utils.R;

/**
 * 权限(Token)验证。
 *
 * 鉴权绑定在方法/类注解上，不再绑定 URI 字符串：
 *   - @IgnoreAuth  : 公开接口
 *   - @RequireAdmin: 仅管理员可访问（方法或类级）
 *   - 其余          : 需登录
 *
 * URI 字符串匹配会被尾斜杠、矩阵参数、大小写等变体绕过，
 * 因此全部移除。
 */
public class AuthorizationInterceptor implements HandlerInterceptor {

    public static final String LOGIN_TOKEN_KEY = "Token";

    private final List<String> allowedOrigins;

    @Autowired
    private TokenService tokenService;

    public AuthorizationInterceptor(
            @Value("${app.cors.allowed-origins:http://localhost:8081,http://localhost:8080,http://127.0.0.1:8081,http://127.0.0.1:8080}")
            List<String> allowedOrigins
    ) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 跨域支持
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
        response.setHeader("Access-Control-Max-Age", "3600");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Headers", "x-requested-with,request-source,Token, Origin,imgType, Content-Type, cache-control,postman-token,Cookie, Accept,authorization");
        String origin = request.getHeader("Origin");
        if (origin != null && allowedOrigins.contains(origin)) {
            response.setHeader("Access-Control-Allow-Origin", origin);
        }
        if (RequestMethod.OPTIONS.name().equals(request.getMethod())) {
            response.setStatus(HttpStatus.OK.value());
            return false;
        }

        // 静态资源等非 Controller 请求不鉴权
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        IgnoreAuth ignoreAuth = handlerMethod.getMethodAnnotation(IgnoreAuth.class);
        RequireAdmin requireAdmin = handlerMethod.getMethodAnnotation(RequireAdmin.class);
        if (requireAdmin == null) {
            requireAdmin = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);
        }

        String token = request.getHeader(LOGIN_TOKEN_KEY);
        TokenEntity tokenEntity = StringUtils.isNotBlank(token)
                ? tokenService.getTokenEntity(token)
                : null;

        // @RequireAdmin 优先于 @IgnoreAuth：同一方法双注解时以管理员门槛为准，
        // 避免公开注解把后台接口悄悄放行（历史教训：autoSort 双注解即公开）。
        if (requireAdmin != null) {
            if (tokenEntity == null) {
                writeJson(response, R.error(401, "请先登录"));
                return false;
            }
            if (!"管理员".equals(tokenEntity.getRole())) {
                writeJson(response, R.error(403, "无后台访问权限"));
                return false;
            }
            bindSession(request, tokenEntity);
            return true;
        }

        if (ignoreAuth != null) {
            // 公开接口；若携带有效 token 则写入 session，便于前端展示当前用户
            if (tokenEntity != null) {
                bindSession(request, tokenEntity);
            }
            return true;
        }

        if (tokenEntity == null) {
            writeJson(response, R.error(401, "请先登录"));
            return false;
        }

        bindSession(request, tokenEntity);
        return true;
    }

    private void bindSession(HttpServletRequest request, TokenEntity tokenEntity) {
        request.getSession().setAttribute("userId", tokenEntity.getUserid());
        request.getSession().setAttribute("role", tokenEntity.getRole());
        request.getSession().setAttribute("tableName", tokenEntity.getTablename());
        request.getSession().setAttribute("username", tokenEntity.getUsername());
    }

    private void writeJson(HttpServletResponse response, Object body) throws IOException {
        PrintWriter writer = null;
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        try {
            writer = response.getWriter();
            writer.print(JSONObject.toJSONString(body));
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }
}
