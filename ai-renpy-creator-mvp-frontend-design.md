# AI Ren'Py Creator 最小可运行前端设计文档

> 版本：V1.0  
> 目标：后端对象设计和最小可运行的前端、登录、权限、项目新建与项目编辑界面。  
> 原则：简洁优先，只实现跑通闭环，不实现复杂 IDE、多人协作、实时预览。

---

## 1. 设计目标

本前端用于支持 AI Ren'Py Creator 的最小可运行版本，用户登录后可以创建和编辑视觉小说项目，并调用后端完成脚本生成和工程导出。

首版必须支持：

1. 登录系统。
2. 用户分为管理员和普通用户。
3. 登录后进入项目列表。
4. 用户可以新建项目。
5. 用户可以编辑项目内容。
6. 用户可以生成 `script.rpy`。
7. 用户可以导出 Ren'Py 工程 ZIP。

首版不支持：

- 注册功能。
- 多人协作。
- 完整拖拽式 IDE。
- 实时 Ren'Py 运行预览。
- 复杂权限系统。

---

## 2. 技术选型

| 模块 | 技术 |
| --- | --- |
| 前端框架 | Vue 3 |
| 构建工具 | Vite |
| 语言 | TypeScript |
| 路由 | Vue Router |
| 状态管理 | Pinia |
| UI 组件库 | Element Plus |
| HTTP 请求 | Axios |
| 登录方式 | JWT Token |

---

## 3. 用户与权限设计

### 3.1 用户角色

系统只保留两种角色。

| 角色 | 说明 |
| --- | --- |
| ADMIN | 管理员，可查看和编辑所有项目 |
| USER | 普通用户，只能查看和编辑自己的项目 |

### 3.2 用户对象

```ts
interface User {
  id: number
  username: string
  displayName: string
  role: 'ADMIN' | 'USER'
}
```

### 3.3 项目归属规则

项目使用 `ownerId` 绑定创建者。

```ts
interface Project {
  id: number
  name: string
  description?: string
  settingText?: string
  ownerId: string
  status: 'active' | 'archived' | 'deleted'
  createdAt: string
  updatedAt: string
}
```

权限规则：

```text
ADMIN：可以访问所有项目
USER：只能访问 ownerId 等于当前用户 id 的项目
```

---

## 4. 页面路由设计

| 路由 | 页面 | 权限 |
| --- | --- | --- |
| `/login` | 登录页 | 未登录可访问 |
| `/projects` | 项目列表页 | ADMIN / USER |
| `/projects/new` | 新建项目页 | ADMIN / USER |
| `/projects/:projectId/edit` | 项目编辑页 | ADMIN / USER |

首版只实现以上四个页面。

---

## 5. 登录设计

### 5.1 登录页面

页面字段：

| 字段 | 说明 |
| --- | --- |
| username | 用户名 |
| password | 密码 |

页面行为：

```text
1. 用户输入用户名和密码。
2. 点击登录。
3. 调用 POST /api/auth/login。
4. 登录成功后保存 token 和用户信息。
5. 跳转到 /projects。
6. 登录失败时展示错误提示。
```

### 5.2 登录接口

```http
POST /api/auth/login
```

请求：

```json
{
  "username": "admin",
  "password": "123456"
}
```

响应：

```json
{
  "token": "jwt-token",
  "user": {
    "id": 1,
    "username": "admin",
    "displayName": "管理员",
    "role": "ADMIN"
  }
}
```

### 5.3 当前用户接口

```http
GET /api/auth/me
```

用于刷新页面后恢复登录状态。

---

## 6. 主布局设计

登录后使用统一主布局。

```text
┌────────────────────────────────────┐
│ 顶部栏：系统名称 / 当前用户 / 退出登录 │
├──────────────┬─────────────────────┤
│ 侧边栏        │ 主内容区              │
│ - 项目列表    │                     │
│ - 新建项目    │                     │
└──────────────┴─────────────────────┘
```

顶部栏功能：

- 展示系统名称。
- 展示当前用户名称和角色。
- 提供退出登录按钮。

