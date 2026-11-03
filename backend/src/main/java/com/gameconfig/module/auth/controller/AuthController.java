package com.gameconfig.module.auth.controller;

import com.gameconfig.common.Result;
import com.gameconfig.module.auth.dto.LoginRequest;
import com.gameconfig.module.auth.dto.LoginResponse;
import com.gameconfig.module.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    /** 当前登录用户信息（从 JWT 拦截器注入的 attribute 中取） */
    @GetMapping("/me")
    public Result<Map<String, Object>> me(
            @RequestAttribute(com.gameconfig.config.JwtInterceptor.ATTR_USERNAME) String username,
            @RequestAttribute(com.gameconfig.config.JwtInterceptor.ATTR_PERMS) List<String> perms) {
        return Result.ok(Map.of("username", username, "permissions", perms));
    }
}
