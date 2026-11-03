package com.gameconfig.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;

import com.gameconfig.common.BusinessException;

/**
 * JWT 鉴权拦截器：
 * 1. 除白名单外，所有请求必须携带合法的 Authorization: Bearer <token>
 * 2. 校验通过后把用户信息放入 request attribute，供 Controller/Service 使用
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    public static final String ATTR_UID = "currentUser";
    public static final String ATTR_USERNAME = "currentUsername";
    public static final String ATTR_PERMS = "currentPerms";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true; // 放行预检
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED.value(), "未登录或令牌缺失");
        }
        try {
            Claims claims = jwtUtil.parse(auth.substring(7));
            request.setAttribute(ATTR_UID, claims.get("uid", Long.class));
            request.setAttribute(ATTR_USERNAME, claims.getSubject());
            request.setAttribute(ATTR_PERMS, claims.get("perms", List.class));
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED.value(), "令牌无效或已过期");
        }
    }

    private final com.gameconfig.module.auth.util.JwtUtil jwtUtil;

    public JwtInterceptor(com.gameconfig.module.auth.util.JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
}