侧边栏功能：

- 跳转项目列表。
- 跳转新建项目。

---

## 7. 项目列表页设计

### 7.1 页面目标

登录后默认进入项目列表页。

### 7.2 页面内容

| 区域 | 内容 |
| --- | --- |
| 顶部操作区 | 新建项目按钮 |
| 项目表格 | 项目名称、简介、状态、更新时间、操作 |
| 操作按钮 | 编辑、生成脚本、导出 ZIP |

### 7.3 项目查询接口

```http
GET /api/projects
```

返回规则由后端控制：

```text
ADMIN 返回全部项目
USER 返回自己的项目
```

---

## 8. 新建项目页设计

### 8.1 表单字段

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| name | 是 | 项目名称 |
| description | 否 | 项目简介 |
| settingText | 否 | 世界观设定 |

### 8.2 创建接口

```http
POST /api/projects
```

请求：

```json
{
  "name": "校园奇遇",
  "description": "一部校园视觉小说",
  "settingText": "故事发生在一所普通高中。"
}
```

创建成功后跳转：

```text
/projects/{projectId}/edit
```

---

## 9. 项目编辑页设计

项目编辑页是首版核心页面，但只做表单式编辑，不做复杂 IDE。

### 9.1 页面结构

```text
┌───────────────────────────────────────────────┐
│ 项目名称 / 保存 / 生成脚本 / 导出 ZIP           │
├──────────────┬────────────────┬───────────────┤
│ 左侧资源区     │ 中间节点编辑区   │ 右侧分支与操作区 │
│              │                │               │
│ 角色列表       │ 节点基础信息      │ 分支列表        │
│ 资源列表       │ 内容块编辑        │ AI 续写        │
│ 节点列表       │                │ 脚本预览        │
└──────────────┴────────────────┴───────────────┘
```

### 9.2 左侧资源区

包含三个列表：

1. 角色列表。
2. 资源列表。
3. 节点列表。

#### 角色管理

支持：

- 新增角色。
- 查看角色。
- 编辑角色。

字段：

| 字段 | 说明 |
| --- | --- |
| characterKey | Ren'Py 角色 key |
| displayName | 游戏内显示名 |
| description | 角色简介 |
| personality | 性格设定 |
| appearance | 外貌描述 |

#### 资源管理

支持：

- 上传图片资源。
- 查看资源列表。
- 在内容块中选择资源。

字段：

| 字段 | 说明 |
| --- | --- |
| assetKey | 资源 key |
| assetName | 资源名称 |
| assetType | background / characterSprite / otherImage |
| filePath | 文件路径 |

#### 节点管理

支持：

- 新增节点。
- 查看节点列表。
- 点击节点进入编辑。

字段：

| 字段 | 说明 |
| --- | --- |
| title | 节点标题 |
| labelName | Ren'Py label |
| nodeType | start / normal / ending |

---

## 10. 内容块编辑设计

每个剧情节点包含多个内容块。

```ts
interface NodeContent {
  blocks: ContentBlock[]
}
```

首版支持五类内容块。

| 类型 | 说明 | 字段 |
| --- | --- | --- |
| scene | 场景切换 | assetKey、transition |
| show | 显示角色 | assetKey、characterKey、position |
| hide | 隐藏角色 | assetKey |
| say | 角色台词 | characterKey、text |
| narration | 旁白 | text |

内容块示例：

```json
{
  "blocks": [
    {
      "type": "scene",
      "assetKey": "bg_classroom",
      "transition": "fade"
    },
    {
      "type": "say",
      "characterKey": "eileen",
      "text": "你终于来了。"
    },
    {
      "type": "narration",
      "text": "教室里只剩下夕阳的光。"
    }
  ]
}
```

---

## 11. 分支设计

分支用于生成 Ren'Py 的 `menu` 和 `jump`。

```ts
interface NodeChoice {
  id: number
  projectId: number
  sourceNodeId: number
  targetNodeId: number
  choiceText: string
  sortOrder: number
}
```

支持操作：

