# 游戏角色数值与成长配置后台（Game Config Admin）

一个面向游戏策划的 **角色数值与成长配置后台系统**：用可视化管理界面配置「角色 / 属性 / 成长曲线 / 数值公式」，实时预览每个等级的最终数值，并支持配置版本回滚、导出 JSON 给游戏客户端加载。

> 课程项目 · Java EE 企业级开发实践
> 技术栈：Spring Boot 3.4 + Java 21 + MySQL 8 + MyBatis-Plus + JWT + Aviator 表达式引擎 + Vue3 + Element Plus + ECharts（前后端分离）

---

## 一、功能概览

| 模块 | 功能说明 |
|---|---|
| 🔐 登录与权限（RBAC） | JWT 登录鉴权；用户-角色-权限五表结构；接口级权限校验（无权限返回 403）；admin 账号保护 |
| 🏠 仪表盘 | 统计数据卡片（角色/属性/曲线/公式数量）、最近配置变更动态、成长趋势预览图 |
| ⚔️ 角色管理 | 角色增删改查；**职业**（战士/法师/射手/辅助/刺客/坦克，可自定义）、**性别**、**武器**、稀有度；每个职业配 SVG 手绘头像 |
| 📊 属性字典 | hp/atk/def/crit_rate/speed/stamina/wisdom 等属性的定义（类型、上下限、排序） |
| 📈 成长曲线 | 5 种曲线类型：线性 / 指数 / 幂次 / 分段 / 自定义公式；参数化编辑 + 采样预览图 |
| 🧮 公式管理 | Aviator 表达式 CRUD，保存时语法校验，支持在线试算 |
| 🎯 数值预览 | 按角色 + 等级范围计算每级数值，多属性折线图 + 明细表 |
| ⚖️ 角色对比 | 任选两个角色叠加对比成长曲线（实线 vs 虚线） |
| 🕘 配置版本管理 | 每次保存自动生成版本快照（含操作人/时间），支持一键回滚到任意历史版本 |
| 📦 配置导出 | 单角色 / 全角色导出 JSON（含曲线定义与 1~100 级预计算数值表），供游戏端加载 |
| 👥 用户管理 | 用户增删改、分配角色、启用禁用、重置密码 |

---

## 二、系统架构

```
┌──────────────────────────────────────────────────────────┐
│  前端 Vue3 + Element Plus + ECharts（localhost:5173）       │
│  登录 / 仪表盘 / 角色 / 属性 / 曲线 / 公式 / 用户管理          │
└─────────────────────────┬────────────────────────────────┘
                          │ RESTful API（JSON + JWT Bearer）
┌─────────────────────────▼────────────────────────────────┐
│  后端 Spring Boot 3（localhost:8080）                      │
│                                                          │
│  Controller 层    统一返回 Result<T>、参数校验、权限注解       │
│  ──────────────────────────────────────────────────────  │
│  Service 层       业务逻辑 + 事务                            │
│   ├─ auth        认证授权：JWT 登录、RBAC 鉴权、用户管理        │
│   ├─ game        领域：角色 / 属性 / 成长曲线 / 公式 / 版本      │
│   └─ calc        数值计算：Aviator 公式引擎、等级序列求值        │
│  ──────────────────────────────────────────────────────  │
│  Mapper 层        MyBatis-Plus（BaseMapper + 条件构造器）      │
│  ──────────────────────────────────────────────────────  │
│  基础设施          JWT 工具 / BCrypt / 全局异常 / CORS          │
└─────────────────────────┬────────────────────────────────┘
                          │ JDBC
                   ┌──────▼──────┐
                   │   MySQL 8   │
                   └─────────────┘
```

**分层约定**

```
com.gameconfig
├── common      Result / PageResult / BusinessException / GlobalExceptionHandler
├── config      WebConfig(CORS) / MybatisPlusConfig / JwtInterceptor
└── module
    ├── auth    entity / mapper / dto / service / controller / util
    └── game    entity / mapper / dto / service / controller
```

---

## 三、核心数值模型

核心思想：**角色 × 属性 × 成长曲线 = 每个等级的最终数值**

