# 关键修改记录

## 2026-06-05

### 今日已修改

- 新增全局 JWT 认证过滤器 `JwtAuthFilter`，统一拦截 `/api/**` 请求，除登录、注册等白名单接口外，其余接口必须携带有效 `Authorization: Bearer <token>`。
- 新增 `FilterConfig` 注册认证过滤器，避免认证逻辑继续分散在各个 Controller 中手动解析 token。
- 认证通过后，过滤器会把 `userId` 和 `role` 写入 `HttpServletRequest` attribute，Controller 通过 `request.getAttribute("userId")` 和 `request.getAttribute("role")` 获取当前用户信息。
- 在 `ProjectService` 和 `ProjectServiceImpl` 中新增 `findByIdForUser(Long id, Long userId, String role)`，统一处理项目所有权校验：管理员 `ADMIN` 可访问所有项目，普通用户只能访问 `ownerId` 等于自己的项目。
- 修改 `ProjectController`，项目详情、更新、删除、导出等接口均改为先校验当前用户是否有权访问该项目，修复原先部分接口未鉴权或未做项目归属校验的问题。
- 修改 `NodeController`，节点列表、详情、创建、更新、删除、AI 续写占位接口、语音生成接口均加入项目归属校验，避免用户通过节点 ID 操作他人项目内容。
- 修改 `ChoiceController`，选项列表、创建、更新、删除加入项目归属校验。
- 修复 `ChoiceController` 的 update bug：`PUT /choices/{id}` 不再调用 `choiceService.create(...)`，改为调用明确的 `choiceService.update(...)`。
- 在 `ChoiceService` 和 `ChoiceServiceImpl` 中新增 `findById` 和 `update` 方法。`update` 会先查询已有选项，再按非空字段合并更新，避免 JPA `save()` 直接 upsert 导致漏传字段被覆盖为 `null`。
- 修改 `GuiConfigController`，GUI 配置查询、保存、更新、重置均加入项目归属校验。
- 修改 `StoryBibleController`，故事设定相关接口加入项目归属校验。
- 修改 `WebBuildController`，Web 构建状态查询和启动构建接口加入项目归属校验，避免用户构建或查看他人项目。
- 修改 `AiAssistantController`，基于项目的 AI 脚本生成和图片生成接口加入项目归属校验。
- 修改 `AssetController`，项目资源列表接口加入项目归属校验。
- 修改 `CharacterController`，角色列表、创建、更新、删除接口加入项目归属校验。
- 新增 `AsyncConfig`，启用 Spring `@EnableAsync`，并定义 `buildExecutor` 线程池，配置核心线程数、最大线程数、队列容量和线程名前缀。
- 修改 `RenpyWebBuildServiceImpl`，将原先直接 `new Thread(...)` 启动构建任务的方式改为 `@Async("buildExecutor")`，由 Spring 托管线程池执行异步构建。
- 为异步构建任务增加日志记录，构建异常会写入日志并更新构建状态为 `FAILED`，提升排错能力。
- 执行后端编译验证：在 PowerShell 中临时切换到 JDK 26 后运行 `.\mvnw.cmd clean compile -q`，后端编译通过。当前命令行默认 Java 仍可能是旧版本，若直接编译失败，需要先正确设置 `JAVA_HOME` 和 `Path`。
- 新增并持续扩展 `knowledge.md`，补充认证与项目归属、裸线程改线程池、Choice update bug、Docker MySQL 迁移、Hibernate、Docker Compose 一键部署等知识说明。

### 后续待修改 / 优化

