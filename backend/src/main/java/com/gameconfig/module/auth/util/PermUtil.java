package com.gameconfig.module.auth.util;

import com.gameconfig.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/** 接口级权限校验工具：从 JWT 拦截器注入的 attribute 里取当前用户权限码 */
public class PermUtil {

    public static void require(HttpServletRequest request, String permCode) {
        Object perms = request.getAttribute(com.gameconfig.config.JwtInterceptor.ATTR_PERMS);
        if (!(perms instanceof List<?> list) || !list.contains(permCode)) {
            throw new BusinessException(403, "没有操作权限: " + permCode);
        }
    }
}
