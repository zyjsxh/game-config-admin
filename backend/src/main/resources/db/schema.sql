-- =====================================================
-- 游戏角色数值与成长配置后台 - MySQL 8 建库脚本
-- =====================================================
CREATE DATABASE IF NOT EXISTS game_config DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE game_config;

-- ---------- 系统表：RBAC ----------
CREATE TABLE sys_user (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录名',
    password      VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    nickname      VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '显示名',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '系统用户';

CREATE TABLE sys_role (
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    code       VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色编码',
    name       VARCHAR(50)  NOT NULL COMMENT '角色名称',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '系统角色';

CREATE TABLE sys_permission (
    id       BIGINT PRIMARY KEY AUTO_INCREMENT,
    code     VARCHAR(100) NOT NULL UNIQUE COMMENT '权限码，如 character:edit',
    name     VARCHAR(100) NOT NULL
) COMMENT '权限';

CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) COMMENT '用户-角色';

CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
) COMMENT '角色-权限';

-- ---------- 业务表：角色 / 属性 / 成长 / 公式 ----------
CREATE TABLE game_character (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色编码，如 knight_01',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    profession  VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '职业',
    gender      VARCHAR(10)  NOT NULL DEFAULT '男' COMMENT '性别',
    weapon      VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '武器',
    rarity      TINYINT      NOT NULL DEFAULT 1 COMMENT '稀有度 1~5',
    description VARCHAR(500) NOT NULL DEFAULT '',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '游戏角色';

CREATE TABLE attribute_def (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '属性编码，如 hp/atk/def/crit_rate',
    name        VARCHAR(50)  NOT NULL COMMENT '属性名称',
    data_type   VARCHAR(20)  NOT NULL DEFAULT 'NUMBER' COMMENT 'NUMBER/PERCENT',
    min_value   DECIMAL(18,4) NULL COMMENT '合法最小值',
    max_value   DECIMAL(18,4) NULL COMMENT '合法最大值',
    sort        INT NOT NULL DEFAULT 0 COMMENT '显示顺序',
    description VARCHAR(255) NOT NULL DEFAULT '',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '属性字典';

CREATE TABLE character_base_attribute (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id  BIGINT NOT NULL,
    attribute_code VARCHAR(50) NOT NULL,
    base_value    DECIMAL(18,4) NOT NULL COMMENT '1级初始值',
    UNIQUE KEY uk_char_attr (character_id, attribute_code)
) COMMENT '角色初始属性（1级白值）';

CREATE TABLE growth_curve (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL COMMENT '曲线名称',
    type        VARCHAR(20)  NOT NULL COMMENT 'LINEAR/EXP/POLY/PIECEWISE/FORMULA',
    params      JSON         NULL COMMENT '曲线参数，如 {"a":12.5} / 段落数组',
    formula_code VARCHAR(50) NULL COMMENT 'type=FORMULA 时绑定的公式编码',
    description VARCHAR(255) NOT NULL DEFAULT '',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '成长曲线';

CREATE TABLE character_growth (
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id   BIGINT NOT NULL,
    attribute_code VARCHAR(50) NOT NULL,
    curve_id       BIGINT NOT NULL,
    UNIQUE KEY uk_char_attr (character_id, attribute_code)
) COMMENT '角色属性-成长曲线绑定';

CREATE TABLE formula_def (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '公式编码',
    name        VARCHAR(100) NOT NULL COMMENT '公式名称',
    expression  VARCHAR(1000) NOT NULL COMMENT 'Aviator 表达式',
    variables   VARCHAR(500) NOT NULL DEFAULT '' COMMENT '变量说明，逗号分隔：lv,base,a',
    enabled     TINYINT NOT NULL DEFAULT 1,
    description VARCHAR(255) NOT NULL DEFAULT '',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '公式定义';

CREATE TABLE config_version (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    character_id  BIGINT NOT NULL,
    version_no    INT NOT NULL COMMENT '版本号，角色内递增',
    snapshot      JSON NOT NULL COMMENT '配置快照',
    operator      VARCHAR(50) NOT NULL DEFAULT '' COMMENT '操作人',
    remark        VARCHAR(255) NOT NULL DEFAULT '',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_char (character_id)
) COMMENT '角色配置版本';

CREATE INDEX idx_char_base_attr ON character_base_attribute(character_id);
CREATE INDEX idx_char_growth ON character_growth(character_id);
