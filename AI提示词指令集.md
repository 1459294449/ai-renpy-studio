# AI Ren'Py Studio 提示词指令集

> 本文档记录本项目中对 AI 编程助手输入过的关键提示词，**按功能模块组织**，方便按需查阅与复现。  
> 目标：让其他人使用相同指令，也能复现首页视觉、主题换肤、用户管理、立绘抠图、Ren'Py 在线运行等效果。

## 模块导航

| 模块 | 主要内容 | 跳转 |
|---|---|---|
| **系统总览与实现指南** | 技术栈、启动流程、架构数据流、API 约定、数据模型、AI 协作 | [#系统总览与实现指南](#系统总览与实现指南) |
| **首页 / 落地页** | VN 演示播放器、标题视觉、3D 艺术画廊、产品文案 | [#首页--落地页](#首页--落地页) |
| **主题系统** | 新增主题、全站换肤、首屏 Hero 可见性 | [#主题系统](#主题系统) |
| **用户与权限** | 管理员用户管理（CRUD + 路由守卫） | [#用户与权限](#用户与权限) |
| **项目管理** | 项目名 / 简介 数据库补录 | [#项目管理](#项目管理) |
| **资源与立绘** | 人物立绘抠图、磁盘文件补登记 | [#资源与立绘](#资源与立绘) |
| **Ren'Py 在线运行 / 导出** | 占位水印、立绘尺寸、背景缩放 | [#renpy-在线运行--导出](#renpy-在线运行--导出) |
| **数据库与运维** | Docker MySQL 启停、数据卷恢复、维护 SQL | [#数据库与运维](#数据库与运维) |
| **交互与排查原则** | 验证优先、三类操作、模糊需求微调 | [#交互与排查原则](#交互与排查原则) |

> **阅读 / 复用约定**
> - 每条记录采用精简结构：**要点（背景 + 期望）→ 可复用提示词 → 注意事项**。
> - 提示词中的 `<...>` 为需按自己环境替换的占位符（项目 id、路径、容器名等）。
> - 操作类型标注：**改数据**（数据库/磁盘，免重启）、**改前端**（Vue，热更新）、**改后端**（Java，需编译重启）。

---
---

# 系统总览与实现指南

> 这部分是「照着能重建整个系统」的实现手册：技术栈、启动流程、前后端 + AI 协作的数据流、接口约定、数据模型。其余各功能板块则是具体的复现提示词。

## 系统定位与技术栈

AI Ren'Py Studio 是面向视觉小说创作者的 Web 工具：在网页里整合**角色、场景、剧情节点与分支选择**，借助 AI 生成立绘 / 表情 / 配音 / 文案，实时预览，并一键导出 / 在线运行 Ren'Py 作品。

| 层 | 技术 | 说明 |
|---|---|---|
| 前端 | Vue 3 + Vite + TypeScript | 组合式 API；Pinia 状态；Vue Router |
| UI | Element Plus + 自定义 CSS 变量主题 | 表格/表单/对话框；多主题换肤 |
| 可视化 | Three.js | 首页 3D 画廊；节点流编辑器 |
| 后端 | Spring Boot 3 + Spring Data JPA | REST API，端口 `8081` |
| 数据库 | MySQL 8（Docker） | 库 `ai_renpy_studio`，`ddl-auto=update` 自动建表 |
| 鉴权 | JWT | 过滤器解析 token，注入 `userId / role` 到 request |
| AI / 外部 | DashScope（文/图）、MiniMax（音乐）、rembg 抠图微服务、Ren'Py SDK | 见「数据模型与实体关系」下方的 AI 协作说明 |

## 目录结构

```text
ai-renpy-studio/
├─ src/main/java/cn/edu/cuc/airenpy/
│  ├─ controller/   # REST 入口（11 个 *Controller）
│  ├─ service/      # 业务逻辑（接口 + impl）
│  ├─ repository/   # Spring Data JPA 仓库
│  ├─ entity/       # JPA 实体（表结构来源）
│  └─ config/       # JWT 过滤器、抠图微服务启动器等
├─ src/main/resources/application.yaml  # 数据库 / 端口 / AI 服务配置
├─ frontend/src/
│  ├─ api/          # axios 封装（index.ts + 各 *Api.ts）
│  ├─ stores/       # Pinia（themeStore 等）
│  ├─ router/       # 路由 + 权限守卫
│  ├─ layouts/      # MainLayout 主框架
│  ├─ views/        # 页面级组件
│  └─ components/    # 复用组件（HomeVnDemo / NodeFlowEditor / VnPlayer ...）
├─ services/matting/ # Python rembg 抠图微服务
└─ data/            # uploads（素材）/ renpy-builds / renpy-web-output
```

## 端到端启动流程

```text
1. 启动 MySQL（Docker，挂数据卷）→ 见「数据库与运维 · Docker MySQL 启动与数据卷恢复」
2. 配置 application.yaml / .env：数据库账号、DASHSCOPE_API_KEY、MINIMAX_API_KEY、RENPY_SDK_PATH
3. 启动后端 Spring Boot（端口 8081）；首次启动 JPA 自动建表，抠图微服务可随后端自动拉起
4. 启动前端（frontend 目录）：开发态 Vite dev server，/api 代理到 8081
5. 浏览器访问首页 → 注册/登录 → 进工作台创建项目 → 编辑剧情/角色 → 预览 → 在线运行/导出
```

## 架构与数据流

```text
[Vue 页面/组件]
   │  调用 api/*Api.ts
   ▼
[axios 实例 index.ts]  baseURL=/api，自动加 Authorization: Bearer <token>
   │  Vite/反向代理
   ▼
[Spring Boot :8081]
   │  JWT 过滤器：解析 token → 注入 userId/role 到 HttpServletRequest
   ▼
[Controller] 校验权限(checkProjectOwnership / checkAdmin) → [Service] → [Repository(JPA)]
   │                                                          │
   │                                                          ▼
   │                                                      [MySQL]
   ▼
[外部 AI/工具]  DashScope(文案/立绘/表情表) · MiniMax(音乐) · rembg(抠图) · Ren'Py SDK(在线运行/导出)
   └─ 产物落盘 data/uploads/... 并在 assets 表登记 → 前端/预览/导出再消费
```

**协作要点**

- **权限两道关**：前端路由守卫（体验）+ 后端 `checkProjectOwnership`（`admin.id == project.ownerId`）/ `checkAdmin`（安全边界）。
- **公共只读**：管理员示例项目（首页 Demo / 画廊）通过 `isPublicAdminDemoProject` 与 `/assets/gallery` 免登录可读。
- **AI 产物两步走**：先生成文件写盘，再在 `assets` 表登记记录；两步要尽量同事务，否则会出现「文件在、记录丢」（见「资源与立绘 · 立绘磁盘文件补登记」）。

## 接口调用约定

- **统一实例**：`frontend/src/api/index.ts` 创建 axios（`baseURL=/api`，timeout 90s）；每个领域一个 `*Api.ts` 做类型化封装，页面只调封装、不直接写 URL。
- **鉴权**：请求拦截器自动从 `localStorage.token` 注入 `Authorization: Bearer <token>`；登录后把 `user`（含 `role`）也存 `localStorage`。
- **401 处理**：响应拦截器遇 401 清除 `token/user`；非公共页面（非 `/`、`/login`、`/register`）且非公共接口（非 `/assets/gallery`）才跳转 `/login`。
- **路由前缀**：多数控制器挂 `/api`，资源型用 `/api/<资源>/...`；嵌套资源用路径参数，如 `/api/projects/{projectId}/gui-config`、`/api/choices/project/{projectId}`。
- **AI 触发接口**多为 `POST .../generate-*`：如 `/api/characters/{id}/generate-sprite`、`/generate-voice`、`/generate-expression-sheet`、`/split-expression-sheet`。

## 数据模型与实体关系

> 无 `.sql` 文件，**表结构由 `entity/*.java` 经 JPA 自动生成**（`ddl-auto=update`）。关联以**外键字段**（非 JPA 关系映射）维系。

```text
User(1) ──ownerId──< Project(1) ──projectId──< Node ──(内嵌)── ContentBlock(scene/show/hide/music/say/narration)
                         │                         ▲
                         ├──projectId──< Choice ──sourceNodeId / targetNodeId──┘（节点间分支）
                         ├──projectId──< Character（角色：含立绘/表情/配音 key）
                         ├──projectId──< Asset（素材：assetType=characterSprite/background/...，file_path 以 /uploads/ 开头）
                         ├──projectId──< StoryBible（世界观设定）
                         └──projectId──< GuiConfig（导出 GUI 配置）
```

| 表 | 关键字段 | 说明 |
|---|---|---|
| `users` | role(ADMIN/CUSTOMER)、status、password | 鉴权与用户管理 |
| `projects` | name、description、ownerId、status、artStyle、narrativeStyle | 项目主体 |
| `nodes` + `node_blocks` | nodeType(start/normal/ending)、blocks(有序) | 剧情节点 + 内容块 |
| `choices` | sourceNodeId、targetNodeId、label | 分支跳转 |
| `characters` / `assets` | key、assetType、file_path | 角色与素材，供预览/导出引用 |

## 前端实现方式与约定

- **页面 vs 组件**：`views/` 放路由级页面（如 `ProjectEditorView`、`AssetLibraryView`、`UserManagementView`），`components/` 放复用件（`HomeVnDemo` 播放器、`NodeFlowEditor` 节点流、`VnPlayer` 预览）。
- **状态**：Pinia 管全局态（如 `themeStore` 主题循环 + 持久化）；局部态用组合式 `ref/reactive`。
- **换肤**：全站颜色走 CSS 变量，`.theme-xxx` 覆盖，新增主题≈再写一组变量（见「主题系统」）。
- **Three.js 卫生**：`onBeforeUnmount` 释放 geometry/texture/renderer；`setPixelRatio(min(dpr,2))`；只接 pointer 事件、不拦截 wheel（见「首页 / 落地页 · 3D 艺术画廊」）。
- **资源清理**：含定时器/音频的组件（如播放器）卸载时统一清理（见「首页 / 落地页 · VN 演示播放器」）。

---
---

# 首页 / 落地页

> 首页第一屏由 `HomeView.vue`（落地页骨架 + 3D 画廊）和 `HomeVnDemo.vue`（全屏 VN 演示播放器）组成。

## VN 演示播放器

**要点**：首屏 Hero 是一个全屏自动播放的「视觉小说演示」，用一段微型剧情直观展示产品能力。**改前端**。

**可复用提示词**

```text
请在首页（HomeVnDemo.vue）实现一个全屏的「视觉小说演示播放器」作为首屏 Hero，自动播放一段微型剧情来展示产品效果：

- 舞台：全屏分层背景（几种渐变场景可切换）+ 暗角 + 光晕；左侧角色立绘（带投影），底部对话框，标题简介浮于上方。
- 对话：打字机逐字显示台词，带说话人名（无名显示「旁白」）和「开始创作」按钮；整句播完稍作停顿再自动进下一句。
- 立绘：说话时轻微上浮 + 柔光，随场景切换更新。
- 自动演出：脚本（旁白/对话/分支）自动逐条播放，分支自动高亮并选一个继续；点击可跳过打字/手动推进，点击后暂停一会儿再恢复自动播放。
- 数据：优先加载示例项目的真实节点/立绘/背景，没有就回退到内置脚本。
- 音乐：右上角开关，进入时背景音乐音量轻轻渐入（别太大声），处理浏览器自动播放被拦截的情况。
```

**注意事项**

- 节奏 / 音量是靠感觉调的，代码里有精确值（打字约 10ms、整句停顿约 575ms、点击后暂停 3.5s、音量上限 0.72），写提示词时用「逐字」「稍作停顿」「别太大声」描述即可，再凭感觉微调。
- 组件卸载时必须清理打字 / 自动 / 音乐等所有定时器与音频，避免泄漏。

## 标题视觉（提亮 → 去塑料 → 动态 → 主题化 → 动漫化）

**要点**：首页大标题经过多轮微调，从「偏灰偏暗」逐步调成「主题化的动漫 Logo」。**改前端**。典型的「一句模糊需求 → 逐步微调」过程，**不建议一次性写全**。

**可复用提示词（按顺序逐条输入）**

```text
1. 当前首页标题颜色偏暗、偏灰，不够醒目。请改成更亮的奶油白到香槟金渐变，降低黑色阴影强度，避免灰色遮罩或脏边。
2. 标题有明显塑料感（高光太强、扫光太硬）。请移除强白色扫光层，改成柔和哑光奶油金 / 香槟金质感。
3. 请给标题加一个低调的动态效果（暖光呼吸 + 渐变缓慢流动），不要强扫光、不要白色遮罩。
4. 标题配色和背景混在一起、有点灰黄。请调成更干净的月光奶白 + 淡金下缘，并同步调整呼吸动画的阴影/光晕颜色。
5. 请让标题颜色跟随主题变化：新增标题专用 CSS 变量（渐变顶/中/底、阴影、光晕），各主题分别给协调配色，动画也用这些变量。
6. 请把标题做得更动漫化、更像视觉小说 Logo：加细描边、柔和外发光、多层轻阴影和轻微漂浮动画，不要强扫光、不要塑料感，描边/光晕继续跟随主题。
```

**注意事项**

- 推荐标题变量：`--vn-title-top / --vn-title-mid / --vn-title-bottom / --vn-title-shadow / --vn-title-glow / --vn-title-stroke`。
- 每轮改完最好配截图，用主观词（不够亮 / 有塑料感 / 有脏边 / 配色奇怪 / 不够动漫）描述，AI 才好判断该调渐变 / 阴影 / 描边 / 光晕 / 动画哪一项。

## 3D 艺术画廊（螺旋卡片 + 人物抠图）

**要点**：用 Three.js 把项目素材做成沿螺旋路径环绕、自动旋转的 3D 卡片墙；角色立绘需透明显示。**改前端**（抠图涉及后端）。

**可复用提示词（精确版）**

```text
为首页设计一个 3D 艺术画廊，用 Three.js 实现：

【整体效果】把项目里的角色立绘和背景图做成一组卡片，沿螺旋路径环绕排列；卡片自动缓慢旋转 + 沿路径向上流动。角色立绘背景透明（PNG 抠图），背景图正常显示。
【3D 场景】透视相机 FOV 42、位置 (0,0.4,8)、小屏拉远到 9.5；透明背景融入页面；环境光 + 偏蓝方向光 (0x9cc7ff) 补光；卡片用轻微弯曲的曲面几何体（PlaneGeometry 顶点偏移）+ MeshStandardMaterial（roughness 0.62）。
【路径布局】螺旋：半径 3.15、垂直间隔 0.58、角度步进 0.34π；卡片绕 Y 轴对齐切线、整体微微前倾；不足 9 张自动循环补满。
【交互】鼠标拖拽旋转 / 上下滑动切换；拖拽后暂停自动旋转约 1.6s 再恢复；不拦截滚轮以保证页面正常滚动；容器自适应（ResizeObserver）。
【数据】从后端 /assets/gallery 拉取，每个角色只取一张默认立绘（_normal）保证人物多样性。
```

**可复用提示词（真实模糊版，一句起手实现大半）**

```text
首页太空了，帮我用 Three.js 加一个炫一点的 3D 艺术画廊：把项目里的角色立绘和背景图做成卡片，绕一圈自动旋转着展示，角色要抠掉白底透明显示、背景图正常就行。鼠标能拖着转，但滚轮别卡住页面、还要能正常往下翻。每个角色只出一张，多展示几个不同的人。
```

**抠图专项提示词**

```text
首页画廊里的人物立绘是整张图显示、白底没去掉。请只对 assetType 为 characterSprite 的资源做抠图：优先用后端 rembg 服务输出透明 PNG，前端材质设 transparent + alphaTest；背景图不要处理。
```

**注意事项**

- 可调参数：转速 `galleryPath.speed / rotationSpeed`；卡片大小 `createCurvedCardGeometry(2.18,1.28,...)`；螺旋松紧 `radius / yStep`；弯曲度末位 `curve(-0.12)`。
- **滚轮冲突**是最易被吐槽的点：只接 `pointer` 事件做拖拽，**不要 preventDefault wheel**，并加 `touch-action: pan-y` 放行移动端竖滑。
- Three.js 组件务必在 `onBeforeUnmount` 释放 geometry / texture / renderer；`setPixelRatio(min(dpr,2))` 防高分屏过载。

## 产品文案 / 项目简介展示

**要点**：首页简介文案直接写在 `HomeVnDemo.vue` 的 `.vn-title-layer` 里；项目卡片简介则来自数据库（见「项目管理」）。**改前端**。

**可复用提示词**

```text
把首页 HomeVnDemo.vue 标题下的产品简介段落改成下面这段：<新文案>。只改文案，不动结构与样式。
```

**注意事项**

- 项目卡片的简介 / 名称属于**数据**，不要在前端硬编码兜底，缺失时显示「暂无简介」即可（详见「项目管理」）。

---
---

# 主题系统

> 主题状态集中在 `frontend/src/stores/themeStore.ts`（`ThemeType` 联合类型 + 循环数组 + `toggleTheme()`，持久化到 `localStorage`）；换肤靠 **CSS 变量**：根容器定义默认变量，`.theme-xxx { --xxx: ... }` 按主题覆盖。现有循环：**暗黑 → 复古 → 酒红 → 简约白**。

## 新增主题与全站换肤

**要点**：在已有三套主题上新增第四套「简约白（樱花）」，并全站适配。**改前端（多文件）**。

**可复用提示词**

```text
项目已有暗黑/复古/酒红三套主题，状态在 stores/themeStore.ts（ThemeType 联合类型 + 循环数组 + toggleTheme），换肤靠 CSS 变量（根容器默认变量 + .theme-xxx 覆盖）。
请新增第四套 sakura「简约白」（白底 #fff5f8 + 樱花粉 #ec407a/#f48fb1 + 动漫感），接入循环顺序 暗黑→复古→酒红→简约白，并适配：
1) themeStore.ts：ThemeType 加 'sakura'，循环数组追加 'sakura'；
2) App.vue（全局非 scoped）：补 .theme-sakura 下 Element Plus 组件（卡片/表单/表格/对话框/按钮/标签页）的浅色覆盖；
3) MainLayout.vue：侧栏/顶栏/按钮浅色样式 + 切换按钮新增樱花图标 + 提示文案 map 补一项；
4) HomeView.vue：补整组 .theme-sakura CSS 变量 + 各区块覆盖 + 切换图标；
5) LoginView/RegisterView：改用变量并修复浅色下输入框占位符不可见；
6) HomeVnDemo.vue：补 .theme-sakura .home-vn-demo 的 --vn-* 变量。
注意：凡是用主题做对象索引（如提示文案 map）的地方，把对象声明为 Record<string,string>，避免 TS 报"不能用 ThemeType 索引"。
```

**注意事项**

- 新增主题的标准顺序：**数据源（store）→ 全局组件（UI 库覆盖）→ 各页面（变量 + 区块）→ 特殊组件（自定义变量）**；颜色全走变量后，新增一套主题 ≈ 再写一组变量。
- 从深色扩展浅色时，**写死的白色**（白字 / 白描边 / 白底渐变文字 / 半透明白遮罩）在浅底会"消失"，需在新主题 class 下逐一覆盖；占位符也要单独检查对比度。

## 首屏 Hero 浅色可见性修复

**要点**：切到简约白后首页第一屏几乎没变化——因为 `HomeVnDemo` 背景在所有主题下写死深色。**改前端**。

**可复用提示词**

```text
切到「简约白」后首页第一屏（占满视口的 HomeVnDemo）几乎没变化，因为其背景（.home-vn-demo 底色、scene-room/library/nodes 渐变）在所有主题下写死深色，之前只改了对话框/标题变量。请为 .theme-sakura 下的 HomeVnDemo 增加浅色 Hero 覆盖：
1) .home-vn-demo 与 scene-* 渐变改粉白；
2) vn-vignette 改粉白光晕（它叠在背景图之上，能让真实背景图也罩上浅色氛围）；
3) vn-light 提亮；
4) 简介段落文字改深玫瑰色，避免浅底看不清。
另外提醒：主题循环是 暗黑→复古→酒红→简约白，需点到第 3 次才到简约白。
```

**注意事项**

- 「切换没生效」分两类：**循环顺序**问题（看 `themeStore` 数组）vs 某区域**颜色写死**（搜该区块是否用了 `var(...)`）。
- 真实图片 / 第三方内容无法换色时，可用其**上层遮罩/光晕层**（如 `vn-vignette`）叠加主题色氛围，低成本达到协调。

---
---

# 用户与权限

> 系统已有 JWT 登录鉴权：后端过滤器把 `userId / role` 注入 `HttpServletRequest` 属性；前端登录后把 `user`（含 `role`）存 `localStorage`。

## 管理员用户管理（CRUD + 路由守卫）

**要点**：新增仅管理员可用的用户管理后台，前后端全套。**改后端 + 改前端**。

**可复用提示词**

```text
项目已有 JWT 鉴权（后端把 userId/role 注入 request 属性，前端登录后把 user(含 role) 存 localStorage）。
请新增「管理员用户管理」：
后端 UserController 映射 /api/users，提供 列表/详情/新建/修改/删除：
  - 每个接口先校验 request 属性里的 role 是否为 ADMIN，否则 403；
  - 新建要求 username/password 非空且 username 唯一；
  - 修改为部分更新，username 改动再校验唯一，password 仅非空时更新；
  - 删除禁止删当前登录用户（对比 request 的 userId）；
  - 输出统一用 toPayload 脱敏隐藏 password，role/status 用枚举解析、非法给默认。
前端新建 userApi.ts（类型化封装 5 接口）与 UserManagementView.vue（表格 + 关键字搜索 + 角色/状态筛选 + 新建/编辑对话框「密码留空则不修改」+ 删除二次确认）。
路由 /users 加 meta.requiresAdmin，守卫读 localStorage 的 user.role，非 ADMIN 重定向 /projects。
```

**注意事项**

- **权限来源**必须取自后端 JWT 注入的 request 属性，**绝不信任请求体里的 role**（否则可越权提权）。
- 列表/详情统一走 `toPayload`，不要直接序列化 `User` 实体，避免泄露 `password`。
- 前端守卫只是体验，**真正拦截在后端 `checkAdmin`**。

---
---

# 项目管理

> 项目数据存 MySQL `projects` 表，前端 `ProjectListView.vue` 渲染卡片。常见问题是「显示空白」其实是数据库字段为空，而非前端 bug。

## 项目名 / 简介 数据库补录

**要点**：卡片不显示名称/简介，排查发现前端已渲染、是数据库字段为空，只需补数据。**改数据（免重启）**。

**可复用提示词**

```text
项目卡片没显示名称/简介。请先确认前端是否已渲染 project.name / project.description——若已渲染说明不是前端问题。
然后从 application.yaml 读取数据库连接，查询 projects 表确认目标字段是否为空；
若为空用 UPDATE 补上（name 加 WHERE name IS NULL OR name='' 防覆盖；description 直接按 id 更新），执行后 SELECT 验证。
不要在前端为简介做硬编码兜底，缺失时显示「暂无简介」即可。
```

**注意事项**

- 这是**纯数据修复**，前端刷新即可看到，**无需重启后端**。
- Windows + PowerShell 下用 `mysql` 客户端时，建议用 `$env:MYSQL_PWD` 传密码、`--execute=` 传 SQL，中文写入加 `--default-character-set=utf8mb4`，避免引号/编码问题。

---
---

# 资源与立绘

> 资源存 MySQL `assets` 表，文件落在 `data/uploads/...`；后端 `resolveUploadPath` 会把以 `/uploads/` 开头的 `file_path` 剥前缀后挂到 `app.upload-dir`（默认 `./data/uploads`）下。

## 人物立绘抠图

**要点**：立绘需去掉白底透明显示，背景图不处理。**改前端 / 改后端**（视抠图方案）。

**可复用提示词**

```text
人物立绘现在是整张图显示、浅色背景没去掉。请只对 assetType 为 characterSprite 的资源做抠图：
- 优先走后端抠图微服务（rembg + isnet-anime）输出透明 PNG；
- 前端展示侧（如 Three.js 画廊）材质设 transparent: true + alphaTest；
背景图（background）不要处理。
```

**注意事项**

- 若人物背后是**深色复杂背景**，简单的边缘 flood-fill 抠不干净，需要后端分割模型（rembg/isnet-anime）。
- `application.yaml` 留空抠图微服务地址时，会回退到内置颜色泛洪算法。

## 立绘磁盘文件补登记

**要点**：在线运行立绘「资源为空」，但磁盘其实有文件——是数据库记录丢了，需扫描磁盘补登记。**改数据（免重启）**。

**可复用提示词**

```text
project_id=<项目id> 的角色立绘在线运行显示占位水印。排查发现 assets 表里该项目 characterSprite 记录为 0，
但磁盘 data/uploads/generated/expressions/<项目id>/ 下确实有 <角色key>_*.png 多张——文件在、数据库记录丢了。
请扫描该目录，为每个 PNG 在 assets 表补一条记录：
asset_key=文件名去扩展名、asset_type='characterSprite'、project_id=<项目id>、
file_path='/uploads/generated/expressions/<项目id>/<文件名>'（必须以 /uploads/ 开头以匹配 resolveUploadPath）、asset_name='<角色显示名>_<表情>'。
补完 SELECT 验证，并重新构建在线运行。
```

**注意事项**

- 纯数据修复，**无需重启后端**，重新构建在线运行即可生效。
- 防复发：记录丢失说明「切图写盘」与「写库」没在同一事务，应加事务/失败回滚，或提供「扫描磁盘补登记」运维能力。

---
---

# Ren'Py 在线运行 / 导出

> 在线运行由后端 `RenpyWebBuildServiceImpl` 生成 Ren'Py 脚本（`script.rpy` / `images.rpy`）并编译为 Web 预览。基准画面 **1280×720**。

## 缺图占位水印修复

**要点**：在线运行出现一大片半透明图名水印 = Ren'Py 缺图占位符（`show` 了没有 `image` 定义的立绘）。**改后端（需重启）**。

**可复用提示词**

```text
在线运行（Ren'Py Web）预览里，立绘位置出现一大片半透明的图片名字水印，这是 Ren'Py 找不到图像时的占位图。
请修改后端 RenpyWebBuildServiceImpl：让 copyImageAssets 返回「真实生成成功的图片 key 集合」，
生成 scene/show/hide 时只引用集合内存在的 key——缺图的 show/hide 直接跳过，缺图的 scene 回退为 black。改完编译验证。
```

**注意事项**

- `imageKeys.contains(null)` 返回 false，天然兼容 `assetKey` 为空。
- 这是兜底修复，只保证不出水印，**不会凭空补出立绘**（补立绘见「资源与立绘 · 立绘磁盘文件补登记」）。改后端代码需重新编译 + 重启 + 重新构建。

## 立绘三档尺寸（大 / 中 / 小）

**要点**：立绘三档大小由 `portraitTransformDefinitions()` 的 `ysize`（目标像素高度，基准 720）控制。**改后端（需重启）**。

**可复用提示词**

```text
Ren'Py 在线运行的立绘大/中/小，是后端 RenpyWebBuildServiceImpl.portraitTransformDefinitions() 里 transform 的 ysize（目标像素高度，基准 1280×720）控制的。
当前 small=240 太小、medium/large 差距不明显。请把 small 调到 360、large 调到 600、medium 保持 480，让三档拉开层次。改完编译重启后端再重新构建。
```

**注意事项**

- 宽度由 `fit "contain"` 等比缩放，锚点在底部中心（人物"站"在画面底边）。

## 背景缩放（固定 1280×720 / 不变形）

**要点**：背景用 `im.Scale(图, 1280, 720)` 强制拉伸到固定尺寸，非 16:9 会变形。**知识点 + 可选优化（改后端）**。

**可复用提示词（如需背景不变形）**

```text
当前背景用 im.Scale 强制拉伸到 1280×720，非 16:9 的图会变形。
请把背景生成改为保持比例并裁剪填满，例如 image bg_xxx = Transform("images/bg_xxx.png", fit="cover", xysize=(1280,720))，或在出图时就限定 16:9。
```

**注意事项**

| 项目 | 背景 | 立绘 |
|---|---|---|
| 缩放方式 | `im.Scale(图,1280,720)` | `fit "contain"` + `ysize` |
| 是否保持比例 | 否（强制拉伸） | 是（等比缩放） |

---
---

# 数据库与运维

> 数据库为 MySQL，跑在 Docker 容器里；后端连接配置在 `src/main/resources/application.yaml`。

## Docker MySQL 启动与数据卷恢复

**要点**：用命令行启动 MySQL 容器；以及当「数据看不见」时如何挂回旧数据卷恢复。**运维操作**。

**启动命令（PowerShell，注意单行或用反引号 `` ` `` 续行，不是 `\`）**

```powershell
docker run -d --name ai-renpy-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=<密码> -e MYSQL_DATABASE=ai_renpy_studio -v <数据卷名>:/var/lib/mysql mysql:8.0
```

**数据卷恢复（旧数据在某个 volume 里）**

```powershell
# 1. 列出数据卷，找到含旧数据的卷（如 ai-renpy-data）
docker volume ls
# 2. 停掉并删除挂着空卷的容器
docker stop ai-renpy-mysql; docker rm ai-renpy-mysql
# 3. 重新启动并挂回旧数据卷
docker run -d --name ai-renpy-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=<密码> -v ai-renpy-data:/var/lib/mysql mysql:8.0
# 4. 用旧数据自带的账号验证数据是否回来
docker exec ai-renpy-mysql mysql -u<用户> -p<密码> ai_renpy_studio -e "SELECT COUNT(*) FROM projects;"
```

**注意事项**

- **关键坑**：`MYSQL_ROOT_PASSWORD` / `MYSQL_USER` 等 `-e` 变量**只在数据卷首次初始化时生效**。挂载已有旧数据卷时，账号密码仍是**旧数据自带的**，新设的密码无效——连接要用旧凭据（本项目为 `renpy` / `renpy123`，需与 `application.yaml` 一致）。
- 「数据全空 / 项目不存在」往往不是代码问题，而是**连到了空的新数据卷**；先 `docker volume ls` 找回旧卷再挂载。
- Spring Boot 报 `Unable to determine Dialect without JDBC metadata` 多为**数据库连接失败**（账号/密码/库不对），先验证容器与凭据再查代码。

## 常用维护 SQL

**可复用提示词**

```text
请把刚才用于更新 <说明> 的 MySQL 指令写入 knowledge.md 的 Docker / MySQL 板块，
分别记录本机 mysql 客户端方式和 Docker 容器内执行方式，并包含 UPDATE 和 SELECT 验证语句。
```

**示例（更新项目简介，本机 / 容器两种方式）**

```powershell
mysql -h localhost -P 3306 -u renpy -prenpy123 ai_renpy_studio -e "UPDATE projects SET description='<简介>', updated_at=NOW() WHERE id=1; SELECT id,name,description FROM projects WHERE id=1;"

docker exec -it ai-renpy-mysql mysql -u renpy -prenpy123 ai_renpy_studio -e "UPDATE projects SET description='<简介>', updated_at=NOW() WHERE id=1; SELECT id,name,description FROM projects WHERE id=1;"
```

---
---

# 交互与排查原则

> 这些是贯穿各功能板块的通用经验，与具体功能无关，但能显著提升与 AI 协作的效率与命中率。

## 先验证，再动手

遇到「显示异常 / 数据为空」，不要直接猜或直接改代码，先用工具确认真实状态：

- 数据库到底有没有这条数据？（`SELECT` 确认）
- 磁盘上文件到底在不在？（列目录确认）
- 生成产物（`script.rpy` / `images.rpy`）里到底写了什么？（读文件确认）

## 分清三类操作（决定要不要重启）

| 操作类型 | 例子 | 是否需要重启后端 |
|---|---|---|
| **改数据**（数据库 / 磁盘） | 补项目名、补立绘记录 | 否，重新构建/刷新即可 |
| **改后端代码**（Java） | 缺图跳过 show、立绘尺寸、用户管理 | 是，重新编译 + 重启 |
| **改前端代码**（Vue） | 标题样式、主题、画廊、播放器 | 开发模式热更新即可 |

## 模糊需求：先给合理默认，再逐步微调

视觉 / 体验类需求天然主观，**不要一次写死全部参数**。先用「合理默认」做出第一版，再靠每轮主观反馈（太快 / 太挤 / 太平 / 有脏边 / 不够动漫 / 卡页面）收敛。**每轮最好配截图**。

## 提示词分两档写

- **精确版**：带具体参数（FOV、半径、ysize、毫秒、颜色值），用于精确复刻。
- **模糊版**：贴近真实表达（"炫一点""别太大声""每个角色出一张"），由 AI 补全合理默认 + 反问澄清。两者配合最高效。
