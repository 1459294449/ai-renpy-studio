# 基于Ren’Py引擎的AI视觉互动小说创作平台系统需求文档

文档版本：V1.0

修改日期：2026-06-01

修改人：项目组

## 1 引言

### 1.1 项目背景

视觉互动小说以剧情文本、角色立绘、背景场景、分支选择、音频演出和多结局体验为核心。Ren’Py 是视觉小说领域主流开源引擎，语法简洁、跨平台友好，适合剧情驱动型作品开发。

传统 Ren’Py 创作要求创作者具备脚本编写、工程结构维护、资源管理、界面配置和构建发布能力。非程序用户手写 `.rpy` 脚本、维护分支跳转、管理图片和音频素材、配置 GUI 样式的门槛较高。

本项目打造基于 Ren’Py 的 AI 视觉互动小说创作平台：通过 Web 前端提供项目、角色、剧情节点、分支、素材、故事设定、GUI 配置和 AI 辅助创作能力；后端以结构化数据存储创作内容，并自动转换为 Ren’Py 工程脚本，调用本地 Ren’Py SDK 构建 Web 预览版本。

### 1.2 目标用户

1. 视觉小说独立创作者

2. Ren’Py 入门学习者

3. 剧情向小游戏开发者

4. 小型剧情开发团队

5. 需要 AI 辅助生成美术素材、音乐和语音的创作者

6. 需要将结构化剧情转换为可预览 Ren’Py Web 版本的用户

### 1.3 术语定义

1. 【Ren’Py 引擎】：开源视觉小说引擎，以 `.rpy` 脚本组织角色、场景、剧情、分支跳转、音频和界面逻辑。

2. 【视觉互动小说】：以文字叙事、角色立绘、背景场景、分支选择、音频演出和多结局为载体的互动叙事作品。

3. 【剧情节点】：系统最小剧情单元，一对一映射 Ren’Py label，包含场景、立绘、音乐、语音、旁白、对白和分支跳转。

4. 【内容块】：剧情节点内部的结构化指令单元，类型包括 scene、show、hide、music、say、narration。

5. 【结构化节点数据】：剧情内容以数据库实体和内容块列表存储为系统主数据，不直接把 `.rpy` 原文作为编辑源。

6. 【分支选项】：从一个源剧情节点跳转到目标剧情节点的选择项，包含选项文本、目标节点和排序值。

7. 【资源库】：统一管理项目素材，包括背景图、角色立绘、其他图片和音频资源。

8. 【故事设定】：项目级知识库条目，用于记录角色、世界观、事件或自定义设定，为创作和 AI 辅助提供上下文。

9. 【GUI 配置】：项目级 Ren’Py 界面配置，包括主题色、文字色、对话框样式、姓名框样式、字体大小、主菜单背景等。

10. 【Web 构建】：后端依据项目结构化数据生成 Ren’Py 工程文件，并调用本地 Ren’Py SDK 构建可在浏览器访问的 Web 预览产物。

## 2 总体需求

### 2.1 系统能力概述

1. 支持用户注册、登录、JWT Token 生成和当前用户信息获取；项目列表、项目创建和当前用户接口读取 Authorization Bearer Token。

2. 支持普通用户按归属查看自己的项目，管理员可查看全部项目。

3. 支持创建、管理视觉小说项目，维护项目名称、简介、世界观设定、封面图、叙事风格和美术风格。

4. 支持故事设定管理，按角色、世界、事件、自定义等分类组织项目知识库。

5. 支持角色创建、编辑、删除和列表查看，并将角色 key 自动转换为 Ren’Py `define Character` 定义。

6. 支持节点化编辑剧情，结构化维护场景、立绘、音乐、对白、旁白和语音引用。

7. 支持剧情节点图谱编辑，节点可保存画布坐标，前端使用 Vue Flow 呈现和编辑节点关系。

8. 支持分支选项管理，并在脚本生成时转换为 Ren’Py `menu` 和 `jump` 结构。

9. 支持项目素材管理，素材类型覆盖背景图、角色立绘、其他图片和音频。

