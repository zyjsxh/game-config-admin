package com.gameconfig.module.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gameconfig.common.BusinessException;
import com.gameconfig.module.auth.dto.UserSaveRequest;
import com.gameconfig.module.auth.entity.SysRole;
import com.gameconfig.module.auth.entity.SysUser;
import com.gameconfig.module.auth.entity.SysUserRole;
import com.gameconfig.module.auth.mapper.SysRoleMapper;
import com.gameconfig.module.auth.mapper.SysUserMapper;
import com.gameconfig.module.auth.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** 系统用户管理服务 */
@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /** 用户列表（含角色名） */
    public List<Map<String, Object>> listUsers() {
        return userMapper.selectList(new LambdaQueryWrapper<SysUser>().orderByAsc(SysUser::getId))
                .stream().map(u -> {
                    List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                                    .eq(SysUserRole::getUserId, u.getId()))
                            .stream().map(SysUserRole::getRoleId).toList();
                    List<String> roleNames = roleIds.isEmpty() ? List.of()
                            : roleMapper.selectBatchIds(roleIds).stream().map(SysRole::getName).toList();
                    return Map.<String, Object>of(
                            "id", u.getId(),
                            "username", u.getUsername(),
                            "nickname", u.getNickname(),
                            "status", u.getStatus(),
                            "createdAt", u.getCreatedAt().toString(),
                            "roleIds", roleIds,
                            "roleNames", roleNames
                    );
                }).toList();
    }

    public List<SysRole> listRoles() {
        return roleMapper.selectList(null);
    }

    @Transactional
    public void saveUser(UserSaveRequest req) {
        if (req.getId() == null) {
            // 新建
            if (req.getUsername() == null || req.getPassword() == null || req.getPassword().isBlank()) {
                throw new BusinessException("用户名和密码必填");
            }
            Long dup = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, req.getUsername()));
            if (dup > 0) {
                throw new BusinessException("用户名已存在: " + req.getUsername());
            }
            SysUser u = new SysUser();
            u.setUsername(req.getUsername());
            u.setPassword(passwordEncoder.encode(req.getPassword()));
            u.setNickname(req.getNickname() == null ? req.getUsername() : req.getNickname());
            u.setStatus(1);
            userMapper.insert(u);
            assignRoles(u.getId(), req.getRoleIds());
        } else {
            // 编辑（不改密码，走 resetPassword）
            SysUser u = userMapper.selectById(req.getId());
            if (u == null) throw new BusinessException("用户不存在");
            if (req.getNickname() != null) u.setNickname(req.getNickname());
            if (req.getStatus() != null) u.setStatus(req.getStatus());
            userMapper.updateById(u);
            if (req.getRoleIds() != null) {
                userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, req.getId()));
                assignRoles(req.getId(), req.getRoleIds());
            }
        }
    }

    private void assignRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null) return;
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }

    @Transactional
    public void resetPassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("新密码至少 6 位");
        }
        SysUser u = userMapper.selectById(id);
        if (u == null) throw new BusinessException("用户不存在");
        u.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(u);
    }

    public void toggleStatus(Long id, int status) {
        SysUser u = userMapper.selectById(id);
        if (u == null) throw new BusinessException("用户不存在");
        if ("admin".equals(u.getUsername()) && status == 0) {
            throw new BusinessException("不能禁用超级管理员");
        }
        u.setStatus(status);
        userMapper.updateById(u);
    }
}