```
attribute_def（属性字典）              game_character（游戏角色）
 hp / atk / def / wisdom ...           战士 / 法师 / 射手 / 辅助 ...
        │                                     │
        ├── character_base_attribute ─────────┤  1 级白值（每个角色每属性一条）
        │                                     │
        └── character_growth ─────────────────┘  成长绑定（每属性绑定一条曲线）
                     │
                     ▼
             growth_curve（成长曲线）── formula_code ──▶ formula_def（公式）
```

**五种曲线类型与算法**

| 类型 | 表达式 | 参数示例 |
|---|---|---|
| `LINEAR` 线性 | `v = base + a × (lv - 1)` | `{"a": 120}` 每级 +120 |
| `EXP` 指数 | `v = base × a^(lv-1)` | `{"a": 1.06}` 每级 6% 复利 |
| `POLY` 幂次 | `v = base × lv^a` | `{"a": 1.5}` 等级 1.5 次幂 |
| `PIECEWISE` 分段 | 按段累加：`{"segments":[{"maxLv":10,"a":5},{"maxLv":50,"a":3}]}` | 前期快、后期慢 |
| `FORMULA` 公式 | 直接执行绑定的 Aviator 表达式 | `min(base + a*(lv-1), 100)` |

**计算流程（CalcService）**：给定角色与等级范围 → 查 1 级白值 → 逐属性取绑定曲线 → 逐级代入求值（公式引擎缓存编译结果）→ 返回 `[{level, hp, atk, ...}]` → 前端 ECharts 绘图。

**公式引擎（Aviator）**：变量 `lv`（等级）、`base`（1 级白值）以及曲线 `params` 中的所有键（如 `a`），支持 `min/max/pow` 等内置函数；保存公式时先编译校验，非法表达式直接拒绝入库。

---

## 四、数据库设计

共 **12 张表**，分两类：

**系统权限表（RBAC 五表）**

| 表 | 说明 |
|---|---|
| `sys_user` | 用户（BCrypt 密码） |
| `sys_role` | 角色：ADMIN / PLANNER / VIEWER |
| `sys_permission` | 权限码：`character:edit`、`sys:user:manage` 等 |
| `sys_user_role` | 用户-角色关联 |
| `sys_role_permission` | 角色-权限关联 |

**业务表（七张）**

| 表 | 说明 |
|---|---|
| `game_character` | 角色：编码、名称、职业、性别、武器、稀有度 |
| `attribute_def` | 属性字典：编码、名称、数据类型、上下限 |
| `character_base_attribute` | 角色 1 级白值 |
| `growth_curve` | 成长曲线：类型、参数 JSON、绑定公式编码 |
| `character_growth` | 角色属性 ↔ 曲线绑定 |
| `formula_def` | 公式：Aviator 表达式、变量说明 |
| `config_version` | 配置版本快照（JSON + 版本号 + 操作人） |

建表脚本：[`backend/src/main/resources/db/schema.sql`](backend/src/main/resources/db/schema.sql)
初始化数据：[`db/data.sql`](backend/src/main/resources/db/data.sql)（含 admin 账号、7 个属性、4 条公式、7 条曲线、4 个示例角色）
增量升级脚本：`db/upgrade-v2.sql`（版本管理 + 用户管理）、`db/upgrade-v3.sql`（职业/性别/武器 + 体力智慧）

---

## 五、接口总览

