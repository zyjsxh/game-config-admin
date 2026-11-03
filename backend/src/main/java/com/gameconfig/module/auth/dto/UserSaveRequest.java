package com.gameconfig.module.auth.dto;

import lombok.Data;

import java.util.List;

/** 创建/编辑用户请求 */
@Data
public class UserSaveRequest {
    private Long id;
    private String username;
    /** 明文密码（创建/重置时必填） */
    private String password;
    private String nickname;
    private Integer status;
    /** 分配的角色 ID 列表 */
    private List<Long> roleIds;
}