- 需要进一步统一所有子资源的权限校验方式。当前多个 Controller 中重复写了 `checkProjectOwnership`，后续可抽取为 `ProjectAccessService` 或自定义注解/拦截器，减少重复代码。
- `ChoiceController` 的 `getChoicesByNode(sourceNodeId)` 当前只根据节点 ID 查询选项，尚未反查节点所属项目并做项目归属校验，后续应通过 `NodeService.findById(sourceNodeId)` 获取 `projectId` 后再校验。
- `StoryBibleController` 的更新和删除接口目前仍依赖请求体或直接删除，后续应在 Service 层增加 `findById`，通过已有记录的 `projectId` 做校验，而不是信任前端传入的 `projectId`。
- `AssetController` 和 `CharacterController` 仍有大量 AI 生成、文件下载、图片处理接口未逐一精细校验权限，后续应逐个梳理所有带 `projectId`、`assetId`、`characterId` 的接口，确保无法越权访问。
- 当前项目仍未接入 Spring Security，`JwtAuthFilter` 是轻量级自定义实现。后续如果项目继续扩展，建议逐步迁移到 Spring Security + SecurityContext + 方法级权限控制。
- 当前用户密码仍为明文比对，后续必须引入 BCrypt 等密码哈希方案，注册时加密存储，登录时使用 `passwordEncoder.matches(...)` 校验。
- `JwtUtil` 中 JWT 密钥仍硬编码在代码中，后续应改为从环境变量或配置文件读取，例如 `JWT_SECRET`，并避免提交真实密钥。
- CORS 当前仍允许所有来源，生产环境应限制为可信前端域名，避免任意站点跨域调用接口。
- 异步构建状态目前仍存储在内存 `ConcurrentHashMap` 中，应用重启后状态会丢失。后续可新增 `build_task` 表，将构建状态、错误信息、预览地址持久化到数据库。
- 当前异步构建通过同类内部方法调用 `doBuildAsync(...)`，`@Async` 在 Spring AOP 下可能存在自调用不生效的风险。后续更稳妥的做法是拆出独立的 `RenpyBuildTaskService`，由 `RenpyWebBuildServiceImpl` 注入并调用其 `@Async` 方法。
- 需要正式接入 Docker MySQL：新增 MySQL Connector 依赖，修改 `application.yaml` 或新增 `application-mysql.yaml`，并提供 Docker 启动命令或 `docker-compose.yml`。
- 需要制定 H2 到 MySQL 的数据迁移方案：可选择 H2 `SCRIPT TO` 导出后清洗 SQL，也可编写一次性迁移脚本，或在数据量较小时手动重建基础数据。
- 建议新增 `docker-compose.yml`，统一编排前端、后端、MySQL，并为 MySQL 数据和上传文件配置 Docker Volume，方便整体迁移和部署。
- 建议补充后端 `Dockerfile` 和前端 `Dockerfile`，实现完整容器化构建。
- 项目列表、节点列表、资源列表、角色列表、故事设定列表等接口仍缺少分页。后续应使用 Spring Data JPA 的 `Pageable` 和 `Page<T>`，并在前端配合分页组件。
- `ProjectEditorView.vue`、`CharacterController`、`AssetController` 等文件仍然过大，职责较多。后续应按 Controller / Service / AI Client / File Storage / Image Processing / Vue 子组件逐步拆分。
- `AiAssistantServiceImpl` 中部分 AI 能力仍为占位实现，后续应明确哪些接口是真实外部服务调用，哪些仍是示例返回，避免文档或 UI 误导用户。
- 建议为认证、权限校验、Choice 更新、项目隔离、构建状态等关键逻辑补充单元测试和集成测试。

## 2026-06-01

- 按当前代码实现校准系统需求文档，明确文档以代码为 ground truth，修正功能描述中写过头或未实现的内容。
- 修正认证与权限描述：项目列表、项目创建和当前用户接口读取 JWT；当前未配置全局 Spring Security 过滤器，普通用户角色为 `CUSTOMER`，管理员角色为 `ADMIN`。
- 删除未实现的 AI 文本生成需求，不再把摘要、对白、旁白固定示例接口描述为真实 AI 生成功能。
- 修正 AI 能力边界：背景图、音乐、表情合集和语音为真实外部服务调用；角色默认立绘接口当前生成 Prompt 和 `characterSprite` 资源记录。
- 删除节点 AI 续写功能需求，因为后端 `/nodes/{id}/ai/continue` 当前仅为占位返回。
- 补充并修正 Ren'Py 构建目录结构，明确 `game/`、`web-build/` 和 `renpy-web-output/` 的实际生成与拷贝关系。
- 对齐故事设定分类、GUI 配置、Ren'Py 脚本生成、Web 构建状态和前端页面等需求表述，使 `## 3 功能需求` 与 controller/entity/service/frontend API 基本一致。

## 2026-05-31

- 导出构建会优先使用 Ren'Py SDK 的 `gui/game` 模板生成 `gui.rpy`、`screens.rpy`、`gui/*`，只有用户改过颜色、字体、图片时才写 `z_ai_gui_overrides.rpy`。
- GUI 默认值调整为 Ren'Py 新建项目风格，未自定义时保持 Ren'Py 原生启动 GUI 与界面布局。
- GUI 重置现在会删除项目自定义配置，并恢复为 Ren'Py SDK 默认配置。
- Web 构建前会清理项目构建目录，避免旧的 GUI、脚本或缓存文件影响新构建。
- 构建流程会先用 Ren'Py 编译生成标准 GUI 资源，再移除临时 `guisupport.rpy` 和 `.rpyc` 后进行 Web 打包。
- 新增项目封面图字段；GUI 设置页可选择资源库背景图作为封面，也可以 AI 生成封面图。
- 项目封面会作为 Ren'Py 启动/主菜单封面使用；如果 GUI 主菜单背景未单独设置，导出时会自动回退使用项目封面。
- AI 生成背景图接口会把生成图片下载到 `/uploads/generated/images/{projectId}` 并保存为项目背景资源，避免只保存临时 URL。
- 项目列表卡片会优先展示项目封面，并提供“封面”入口跳转到 GUI 设置。
- 修复深色页面中 Element Plus 输入框、数字步进器、下拉框的低对比问题，避免白色控件里白色文字不可见。