10. 支持调用外部服务生成背景图、音乐、角色表情合集和语音；支持生成角色立绘 Prompt 和素材记录。

11. 支持根据描述生成图片 Prompt，并支持根据结构化项目数据生成 Ren’Py 脚本草稿。

12. 支持项目 GUI 配置，并在 Web 构建时写入 Ren’Py GUI 覆盖配置。

13. 支持自动生成 `script.rpy`、`images.rpy`、`options.rpy` 和 GUI 覆盖文件。

14. 支持调用本地 Ren’Py SDK 编译项目并构建 Web 预览版本，返回构建状态和预览地址。

15. 支持 H2 文件数据库持久化、上传目录持久化和构建产物静态访问。

### 2.2 核心价值

- AI 辅助降低美术素材、音乐和语音制作门槛。

- 节点化抽象屏蔽 Ren’Py 脚本语法，减少手写脚本成本。

- 结构化内容块保证剧情、资源、分支和脚本生成流程可控。

- 故事设定模块为长篇创作提供项目级知识沉淀。

- GUI 配置能力让用户可以调整 Ren’Py Web 版本的视觉表现。

- 输出标准 Ren’Py 工程结构，并通过 Ren’Py SDK 生成可浏览器预览的 Web 版本。

### 2.3 系统基本功能

1. 用户认证与权限识别

2. 项目管理

3. 故事设定管理

4. 角色管理与语音配置

5. 剧情节点与内容块管理

6. 分支选项管理

7. 素材资源管理

8. AI 图片、音乐、角色立绘 Prompt、角色表情和语音辅助生成

9. GUI 配置管理

10. Ren’Py 脚本生成和 Web 构建预览

## 3 功能需求

### 3.1 用户认证 AU

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| AU-01 | 用户可通过用户名、密码、展示名、邮箱注册账号 | P0 |
| AU-02 | 用户可通过用户名和密码登录系统 | P0 |
| AU-03 | 登录成功后系统返回 JWT Token 和用户信息 | P0 |
| AU-04 | 项目列表、项目创建和当前用户接口通过 Authorization Bearer Token 识别当前用户 | P0 |
| AU-05 | 用户可获取当前登录用户信息 | P0 |
| AU-06 | Token 缺失、格式错误或无效时，接口返回未登录或错误提示 | P0 |
| AU-07 | 系统区分 CUSTOMER 普通用户与 ADMIN 管理员角色，管理员可查看全部项目 | P1 |

### 3.2 项目管理 PM

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| PM-01 | 用户可新建项目，填写项目名称、简介和基础世界观设定 | P0 |
| PM-02 | 新建项目自动绑定当前登录用户为 ownerId | P0 |
| PM-03 | 项目列表按用户权限返回：普通用户返回个人项目，管理员返回全部项目 | P0 |
| PM-04 | 项目支持查看详情，包括名称、简介、设定、封面图、风格和状态 | P0 |
| PM-05 | 可修改项目名称、简介、基础设定、封面图、美术风格和叙事风格 | P0 |
| PM-06 | 项目默认状态为 active | P0 |
| PM-07 | 系统支持删除项目记录 | P1 |
| PM-08 | 项目导出接口可返回项目基本信息、导出提示和导出时间 | P2 |

项目实体主要字段：id、name、description、settingText、ownerId、status、coverImage、artStyle、narrativeStyle、createdAt、updatedAt。

### 3.3 故事设定管理 SB

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| SB-01 | 项目可维护多条故事设定记录 | P0 |
| SB-02 | 故事设定支持 category 分类，包括 character、world、event、custom、artStyle、narrativeStyle 等字符串分类 | P0 |
| SB-03 | 故事设定支持 entryKey，用于标识条目名称或关键对象 | P0 |
| SB-04 | 故事设定支持 content，用于保存详细设定内容 | P0 |
| SB-05 | 故事设定支持 triggerKeywords，用于记录触发关键词 | P1 |
| SB-06 | 用户可查看某项目下全部故事设定 | P0 |
| SB-07 | 用户可按 category 筛选故事设定 | P0 |
| SB-08 | 用户可新增、修改、删除故事设定条目 | P0 |

