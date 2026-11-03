-- 版本管理升级脚本（在已有 game_config 库上执行）
USE game_config;

CREATE TABLE IF NOT EXISTS config_version (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id  BIGINT NOT NULL,
    version_no    INT NOT NULL COMMENT '版本号，角色内递增',
    snapshot      JSON NOT NULL COMMENT '配置快照：{baseAttributes:[], growthBindings:[]}',
    operator      VARCHAR(50) NOT NULL DEFAULT '' COMMENT '操作人',
    remark        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注（如回滚说明）',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_char (character_id)
) COMMENT '角色配置版本';

-- 用户管理权限码
INSERT INTO sys_permission (id, code, name) VALUES (9, 'sys:user:manage', '用户管理');
INSERT INTO sys_role_permission VALUES (1, 9), (2, 9);