1. 添加分支。
2. 编辑分支文本。
3. 选择目标节点。
4. 删除分支。

新增分支接口：

```http
POST /api/nodes/{nodeId}/choices
```

---

## 12. AI 草稿设计

首版只在项目编辑页提供一个按钮：

```text
AI 续写当前节点
```

流程：

```text
1. 用户点击 AI 续写。
2. 前端调用 POST /api/nodes/{nodeId}/ai/continue。
3. 后端返回 AiDraft。
4. 前端展示草稿内容。
5. 用户点击应用。
6. 前端调用 POST /api/ai-drafts/{draftId}/apply。
7. 当前节点内容刷新。
```

原则：

```text
AI 生成结果必须先进入草稿，不直接覆盖正式节点内容。
```

---

## 13. 脚本生成与导出

### 13.1 生成脚本

```http
POST /api/projects/{projectId}/generate-script
```

页面行为：

- 点击“生成脚本”。
- 后端返回 `script.rpy` 文本。
- 前端使用弹窗展示脚本内容。

### 13.2 导出工程

```http
POST /api/projects/{projectId}/export
```

页面行为：

- 点击“导出 ZIP”。
- 后端返回 ZIP 文件。
- 浏览器下载导出的 Ren'Py 工程。

---

## 14. 前端目录结构

```text
src/
├── api/
│   ├── authApi.ts
│   ├── projectApi.ts
│   ├── characterApi.ts
│   ├── assetApi.ts
│   ├── nodeApi.ts
│   ├── choiceApi.ts
│   ├── aiApi.ts
│   └── exportApi.ts
├── router/
│   └── index.ts
├── stores/
│   ├── authStore.ts
│   └── editorStore.ts
├── views/
│   ├── LoginView.vue
│   ├── ProjectListView.vue
│   ├── ProjectCreateView.vue
│   └── ProjectEditorView.vue
├── layouts/
│   └── MainLayout.vue
└── main.ts
```

---

## 15. 路由守卫

规则：

```text
访问 /login：
  已登录 -> 跳转 /projects
  未登录 -> 正常访问

访问其他页面：
  没有 token -> 跳转 /login
  有 token -> 正常访问

访问管理员页面：
  role 不是 ADMIN -> 跳转 /projects
```

首版不强制实现独立管理员页面。

---

## 16. 最小验收标准

| 功能 | 验收标准 |
| --- | --- |
| 登录 | 可以使用用户名密码登录 |
| 权限 | 可以识别 ADMIN 和 USER |
| 路由守卫 | 未登录不能访问项目页面 |
| 项目列表 | 登录后能看到项目列表 |
| 新建项目 | 能创建项目并进入编辑页 |
| 项目编辑 | 能编辑项目基础信息 |
| 角色管理 | 能新增和查看角色 |
| 资源管理 | 能上传和查看资源 |
| 节点管理 | 能新增 start / normal / ending 节点 |
| 内容块 | 能新增 scene / show / hide / say / narration |
| 分支 | 能创建节点跳转分支 |
| AI 草稿 | 能生成草稿并应用 |
| 脚本生成 | 能预览 script.rpy |
| 工程导出 | 能下载 Ren'Py ZIP 工程 |

---

## 17. 推荐开发顺序

```text
1. 实现后端登录接口和 JWT 鉴权。
2. 修改项目接口，接入 ownerId 和用户权限。
3. 搭建 Vue 3 前端工程。
4. 实现登录页。
5. 实现路由守卫和主布局。
6. 实现项目列表页。
7. 实现新建项目页。
8. 实现项目编辑页基础结构。
9. 接入角色、资源、节点、分支接口。
10. 接入 AI 草稿、脚本生成和工程导出接口。
```

---

## 18. 结论

本设计只关注最小可运行闭环：

```text
登录 -> 项目列表 -> 新建项目 -> 编辑项目 -> 生成脚本 -> 导出工程
```

前端不追求复杂编辑体验，优先保证系统可以被真实使用、测试和演示。后续版本再逐步增加节点图、实时预览、复杂资源管理和多人协作。
