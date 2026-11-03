USE game_config;

-- 初始数据：用户/角色/权限（admin 密码为 admin123 的 BCrypt 密文）
INSERT INTO sys_user (id, username, password, nickname) VALUES
 (1, 'admin', '$2a$10$4GlogLgUFXWxvW5E.dc1cOrxa6/2.eovgv.yLuyI5afIfeHRXmhDW', '管理员');
INSERT INTO sys_role (id, code, name) VALUES
 (1, 'ADMIN', '管理员'),
 (2, 'PLANNER', '策划'),
 (3, 'VIEWER', '只读');
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

INSERT INTO sys_permission (id, code, name) VALUES
 (1, 'attribute:view',   '属性查看'),
 (2, 'attribute:edit',   '属性编辑'),
 (3, 'character:view',   '角色查看'),
 (4, 'character:edit',   '角色编辑'),
 (5, 'curve:view',       '曲线查看'),
 (6, 'curve:edit',       '曲线编辑'),
 (7, 'formula:view',     '公式查看'),
 (8, 'formula:edit',     '公式编辑'),
 (9, 'sys:user:manage',  '用户管理');
-- ADMIN 拥有全部权限
INSERT INTO sys_role_permission VALUES
 (1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9);
-- PLANNER 可看可改业务
INSERT INTO sys_role_permission VALUES
 (2,1),(2,2),(2,3),(2,4),(2,5),(2,6),(2,7),(2,8),(2,9);
-- VIEWER 只读
INSERT INTO sys_role_permission VALUES
 (3,1),(3,3),(3,5),(3,7);

-- 常用属性字典
INSERT INTO attribute_def (code, name, data_type, sort, description) VALUES
 ('hp',        '生命值',   'NUMBER',  1, '基础生命'),
 ('atk',       '攻击力',   'NUMBER',  2, '基础攻击'),
 ('def',       '防御力',   'NUMBER',  3, '基础防御'),
 ('crit_rate', '暴击率',   'PERCENT', 4, '暴击概率%'),
 ('speed',     '移动速度', 'NUMBER',  5, '移速'),
 ('stamina',   '体力',     'NUMBER',  6, '影响持久作战与生存'),
 ('wisdom',    '智慧',     'NUMBER',  7, '影响法术强度与技能效果');

-- 公式示例（Aviator 表达式；变量：lv=等级 base=初始值 a/b=曲线参数）
INSERT INTO formula_def (code, name, expression, variables, description) VALUES
 ('linear_growth',  '线性成长',   'base + a * (lv - 1)',              'lv,base,a',      '每级固定增量 a'),
 ('exp_growth',     '指数成长',   'base * a ** (lv - 1)',             'lv,base,a',      '每级倍率 a'),
 ('poly_growth',    '幂次成长',   'base * (lv ** a)',                 'lv,base,a',      '等级的 a 次方'),
 ('crit_by_level',  '暴击成长',   'min(base + a * (lv - 1), 100)',    'lv,base,a',      '线性暴击，上限100');

-- 成长曲线示例
INSERT INTO growth_curve (name, type, params, formula_code, description) VALUES
 ('标准线性HP',    'LINEAR', '{"a": 120}', NULL,          '每级+120生命'),
 ('攻击指数成长',  'EXP',    '{"a": 1.06}', NULL,         '每级6%复利'),
 ('防御幂次成长',  'POLY',   '{"a": 1.5}', NULL,          '等级1.5次幂'),
 ('暴击线性上限',  'FORMULA', '{"a": 0.4}', 'crit_by_level', '绑定公式 crit_by_level, a=0.4'),
 ('体力线性成长',  'LINEAR', '{"a": 20}',  NULL,            '每级+20体力'),
 ('智慧指数成长',  'EXP',    '{"a": 1.07}', NULL,           '每级7%复利'),
 ('速度匀速成长',  'LINEAR', '{"a": 1.5}', NULL,            '每级+1.5速度');

-- 示例角色：剑士（1级白值 hp1000/atk80/def50/crit5 + 绑定曲线）
INSERT INTO game_character (id, code, name, profession, gender, weapon, rarity, description) VALUES
 (1, 'knight_01', '晨曦剑士', '战士', '男', '长剑', 4, '均衡型近战输出'),
 (2, 'mage_01',   '烈焰法师', '法师', '女', '焰纹法杖', 5, '操控烈焰的远程输出，智慧成长极高'),
 (3, 'archer_01', '鹰眼射手', '射手', '男', '苍鹰长弓', 4, '百步穿杨的物理输出，暴击与速度见长'),
 (4, 'support_01','圣歌辅助', '辅助', '女', '圣光竖琴', 3, '治疗与增益专家，体力智慧均衡发展');
INSERT INTO character_base_attribute (character_id, attribute_code, base_value) VALUES
 (1, 'hp', 1000), (1, 'atk', 80), (1, 'def', 50), (1, 'crit_rate', 5),
 (2, 'hp', 750), (2, 'atk', 110), (2, 'def', 30), (2, 'crit_rate', 5), (2, 'wisdom', 120), (2, 'stamina', 55),
 (3, 'hp', 850), (3, 'atk', 95), (3, 'def', 38), (3, 'crit_rate', 8), (3, 'speed', 105), (3, 'stamina', 80),
 (4, 'hp', 800), (4, 'atk', 60), (4, 'def', 45), (4, 'wisdom', 100), (4, 'stamina', 90);
INSERT INTO character_growth (character_id, attribute_code, curve_id) VALUES
 (1, 'hp', 1), (1, 'atk', 2), (1, 'def', 3), (1, 'crit_rate', 4),
 (2, 'hp', 1), (2, 'atk', 2), (2, 'def', 3), (2, 'crit_rate', 4), (2, 'wisdom', 6), (2, 'stamina', 5),
 (3, 'hp', 1), (3, 'atk', 2), (3, 'def', 3), (3, 'crit_rate', 4), (3, 'speed', 7), (3, 'stamina', 5),
 (4, 'hp', 1), (4, 'atk', 2), (4, 'def', 3), (4, 'wisdom', 6), (4, 'stamina', 5);