### 3.4 角色管理 CH

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| CH-01 | 项目内可创建角色，填写 characterKey、displayName、gender、description 等信息 | P0 |
| CH-02 | 可编辑角色展示名、性别、简介、性格设定、外貌描述和语音相关信息 | P0 |
| CH-03 | 可查看项目内角色列表 | P0 |
| CH-04 | 可删除角色 | P1 |
| CH-05 | 脚本生成时根据角色 characterKey 和 displayName 自动生成 Ren’Py `define Character` 语句 | P0 |
| CH-06 | 角色可生成默认立绘 Prompt，并登记为角色立绘素材 | P1 |
| CH-07 | 角色可生成语音配置或语音样本，并保存 voicePrompt、voiceId、voiceSamplePath | P1 |
| CH-08 | 角色可基于表情列表生成表情合集图片，并切分为多个 characterSprite 资源 | P1 |

角色实体主要字段：id、projectId、characterKey、displayName、gender、description、personality、appearance、voicePrompt、voiceId、voiceSamplePath、createdAt、updatedAt。

### 3.5 剧情节点管理 ND

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| ND-01 | 一个剧情节点对应一个 Ren’Py label | P0 |
| ND-02 | 一个剧情节点必须属于一个 project | P0 |
| ND-03 | 创建节点时可填写标题、labelName、节点类型、摘要和画布坐标 | P0 |
| ND-04 | 节点类型包括 start、normal、ending | P0 |
| ND-05 | 节点可维护有序内容块列表 blocks | P0 |
| ND-06 | 内容块类型包括 scene、show、hide、music、say、narration | P0 |
| ND-07 | scene 内容块通过 assetKey 引用背景或场景资源 | P0 |
| ND-08 | show 内容块通过 assetKey 引用角色立绘资源，并支持 position、spriteSize、transition | P0 |
| ND-09 | hide 内容块用于隐藏指定 assetKey 或角色资源 | P0 |
| ND-10 | music 内容块支持播放音频资源或停止音乐 | P0 |
| ND-11 | say 内容块支持 characterKey、text、voiceAssetKey、voiceFilePath | P0 |
| ND-12 | narration 内容块支持旁白 text、voiceAssetKey、voiceFilePath | P0 |
| ND-13 | 节点内容以结构化数据存储，不依赖 `.rpy` 原文 | P0 |
| ND-14 | 节点内容块按列表顺序生成 Ren’Py 脚本 | P0 |
| ND-15 | 节点可存储 positionX、positionY，供前端节点图谱布局使用 | P0 |
| ND-16 | 用户可查看项目下全部节点 | P0 |
| ND-17 | 用户可查看、创建、修改、删除单个节点 | P0 |
| ND-18 | 节点支持对指定内容块生成语音并回写节点内容 | P1 |

节点类型枚举：start（游戏起始入口节点）、normal（普通剧情节点）、ending（结局终止节点）。

内容块字段：type、assetKey、characterKey、position、spriteSize、transition、text、musicAction、voiceAssetKey、voiceFilePath。

### 3.6 分支选项管理 CO

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| CO-01 | 一个分支选项必须属于一个 project | P0 |
| CO-02 | 分支选项保存 sourceNodeId 和 targetNodeId，用于描述节点跳转关系 | P0 |
| CO-03 | 分支选项可保存 choiceText，用于 Ren’Py menu 选项文本 | P0 |
| CO-04 | 分支选项可保存 sortOrder，用于控制选项生成顺序 | P0 |
| CO-05 | 用户可查看项目下全部分支选项 | P0 |
| CO-06 | 用户可查看某个源节点下的分支选项 | P0 |
| CO-07 | 用户可新增、修改、删除分支选项 | P0 |
| CO-08 | 脚本生成时，多个带文本分支生成 Ren’Py `menu` 结构 | P0 |
| CO-09 | 脚本生成时，单个空文本分支作为顺序跳转，直接生成 `jump` | P1 |