| 模块 | 方法与路径 | 说明 |
|---|---|---|
| 认证 | `POST /api/auth/login` | 登录，返回 JWT |
| 认证 | `GET /api/auth/me` | 当前用户 + 权限码 |
| 仪表盘 | `GET /api/dashboard/stats` | 统计数量、最近版本动态、趋势数据 |
| 属性 | `GET/POST /api/attributes` · `GET/PUT/DELETE /api/attributes/{id}` | 属性字典 CRUD |
| 角色 | `GET/POST /api/characters` · `GET/PUT/DELETE /api/characters/{id}` | 角色 CRUD（含职业/性别/武器） |
| 角色 | `GET /api/characters/{id}/config` | 聚合详情：白值 + 成长绑定 |
| 角色 | `PUT /api/characters/{id}/config` | 保存配置（自动生成版本快照） |
| 角色 | `GET /api/characters/{id}/versions` | 版本历史列表 |
| 角色 | `POST /api/characters/{id}/rollback/{versionId}` | 回滚到指定版本（回滚也留痕） |
| 角色 | `GET /api/characters/{id}/export?maxLevel=100` | 导出单角色 JSON |
| 角色 | `GET /api/characters/export-all?maxLevel=100` | 批量导出全部角色 |
| 曲线 | `GET/POST /api/curves` · `GET/PUT/DELETE /api/curves/{id}` | 曲线 CRUD |
| 曲线 | `GET /api/curves/{id}/sample?base=&minLevel=&maxLevel=` | 曲线采样（画预览图） |
| 公式 | `GET/POST /api/formulas` · `GET/PUT/DELETE /api/formulas/{id}` | 公式 CRUD |
| 公式 | `POST /api/formulas/test` | 表达式试算 |
| 计算 | `POST /api/calc/preview` | 按角色 + 等级范围输出每级数值 |
| 用户 | `GET/POST /api/sys/users` · `GET /api/sys/roles` | 用户列表 / 新增 / 角色列表 |
| 用户 | `PUT /api/sys/users/{id}/password` · `PUT /api/sys/users/{id}/status/{status}` | 重置密码 / 启停用 |

统一响应格式：`{"code":0,"message":"success","data":...}`；未登录返回 401，无权限返回 403。

---

## 六、目录结构

```
game-config-admin/
├── README.md
├── docs/
│   └── 设计说明.md              # 详细设计：ER 关系、算法、鉴权、版本机制
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/gameconfig/
│       │   ├── GameConfigApplication.java
│       │   ├── common/          # 统一返回、异常、分页
│       │   ├── config/          # CORS、MyBatis-Plus、JWT 拦截器
│       │   └── module/
│       │       ├── auth/        # 登录、RBAC、用户管理
│       │       └── game/        # 角色、属性、曲线、公式、计算、版本、导出
│       └── resources/
│           ├── application.yml
│           └── db/              # schema.sql / data.sql / upgrade-v2.sql / upgrade-v3.sql
└── frontend/
    ├── package.json
    ├── vite.config.js           # /api 代理到 8080
    └── src/
        ├── main.js / App.vue / router.js / api.js
        ├── components/ClassIcon.vue   # 职业 SVG 头像
        └── views/                   # Login / Layout / Dashboard / Characters /
                                     # Attributes / Curves / Formulas / Users
```

---

## 七、快速开始

**环境要求**：JDK 21、Maven 3.9+、MySQL 8、Node 18+

```bash
# 1. 建库并导入初始数据（MySQL 客户端建议指定 utf8mb4，避免中文乱码）
mysql -uroot -p --default-character-set=utf8mb4 < backend/src/main/resources/db/schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < backend/src/main/resources/db/data.sql

# 2. 修改数据库连接（backend/src/main/resources/application.yml）
#    username / password 改成你自己的

# 3. 启动后端（默认 8080）
cd backend
mvn spring-boot:run

# 4. 启动前端（另开一个终端）
cd frontend
npm install
npm run dev
```

浏览器访问 **http://localhost:5173**，默认账号 **admin / admin123**（管理员）。

> 已有旧库升级：依次执行 `db/upgrade-v2.sql`、`db/upgrade-v3.sql` 即可，无需重建。

**打包部署**

```bash
cd backend && mvn clean package -DskipTests     # 产出 target/*.jar，java -jar 运行
cd frontend && npm run build                    # 产出 dist/，交给 Nginx 托管
```

---

## 八、设计要点与可扩展方向

- **配置与数值解耦**：曲线/公式都是数据，新增一种成长方式不需要改代码，策划可自助配置。
- **公式能力可扩展**：Aviator 支持自定义函数注册，可加 `clamp()`、`lerp()` 等游戏常用函数。
- **变更可追溯**：版本快照让误改可一键回滚；快照里存完整配置 JSON，便于审计。
- **导出即对接**：JSON 同时提供「曲线定义（自算）」与「预计算表（直查）」两种消费方式。
- **可继续扩展**：装备/技能配置、属性间派生公式（如暴击伤害 = 攻击 × 系数）、多环境（测试服/正式服）配置集、Excel 批量导入导出、操作审计日志。
