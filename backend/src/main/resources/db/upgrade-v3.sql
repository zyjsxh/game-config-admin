-- ============================================
-- v3 升级脚本：职业体系丰富化
-- 1) 角色表增加 性别(gender)、武器(weapon)
-- 2) 新增属性：体力(stamina)、智慧(wisdom)
-- 3) 新增成长曲线：体力线性 / 智慧指数 / 速度匀速
-- 4) 新增三个示例角色：法师 / 射手 / 辅助（含完整配置）
-- ============================================
USE game_config;

ALTER TABLE game_character
    ADD COLUMN gender VARCHAR(10) NOT NULL DEFAULT '男' COMMENT '性别' AFTER profession,
    ADD COLUMN weapon VARCHAR(50) NOT NULL DEFAULT ''  COMMENT '武器'   AFTER gender;

-- 新属性（已存在则跳过名称更新）
INSERT INTO attribute_def (code, name, data_type, sort, description) VALUES
 ('stamina', '体力', 'NUMBER', 60, '影响持久作战与生存'),
 ('wisdom',  '智慧', 'NUMBER', 70, '影响法术强度与技能效果')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 新成长曲线（沿用已有 1~4 号曲线）
INSERT INTO growth_curve (name, type, params, description) VALUES
 ('体力线性成长', 'LINEAR', '{"a": 20}',   '每级+20体力'),
 ('智慧指数成长', 'EXP',    '{"a": 1.07}', '每级7%复利'),
 ('速度匀速成长', 'LINEAR', '{"a": 1.5}',  '每级+1.5速度');
-- 新曲线 id 预期为 5/6/7

-- 旧角色补全性别与武器
UPDATE game_character SET gender = '男', weapon = '长剑' WHERE code = 'knight_01';

-- 三个新示例角色
INSERT INTO game_character (code, name, profession, gender, weapon, rarity, description) VALUES
 ('mage_01',    '烈焰法师', '法师', '女', '焰纹法杖', 5, '操控烈焰的远程输出，智慧成长极高'),
 ('archer_01',  '鹰眼射手', '射手', '男', '苍鹰长弓', 4, '百步穿杨的物理输出，暴击与速度见长'),
 ('support_01', '圣歌辅助', '辅助', '女', '圣光竖琴', 3, '治疗与增益专家，体力智慧均衡发展');

-- 1级白值
INSERT INTO character_base_attribute (character_id, attribute_code, base_value)
SELECT c.id, t.attr, t.val FROM game_character c
JOIN (
  SELECT 'mage_01' code, 'hp' attr, 750  val UNION ALL
  SELECT 'mage_01', 'atk',  110 UNION ALL
  SELECT 'mage_01', 'def',  30  UNION ALL
  SELECT 'mage_01', 'crit_rate', 5 UNION ALL
  SELECT 'mage_01', 'wisdom', 120 UNION ALL
  SELECT 'mage_01', 'stamina', 55 UNION ALL
  SELECT 'archer_01', 'hp',  850 UNION ALL
  SELECT 'archer_01', 'atk', 95  UNION ALL
  SELECT 'archer_01', 'def', 38  UNION ALL
  SELECT 'archer_01', 'crit_rate', 8 UNION ALL
  SELECT 'archer_01', 'speed', 105 UNION ALL
  SELECT 'archer_01', 'stamina', 80 UNION ALL
  SELECT 'support_01', 'hp',  800 UNION ALL
  SELECT 'support_01', 'atk', 60  UNION ALL
  SELECT 'support_01', 'def', 45  UNION ALL
  SELECT 'support_01', 'wisdom', 100 UNION ALL
  SELECT 'support_01', 'stamina', 90
) t ON t.code = c.code;

-- 成长绑定（曲线：1线性HP 2指数攻击 3幂次防御 4公式暴击 5体力 6智慧 7速度）
INSERT INTO character_growth (character_id, attribute_code, curve_id)
SELECT c.id, g.attr, g.curve FROM game_character c
JOIN (
  SELECT 'mage_01' code, 'hp' attr, 1 curve UNION ALL
  SELECT 'mage_01', 'atk',  2 UNION ALL
  SELECT 'mage_01', 'def',  3 UNION ALL
  SELECT 'mage_01', 'crit_rate', 4 UNION ALL
  SELECT 'mage_01', 'wisdom', 6 UNION ALL
  SELECT 'mage_01', 'stamina', 5 UNION ALL
  SELECT 'archer_01', 'hp',  1 UNION ALL
  SELECT 'archer_01', 'atk', 2 UNION ALL
  SELECT 'archer_01', 'def', 3 UNION ALL
  SELECT 'archer_01', 'crit_rate', 4 UNION ALL
  SELECT 'archer_01', 'speed', 7 UNION ALL
  SELECT 'archer_01', 'stamina', 5 UNION ALL
  SELECT 'support_01', 'hp',  1 UNION ALL
  SELECT 'support_01', 'atk', 2 UNION ALL
  SELECT 'support_01', 'def', 3 UNION ALL
  SELECT 'support_01', 'wisdom', 6 UNION ALL
  SELECT 'support_01', 'stamina', 5
) g ON g.code = c.code;