### 3.7 资源管理 RS

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| RS-01 | 项目可维护多种素材资源 | P0 |
| RS-02 | 素材包含 assetKey、assetName、assetType、filePath、prompt 等字段 | P0 |
| RS-03 | 支持背景图资源 background | P0 |
| RS-04 | 支持角色立绘资源 characterSprite | P0 |
| RS-05 | 支持其他图片资源 otherImage | P0 |
| RS-06 | 支持音频资源 audio | P0 |
| RS-07 | 用户可查看项目下全部素材 | P0 |
| RS-08 | 用户可新增、修改、删除素材记录 | P0 |
| RS-09 | 系统提供素材画廊接口，用于返回部分展示资源 | P1 |
| RS-10 | Web 构建时自动复制图片素材到 Ren’Py `game/images` 目录 | P0 |
| RS-11 | Web 构建时自动复制音频素材到 Ren’Py `game/audio` 目录 | P0 |
| RS-12 | 图片素材在构建时生成 `images.rpy` 图片定义 | P0 |

资源类型枚举：background（背景图）、characterSprite（角色立绘）、otherImage（其他图片）、audio（音频）。

### 3.8 AI 辅助生成 AI

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| AI-01 | 系统支持根据描述生成视觉小说背景图 Prompt | P0 |
| AI-02 | 系统支持调用 DashScope 生成背景图片，下载到上传目录，并保存为项目 background 资源 | P0 |
| AI-03 | 系统支持按配置调用 MiniMax 或 DashScope 生成音乐，下载到上传目录，并保存为 audio 资源 | P0 |
| AI-04 | 系统支持按角色信息构造默认立绘 Prompt，并保存 characterSprite 资源记录 | P1 |
| AI-05 | 系统支持为角色生成表情合集图片，并切分为多个角色立绘资源 | P1 |
| AI-06 | 系统支持为角色生成语音配置或样本 | P1 |
| AI-07 | 系统支持为节点内容块生成语音，并在内容块中保存音频引用 | P1 |
| AI-08 | 系统支持根据当前项目结构化数据生成 Ren’Py 脚本字符串，该接口为规则生成而非大模型生成 | P0 |
| AI-09 | AI 图片生成支持模型、尺寸和顺序生成参数 | P1 |
| AI-10 | AI 音乐生成支持模型、性别、格式、prompt 和 lyrics 参数 | P1 |
| AI-11 | AI 调用失败时返回明确错误信息，例如缺少 API Key、任务失败、任务超时或下载失败 | P0 |

### 3.9 GUI 配置 GUI

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| GUI-01 | 每个项目可维护一套 GUI 配置 | P0 |
| GUI-02 | 未配置时系统返回 Ren’Py 默认配置 | P0 |
| GUI-03 | GUI 配置支持显示游戏标题、游戏版本、声音开关、通知开关、语音开关 | P0 |
| GUI-04 | GUI 配置支持主题色、文字色、对话框背景色、对话框边框色、姓名框颜色 | P0 |
| GUI-05 | GUI 配置支持字体大小、字体族、姓名框字体大小 | P0 |
| GUI-06 | GUI 配置支持主菜单背景、对话框图片、姓名框图片 | P1 |
| GUI-07 | 用户可查看、保存、更新和重置 GUI 配置 | P0 |
| GUI-08 | Web 构建时 GUI 配置写入 `options.rpy` 和 GUI 覆盖脚本 | P0 |
| GUI-09 | Web 构建时可复制 GUI 自定义图片到 Ren’Py `game/gui/custom` 目录 | P1 |
| GUI-10 | Web 构建时可复制系统中文字体或使用默认字体，保证中文文本显示 | P1 |

