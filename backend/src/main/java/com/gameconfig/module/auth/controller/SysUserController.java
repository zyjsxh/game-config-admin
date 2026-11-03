package com.gameconfig.module.auth.controller;

import com.gameconfig.module.auth.util.PermUtil;
import com.gameconfig.common.Result;
import com.gameconfig.module.auth.dto.UserSaveRequest;
import com.gameconfig.module.auth.entity.SysRole;
import com.gameconfig.module.auth.service.SysUserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 用户与角色管理（需要 sys:user:manage 权限） */
@RestController
@RequestMapping("/api/sys")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping("/users")
    public Result<List<Map<String, Object>>> users(HttpServletRequest request) {
        PermUtil.require(request, "sys:user:manage");
        return Result.ok(sysUserService.listUsers());
    }

    @GetMapping("/roles")
    public Result<List<SysRole>> roles(HttpServletRequest request) {
        PermUtil.require(request, "sys:user:manage");
        return Result.ok(sysUserService.listRoles());
    }

    @PostMapping("/users")
    public Result<Void> save(@RequestBody UserSaveRequest req, HttpServletRequest request) {
        PermUtil.require(request, "sys:user:manage");
        sysUserService.saveUser(req);
        return Result.ok();
    }

    @PutMapping("/users/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody PasswordBody body,
                                      HttpServletRequest request) {
        PermUtil.require(request, "sys:user:manage");
        sysUserService.resetPassword(id, body.getPassword());
        return Result.ok();
    }

    @PutMapping("/users/{id}/status/{status}")
    public Result<Void> toggleStatus(@PathVariable Long id, @PathVariable int status,
                                     HttpServletRequest request) {
        PermUtil.require(request, "sys:user:manage");
        sysUserService.toggleStatus(id, status);
        return Result.ok();
    }

    @Data
    public static class PasswordBody {
        private String password;
    }
}
