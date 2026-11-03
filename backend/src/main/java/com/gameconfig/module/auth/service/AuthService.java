package com.gameconfig.module.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.auth.dto.LoginRequest;
import com.gameconfig.module.auth.dto.LoginResponse;
import com.gameconfig.module.auth.entity.SysPermission;
import com.gameconfig.module.auth.entity.SysRole;
import com.gameconfig.module.auth.entity.SysRolePermission;
import com.gameconfig.module.auth.entity.SysUser;
import com.gameconfig.module.auth.entity.SysUserRole;
import com.gameconfig.module.auth.mapper.SysPermissionMapper;
import com.gameconfig.module.auth.mapper.SysRoleMapper;
import com.gameconfig.module.auth.mapper.SysRolePermissionMapper;
import com.gameconfig.module.auth.mapper.SysUserMapper;
import com.gameconfig.module.auth.mapper.SysUserRoleMapper;
import com.gameconfig.module.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginResponse login(LoginRequest req) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用");
        }

        // 用户 -> 角色
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, user.getId()))
                .stream().map(SysUserRole::getRoleId).toList();
        List<SysRole> roles = roleIds.isEmpty() ? List.of()
                : roleMapper.selectBatchIds(roleIds);
        List<String> roleCodes = roles.stream().map(SysRole::getCode).toList();

        // 角色 -> 权限
        List<String> permCodes = roleIds.isEmpty() ? List.of()
                : permissionMapper.selectBatchIds(
                        rolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                                        .in(SysRolePermission::getRoleId, roleIds))
                                .stream().map(SysRolePermission::getPermissionId).distinct().toList())
                .stream().map(SysPermission::getCode).distinct().toList();

        String token = jwtUtil.generate(user.getId(), user.getUsername(), permCodes);
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .roles(roleCodes)
                .permissions(permCodes)
                .build();
    }
}