### 3.10 Ren’Py 脚本生成与 Web 构建 RP

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| RP-01 | 系统可依据项目节点、角色、分支和素材自动生成 Ren’Py 脚本 | P0 |
| RP-02 | 自动生成 `script.rpy` | P0 |
| RP-03 | 自动生成角色 `define Character` 定义 | P0 |
| RP-04 | 自动生成图片 `image` 定义文件 `images.rpy` | P0 |
| RP-05 | 自动生成项目配置文件 `options.rpy` | P0 |
| RP-06 | 自动生成 GUI 覆盖配置 `z_ai_gui_overrides.rpy` | P0 |
| RP-07 | 每个剧情节点生成独立 Ren’Py label | P0 |
| RP-08 | 生成统一 `label start`，并跳转到第一个项目节点 | P0 |
| RP-09 | scene 内容块转换为 Ren’Py `scene` 指令 | P0 |
| RP-10 | show 内容块转换为 Ren’Py `show` 指令，并套用立绘位置和缩放 transform | P0 |
| RP-11 | hide 内容块转换为 Ren’Py `hide` 指令 | P0 |
| RP-12 | music 内容块转换为音乐播放或停止逻辑 | P0 |
| RP-13 | say 内容块转换为角色对白，必要时生成 voice 指令 | P0 |
| RP-14 | narration 内容块转换为旁白，必要时生成 voice 指令 | P0 |
| RP-15 | 多分支节点转换为 Ren’Py `menu` 和 `jump` 结构 | P0 |
| RP-16 | 顺序分支转换为直接 `jump` | P1 |
| RP-17 | ending 节点无后续分支时自动生成 `return` | P0 |
| RP-18 | 生成脚本时对 labelName 和 characterKey 进行 Ren’Py 标识符安全化处理 | P0 |
| RP-19 | 构建时复制图片、音频、GUI 图片和字体到 Ren’Py 工程目录 | P0 |
| RP-20 | 系统调用本地 Ren’Py SDK 执行 compile 和 web_build | P0 |
| RP-21 | 构建过程异步执行，并保存 BUILDING、SUCCESS、FAILED 等状态 | P0 |
| RP-22 | 用户可查询项目 Web 构建状态 | P0 |
| RP-23 | 构建成功后返回浏览器可访问的 previewUrl | P0 |
| RP-24 | 构建失败时返回具体失败原因 | P0 |

支持语法子集：define、image、label、scene、show、hide、voice、角色对白、旁白、menu、jump、return、music helper、transform。

构建目录结构：

```text
data/
├── renpy-builds/
│   └── project-{projectId}/
│       ├── game/
│       │   ├── script.rpy
│       │   ├── images.rpy
│       │   ├── options.rpy
│       │   ├── z_ai_gui_overrides.rpy
│       │   ├── screens.rpy
│       │   ├── gui.rpy
│       │   ├── guisupport.rpy
│       │   ├── images/
│       │   ├── audio/
│       │   ├── gui/
│       │   │   └── custom/
│       │   └── fonts/
│       └── web-build/
│           ├── index.html
│           ├── game.zip
│           └── ...
└── renpy-web-output/
    └── project-{projectId}/
        ├── index.html
        ├── game.zip
        └── ...
```

### 3.11 前端交互 FE

| 编号 | 需求描述 | 优先级 |
| --- | --- | --- |
| FE-01 | 前端使用 Vue 3、TypeScript、Vite 构建 | P0 |
| FE-02 | 前端使用 Vue Router 管理首页、登录、注册和项目内页面路由 | P0 |
| FE-03 | 前端使用 Pinia 管理认证、编辑器和主题状态 | P0 |
| FE-04 | 前端使用 Element Plus 构建主要表单、按钮、表格和反馈组件 | P0 |
| FE-05 | 前端使用 Vue Flow 呈现剧情节点图谱 | P0 |
| FE-06 | 未登录用户访问受保护页面时跳转到登录页 | P0 |
| FE-07 | 已登录用户访问登录或注册页时跳转到项目列表 | P1 |
| FE-08 | 前端提供项目列表、项目创建、项目编辑、角色列表、素材库、AI 草稿页面、GUI 设置等页面 | P0 |
| FE-09 | 前端通过 Axios 封装后端 API 调用 | P0 |
| FE-10 | 前端开发服务器代理 `/api` 到后端 `localhost:8081` | P0 |

## 4 非功能需求

### 4.1 质量需求

1. 剧情结构正确性：节点、内容块和分支关系应能稳定转换为 Ren’Py 脚本，避免 label 缺失、跳转失效和空内容导致构建失败。

2. 资源引用一致性：节点内容块引用的 assetKey、voiceAssetKey 和 voiceFilePath 应与资源库记录保持一致，构建时应复制必要图片和音频资源。

3. 脚本生成正确性：自动生成的 Ren’Py 脚本应符合 Ren’Py 语法，角色、图片、音频、分支、return 等结构生成规范。

4. Web 构建完整性：构建产物应包含 `index.html` 和 `game.zip`，可通过静态映射访问并在浏览器中预览。

5. AI 生成可靠性：AI 图片、音乐、语音生成失败时应返回明确错误原因，不应静默失败。

6. 中文显示可用性：构建时应优先复制系统中文字体，避免 Ren’Py Web 版本中文字符显示异常。

### 4.2 可用性

1. 操作便捷性：用户可通过 Web 页面完成登录、项目管理、节点编辑、资源管理、AI 生成、GUI 配置和 Web 构建预览。

2. 界面可控性：项目内页面应清晰呈现当前项目上下文，避免跨项目误操作。

3. 节点编辑直观性：节点图谱应保存节点坐标，支持用户以可视化方式理解剧情结构。

4. 错误可感知：登录失败、Token 无效、项目不存在、AI 调用失败、构建失败等均应返回明确提示。

5. 配置可恢复：GUI 配置支持重置为 Ren’Py 默认配置。

### 4.3 性能需求

1. 常规项目列表、角色列表、节点列表、素材列表查询应在本地开发环境中快速响应。

2. AI 图片、音乐、角色表情合集、语音生成和 Ren’Py Web 构建属于耗时任务，应允许用户等待或查询状态。

3. Web 构建采用异步执行，接口立即返回 BUILDING 状态，避免请求长时间阻塞。

4. 构建输出目录按项目维度隔离，避免不同项目构建产物互相覆盖。

### 4.4 安全需求

1. 项目列表接口必须校验 JWT，普通用户只能查看自己的项目；当前代码未配置全局 Spring Security 过滤器，其他业务接口主要由前端路由和接口约定控制访问。

2. 注册、登录、当前用户接口应返回明确认证结果，避免暴露无关服务内部信息。

3. API Key、MiniMax Key、DashScope Key 等敏感配置通过 application.yaml 或环境变量注入；当前配置文件中存在默认值，生产部署时应改为环境变量。

4. 文件路径在构建和复制时应进行标准化处理，减少路径错误和非法引用风险。

### 4.5 可维护性

1. 后端按 controller、service、repository、entity 分层组织。

2. 前端按 api、components、layouts、router、stores、views 组织。

3. Ren’Py 构建逻辑集中在 RenpyWebBuildService 中，便于后续扩展桌面导出、ZIP 下载或构建队列。

4. AI 生成能力按图片、音乐、角色、语音等入口拆分，便于替换模型供应商。

5. 结构化实体应保留 createdAt、updatedAt 等审计字段，便于后续扩展历史版本和协作功能。

## 5 技术环境

| 类别 | 技术选型 |
| --- | --- |
| 后端框架 | Spring Boot 4.0.6 |
| 后端语言 | Java 17 |
| 数据访问 | Spring Data JPA |
| 数据库 | H2 文件数据库 |
| 鉴权 | JWT |
| 前端框架 | Vue 3 + TypeScript |
| 构建工具 | Vite |
| UI 组件 | Element Plus |
| 状态管理 | Pinia |
| 节点图谱 | Vue Flow |
| AI 图片 | DashScope |
| AI 音乐 | MiniMax（默认）/ DashScope（按配置切换） |
| 视觉小说引擎 | Ren’Py SDK |
| 本地后端端口 | 8081 |
| 前端开发端口 | 5173 |

## 6 分工

秦显康

项目代码完善、视频录制、文件撰写

王宇东

项目代码的完善、视频录制。

陈文远

文档补充 2.3 / 非功能需求。demo故事的剧情创作

李彦岐

项目背景。

董海清

核心价值。
