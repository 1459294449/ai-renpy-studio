# AI Ren'Py Studio — 问题诊断与知识文档

> 本文档总结了项目代码审查中发现的关键问题，并为每个问题给出了原理解释、修复方案和学习要点。

---

## 1. 全局认证过滤器缺失 & 用户只能操作自己的项目

### 现状

项目没有使用 Spring Security，也没有自定义 Filter。认证逻辑**散落在各个 Controller 中**，手动解析 `Authorization` header：

```java
// ProjectController.java — 只有 getProjects 和 createProject 检查了 token
if (authHeader == null || !authHeader.startsWith("Bearer ")) {
    return ResponseEntity.status(401).body(Map.of("error", "未登录"));
}
```

而以下端点**完全没有鉴权**，任何人（甚至未登录）都可以调用：

| 端点 | 风险 |
|------|------|
| `GET /api/projects/{id}` | 任何人可查看任意项目 |
| `PUT /api/projects/{id}` | 任何人可修改任意项目 |
| `DELETE /api/projects/{id}` | 任何人可删除任意项目 |
| 所有 `/api/nodes/*` | 无认证 |
| 所有 `/api/choices/*` | 无认证 |
| 所有 `/api/assets/*` | 无认证 |
| 所有 `/api/characters/*` | 无认证 |

即使有 token 检查的端点（如 `getProjects`），也**没有校验"这个项目是否属于当前用户"**。例如用户 A 可以直接调用 `PUT /api/projects/5` 修改用户 B 的项目。

### 修复方案

编写一个全局 JWT 认证过滤器（`JwtAuthFilter`），在所有 `/api/**` 请求到达 Controller 之前统一完成认证，并把当前用户信息注入请求上下文：

```
客户端请求
  → JwtAuthFilter（校验 token，提取 userId/role，放入 request attribute）
    → Controller（从 request attribute 取 userId，无需再手动解析 header）
```

**关键步骤：**

1. 创建 `JwtAuthFilter implements jakarta.servlet.Filter`
2. 白名单放行 `/api/auth/login`、`/api/auth/register`、`/h2-console` 等公开接口
3. 其它请求：解析 `Bearer token` → 调用 `JwtUtil` 验证 → 将 `userId` 和 `role` 存入 `request.setAttribute("userId", ...)`
4. 在 `WebMvcConfig` 或新的配置类中注册该 Filter
5. Controller 中通过 `request.getAttribute("userId")` 获取当前用户

**权限校验——确保用户只能操作自己的项目：**

在 `ProjectServiceImpl` 等 Service 层加入所有权检查：

```java
public Project findByIdForUser(Long projectId, Long userId, String role) {
    Project project = projectRepository.findById(projectId).orElse(null);
    if (project == null) throw new RuntimeException("项目不存在");
    // 管理员可以访问所有项目，普通用户只能访问自己的
    if (!"ADMIN".equals(role) && !project.getOwnerId().equals(userId)) {
        throw new RuntimeException("无权访问该项目");
    }
    return project;
}
```

Node、Choice、Asset、Character 等子资源通过 `projectId` 关联，同样需要先校验项目归属。

### 学习要点

- **过滤器（Filter）** 是 Servlet 规范提供的拦截机制，在请求到达 Controller 之前执行，适合做认证、日志、CORS 等横切逻辑。
- **Spring Security** 是更完整的方案（提供 FilterChain、角色注解 `@PreAuthorize` 等），但对小项目来说手写一个 Filter 已经足够。
- **权限 = 认证 + 授权**。认证是"你是谁"（JWT token），授权是"你能做什么"（只能操作自己的项目）。两者缺一不可。

---

## 2. 单文件过大，职责不清

### 现状

| 文件 | 大小 | 行数约 | 核心问题 |
|------|------|--------|----------|
| `CharacterController.java` | 39KB | 920行 | 包含 HTTP 请求调用 DashScope API、图片下载、图片裁剪、表情合集处理等全部逻辑 |
| `AssetController.java` | 39KB | ~900行 | 包含文件上传、AI 生成图片、AI 生成音乐、文件存储等全部逻辑 |
| `RenpyWebBuildServiceImpl.java` | 46KB | 1092行 | 包含脚本生成、GUI 配置、文件拷贝、进程调用、状态管理等全部构建逻辑 |
| `ProjectEditorView.vue` | 71KB | 2340行 | 节点编辑器的全部 UI、状态、交互逻辑集中在一个组件 |
| `HomeView.vue` | 46KB | ~1500行 | 首页 3D 动画、介绍内容、样式全部在一个文件 |

### 修复方案

核心原则：**单一职责原则（SRP）**——每个类/组件只做一件事。

#### 后端拆分思路

以 `CharacterController.java` 为例，当前它同时做了：
- 角色 CRUD（应该在 Controller）
- 调用 DashScope 生成图片（应该在独立的 AI Service）
- 下载远程图片到本地（应该在 FileStorageService）
- 裁剪图片、处理表情合集（应该在 ImageProcessingService）

拆分后的结构：

```
controller/
  CharacterController.java      ← 只做 HTTP 入口，参数校验，调用 Service
service/
  CharacterService.java          ← 角色业务逻辑
  DashScopeImageService.java     ← 封装 DashScope 图像生成 API
  FileStorageService.java        ← 文件下载、存储、路径管理
  ImageProcessingService.java    ← 图片裁剪、表情合集处理
```

**好处：**
- 每个类 100-200 行，易读易维护
- `DashScopeImageService` 可以被多个 Controller 复用
- 测试时可以单独 mock 某一层

#### 前端拆分思路

以 `ProjectEditorView.vue`（71KB）为例，拆分成多个子组件：

```
views/
  ProjectEditorView.vue          ← 主容器，组合子组件
components/editor/
  EditorToolbar.vue              ← 顶部工具栏
  NodeFlowCanvas.vue             ← 节点画布区域
  NodeDetailDrawer.vue           ← 右侧节点详情抽屉
  NodeBlockEditor.vue            ← 单个内容块编辑器
  ScriptPreviewDialog.vue        ← 脚本预览弹窗
  VnPlayerDialog.vue             ← 游戏预览弹窗
```

拆分时把 `<template>` 中的独立区域连同对应的方法、状态一起提取到子组件，通过 `props` 和 `emit` 通信。

### 学习要点

- **Controller 层**应该只做：接收请求 → 调用 Service → 返回响应。不应包含业务逻辑。
- **Service 层**做业务逻辑和编排。如果一个 Service 超过 300 行，考虑拆成多个更专注的 Service。
- **Vue 组件**超过 500 行就应该考虑拆分。判断标准：`<template>` 中的独立区域、可复用的 UI 片段。
- 拆分不是一次性重构，可以**逐步提取**：先把最独立的部分（如图片处理、文件存储）提取出去。

---

## 3. 异步构建用裸线程

### 现状

```java
// RenpyWebBuildServiceImpl.java:75
new Thread(() -> {
    try {
        doBuild(projectId);
    } catch (Exception e) {
        // 更新状态为 FAILED
    }
}).start();
```

用户点击"在线运行"时，后端需要调用 Ren'Py SDK 进行构建，这个过程可能耗时几十秒。为了不阻塞 HTTP 响应，代码用 `new Thread()` 开了一个新线程在后台执行构建。

### 问题是什么？

**`new Thread()` 叫"裸线程"**，意思是直接创建了一个不受管理的操作系统线程。它的问题：

| 问题 | 说明 |
|------|------|
| **无数量控制** | 如果用户连续点击 10 次构建，就会同时创建 10 个线程。如果 100 个用户同时操作，就是 100 个线程，可能耗尽系统资源 |
| **异常不可追踪** | 线程内的异常只会被 `catch` 吞掉，无法被全局异常处理器捕获，也不会记录到日志框架中 |
| **无法取消/监控** | 没有办法知道当前有多少构建任务在运行、排队、失败 |
| **生命周期不受 Spring 管理** | 应用关闭时，这些裸线程不会被优雅终止，可能导致数据损坏 |

### 修复方案

使用 Spring 的 `@Async` 注解 + 线程池：

**第一步：启用异步支持**
```java
@Configuration
@EnableAsync
public class AsyncConfig {
    @Bean("buildExecutor")
    public Executor buildExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);       // 常驻 2 个线程
        executor.setMaxPoolSize(4);        // 最多 4 个线程
        executor.setQueueCapacity(10);     // 排队队列长度 10
        executor.setThreadNamePrefix("renpy-build-");
        executor.initialize();
        return executor;
    }
}
```

**第二步：标记异步方法**
```java
@Async("buildExecutor")
public void buildWebVersionAsync(Long projectId) {
    try {
        doBuild(projectId);
    } catch (Exception e) {
        log.error("构建失败: projectId={}", projectId, e);
        // 更新状态
    }
}
```

**效果：**
- 最多同时运行 4 个构建任务，多余的自动排队
- Spring 管理线程生命周期，应用关闭时优雅等待
- 线程名带前缀 `renpy-build-`，日志中一眼能看到
- 异常可以被 Spring AOP 或日志框架统一处理

### 学习要点

- **线程池**是管理并发任务的标准做法。你不需要自己创建线程，只需要把任务提交给线程池，它负责分配线程、排队、回收。
- 可以理解为餐厅服务员：`new Thread()` 相当于来一桌客人就雇一个服务员，`ThreadPool` 相当于固定 4 个服务员轮流服务。
- `@Async` 是 Spring 对线程池的便捷封装，只需一个注解就能让方法在线程池中异步执行。

---

## 4. ChoiceController 的 update 实际调用 create

### 问题定位

```java
// ChoiceController.java:37-42
@PutMapping("/choices/{id}")
public ResponseEntity<?> updateChoice(@PathVariable Long id, @RequestBody Choice choice) {
    choice.setId(id);
    Choice saved = choiceService.create(choice.getProjectId(), choice);  // ← 调用了 create 而非 update
    return ResponseEntity.ok(saved);
}
```

用户在编辑器中修改一个选项（比如改选项文本），前端发送 `PUT /api/choices/5`，期望更新 id=5 的选项。但 Controller 调用的是 `choiceService.create()`。

### 实际严重程度：中低

看 `ChoiceServiceImpl.create()` 的实现：

```java
public Choice create(Long projectId, Choice choice) {
    choice.setProjectId(projectId);
    return choiceRepository.save(choice);  // JPA 的 save()
}
```

JPA 的 `save()` 方法会检查实体是否有 id：
- **有 id** → 执行 `UPDATE`（合并到已有记录）
- **没有 id** → 执行 `INSERT`（创建新记录）

因为 Controller 里先执行了 `choice.setId(id)`，所以 JPA 实际上**会执行 UPDATE**，功能碰巧是对的。

**但问题在于：**

1. **语义混乱**：`create` 方法名暗示"创建新记录"，读代码的人会误以为每次更新都会创建一条新选项。
2. **缺少 update 专用逻辑**：正规的 update 应该先查出旧记录（如果不存在返回 404），再合并字段，最后保存。当前实现如果前端漏传了某个字段（如 `sourceNodeId`），会把旧值覆盖为 `null`。
3. **接口无 update 方法**：`ChoiceService` 接口只有 `create` 和 `delete`，连 `update` 方法都没有定义。

### 在应用中体现的位置

当用户在节点编辑器中修改一个分支选项的文本，前端调用 `PUT /api/choices/{id}`。如果前端传了完整的 Choice 对象（包含所有字段），功能正常。如果前端只传了被修改的字段，其他字段会被覆盖为 null。

### 修复方案

在 `ChoiceService` 接口添加 `update` 方法，实现中先查旧记录再合并：

```java
// ChoiceService 接口
Choice update(Long id, Choice choice);

// ChoiceServiceImpl 实现
@Override
public Choice update(Long id, Choice choice) {
    Choice existing = choiceRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("选项不存在"));
    if (choice.getChoiceText() != null) existing.setChoiceText(choice.getChoiceText());
    if (choice.getTargetNodeId() != null) existing.setTargetNodeId(choice.getTargetNodeId());
    if (choice.getSortOrder() != null) existing.setSortOrder(choice.getSortOrder());
    return choiceRepository.save(existing);
}

// ChoiceController
@PutMapping("/choices/{id}")
public ResponseEntity<?> updateChoice(@PathVariable Long id, @RequestBody Choice choice) {
    return ResponseEntity.ok(choiceService.update(id, choice));
}
```

### 学习要点

- JPA 的 `save()` 是"存在就更新、不存在就插入"的 upsert 操作，所以即使调错了方法也没崩。但**方法语义要清晰**，`create` 就是创建，`update` 就是更新。
- **部分更新（Partial Update）**是 REST API 的常见需求：客户端只传修改的字段，后端合并到旧记录上。如果直接 `save(newEntity)`，未传的字段会变成 null。

---

## 5. 接入 Docker MySQL 并迁移 H2 数据

### 现状

```yaml
# application.yaml
spring:
  datasource:
    url: jdbc:h2:file:./data/ai-renpy-studio;AUTO_SERVER=TRUE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    hibernate:
      ddl-auto: update
```

当前使用 H2 文件数据库，数据存储在 `./data/ai-renpy-studio.mv.db` 文件中。

### 可以迁移到 Docker MySQL，步骤如下：

#### 第一步：启动 MySQL 容器

```bash
docker run -d \
  --name ai-renpy-mysql \
  -e MYSQL_ROOT_PASSWORD=root123 \
  -e MYSQL_DATABASE=ai_renpy_studio \
  -e MYSQL_USER=renpy \
  -e MYSQL_PASSWORD=renpy123 \
  -p 3306:3306 \
  -v ai-renpy-data:/var/lib/mysql \
  mysql:8.0
```

`-v ai-renpy-data:/var/lib/mysql` 会创建 Docker 卷持久化数据，即使容器删除数据也不会丢失。

#### 第二步：添加 MySQL 驱动依赖

在 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

#### 第三步：修改数据库配置

`application.yaml` 改为：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_renpy_studio?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: renpy
    password: renpy123
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
    show-sql: true
```

#### 第四步：迁移现有 H2 数据

由于项目使用 JPA + `ddl-auto: update`，启动后 Hibernate 会自动在 MySQL 中建表。**数据迁移**有两种方式：

**方式 A：H2 导出 SQL → MySQL 导入（推荐）**

1. 启动原来的 H2 版本，访问 `http://localhost:8081/h2-console`
2. 连接参数：JDBC URL = `jdbc:h2:file:./data/ai-renpy-studio`，用户名 `sa`，密码空
3. 执行 `SCRIPT TO 'D:/export.sql'`，H2 会导出所有建表和数据语句
4. 用文本编辑器打开 `export.sql`，做以下替换适配 MySQL 语法：
   - `IDENTITY` → `AUTO_INCREMENT`
   - `CLOB` → `TEXT`
   - `BOOLEAN` → `TINYINT(1)`
   - 删除 H2 特有的 `CREATE SCHEMA` 等语句
5. 连接 MySQL 执行修改后的 SQL：`mysql -u renpy -p ai_renpy_studio < export.sql`

**方式 B：写一次性迁移脚本**

如果数据量不大（用户数、项目数较少），最简单的办法是：
1. 切换到 MySQL 配置
2. 启动应用（Hibernate 自动建表）
3. 通过应用界面重新创建数据

**方式 C：保留双数据源（开发用 H2，生产用 MySQL）**

使用 Spring Profile：

```yaml
# application.yaml（公共配置）
spring:
  profiles:
    active: dev

---
# application-dev.yaml（H2 开发环境）
spring:
  datasource:
    url: jdbc:h2:file:./data/ai-renpy-studio;AUTO_SERVER=TRUE
    driver-class-name: org.h2.Driver

---
# application-prod.yaml（MySQL 生产环境）
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_renpy_studio
    driver-class-name: com.mysql.cj.jdbc.Driver
```

启动时通过 `--spring.profiles.active=prod` 切换。

#### 常用维护 SQL：更新管理员项目 1 简介

当 MySQL 容器已经启动，并且数据库配置为：

- 数据库：`ai_renpy_studio`
- 用户名：`renpy`
- 密码：`renpy123`
- 端口：`localhost:3306`

可以在项目根目录或任意 PowerShell 终端执行：

```powershell
mysql -h localhost -P 3306 -u renpy -prenpy123 ai_renpy_studio -e "UPDATE projects SET description='在放学后的旧校舍中，主角将与神秘少女相遇，少女又有什么故事呢，校园传闻背后的真相究竟是什么？', updated_at=NOW() WHERE id=1; SELECT id, name, description FROM projects WHERE id=1;"
```

如果使用 Docker 容器内的 MySQL 客户端，可以执行：

```powershell
docker exec -it ai-renpy-mysql mysql -u renpy -prenpy123 ai_renpy_studio -e "UPDATE projects SET description='在放学后的旧校舍中，主角将与神秘少女相遇，少女又有什么故事呢，校园传闻背后的真相究竟是什么？', updated_at=NOW() WHERE id=1; SELECT id, name, description FROM projects WHERE id=1;"
```

### 学习要点

- **H2** 是嵌入式数据库，适合开发和测试，不需要安装服务器。但它是单进程访问，不适合多实例部署。
- **MySQL** 是独立的数据库服务器，支持多连接、事务隔离、备份恢复，适合生产环境。
- **Docker** 的好处是环境一致性：`docker run` 一条命令就有一个干净的 MySQL 实例，不需要在 Windows 上安装 MySQL。
- **`ddl-auto: update`** 让 Hibernate 自动根据 Entity 类创建/更新表结构，迁移数据库引擎时表结构会自动处理，只需要迁移数据本身。
- 生产环境建议把 `ddl-auto` 改为 `validate`（只校验不修改），用 Flyway 或 Liquibase 管理数据库版本。

---

## 6. 无分页 — 概念解释与示例

### 什么是分页？

当前项目的列表接口是这样的：

```java
// NodeController.java
@GetMapping("/nodes/project/{projectId}")
public ResponseEntity<?> getNodes(@PathVariable Long projectId) {
    List<Node> nodes = nodeService.findByProjectId(projectId);
    return ResponseEntity.ok(nodes);  // 一次性返回所有节点
}
```

它会把项目下的**所有节点一次性查出来返回给前端**。

### 为什么是问题？举个例子

假设一个项目有 500 个节点，每个节点包含对白文本、角色引用、背景图路径、语音路径等数据：

- **没有分页**：前端请求 `GET /api/nodes/project/1`，后端查出 500 条记录，序列化成 JSON 可能有 2-5MB，浏览器一次性接收并渲染。
  - 数据库：一条 SQL 查 500 行 → 占用大量内存
  - 网络：一个 HTTP 响应传输 2-5MB JSON → 用户等待几秒
  - 前端：一次性渲染 500 个节点卡片 → 界面卡顿

- **有分页**：前端请求 `GET /api/nodes/project/1?page=0&size=20`，后端只查第 1 页的 20 条。
  - 数据库：`SELECT ... LIMIT 20 OFFSET 0` → 快速返回
  - 网络：JSON 只有 100KB → 秒级响应
  - 前端：只渲染 20 个节点 → 流畅
  - 用户翻到第 2 页时再请求 `?page=1&size=20`

### 具体对比

```
不分页的请求：
GET /api/nodes/project/1
响应：[节点1, 节点2, 节点3, ... 节点500]  ← 一次全部返回

分页的请求：
GET /api/nodes/project/1?page=0&size=20
响应：{
  "content": [节点1, 节点2, ... 节点20],  ← 只返回第 1 页
  "totalElements": 500,                    ← 告诉前端总共有多少条
  "totalPages": 25,                        ← 总共有多少页
  "number": 0                              ← 当前是第几页
}
```

### 修复方案

Spring Data JPA 内置了分页支持，只需：

**Repository：**
```java
public interface NodeRepository extends JpaRepository<Node, Long> {
    Page<Node> findByProjectId(Long projectId, Pageable pageable);
}
```

**Controller：**
```java
@GetMapping("/nodes/project/{projectId}")
public ResponseEntity<?> getNodes(
        @PathVariable Long projectId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    Page<Node> nodes = nodeService.findByProjectId(projectId, PageRequest.of(page, size));
    return ResponseEntity.ok(nodes);
}
```

前端使用 Element Plus 的 `<el-pagination>` 组件配合翻页。

### 当前项目是否急需？

如果项目数据量小（每个项目几十个节点、几个角色），分页优先级不高。但如果节点数量或资源数量可能超过 100，就建议加上。**资源库（Asset）最需要分页**，因为图片、音频文件数量增长最快。

### 学习要点

- **分页的本质**是把"一次查全部"变成"每次查一小部分"，减少数据库压力、网络传输量和前端渲染量。
- Spring Data JPA 的 `Pageable` 和 `Page<T>` 是标准的分页抽象，几乎零成本接入。
- 前端配合分页组件（如 `el-pagination`）即可实现翻页 UI。
- 除了分页，还可以考虑**搜索/筛选**（如按资源类型筛选、按名称搜索），进一步减少返回数据量。

---

## 7. Hibernate 是什么？

### 概念

**Hibernate** 是 Java 生态中最流行的 **ORM（Object-Relational Mapping，对象关系映射）** 框架。它的作用是：把 Java 对象自动映射到数据库表，让开发者用面向对象的方式操作数据库，而不需要手写大量 SQL。

在本项目中，我们使用的是 **Spring Data JPA**，它底层默认就是 Hibernate。

### 核心思想

| 概念 | Java 侧 | 数据库侧 |
|------|---------|----------|
| Entity 类 | `@Entity class Project` | `PROJECT` 表 |
| 类的字段 | `private String name` | `NAME` 列 |
| 对象实例 | `new Project("我的游戏")` | 表中的一行记录 |
| Repository 方法 | `projectRepository.save(project)` | `INSERT INTO` 或 `UPDATE` |
| 查询方法 | `findByOwnerId(userId)` | `SELECT * FROM project WHERE owner_id = ?` |

### 在本项目中的体现

```java
// Entity — 一个类对应一张表
@Entity
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Long ownerId;
    // ...
}

// Repository — 只需声明接口，Hibernate 自动生成 SQL
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwnerId(Long ownerId);  // 自动翻译为 WHERE owner_id = ?
}

// 使用 — 不需要写任何 SQL
projectRepository.save(project);           // INSERT 或 UPDATE
projectRepository.findById(1L);            // SELECT WHERE id = 1
projectRepository.deleteById(1L);          // DELETE WHERE id = 1
```

### ddl-auto 配置

在 `application.yaml` 中：

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

`ddl-auto` 控制 Hibernate 如何管理表结构：

| 值 | 行为 | 适用场景 |
|---|---|---|
| `update` | 启动时对比 Entity 和现有表，自动新增列/表（不删除） | 开发环境（当前使用） |
| `create` | 每次启动都删表重建 | 测试环境 |
| `create-drop` | 启动时建表，关闭时删表 | 单元测试 |
| `validate` | 只校验 Entity 和表是否匹配，不修改 | 生产环境 |
| `none` | 什么都不做 | 生产环境（手动管理） |

### Hibernate 的优缺点

**优点：**
- 不用写 SQL，开发效率高
- 自动建表/改表，快速迭代
- 数据库无关：换 H2 / MySQL / PostgreSQL 只改配置，代码不动
- 缓存、懒加载、事务管理等高级特性内置

**缺点：**
- 复杂查询性能不如手写 SQL
- 自动生成的 SQL 可能不够优化
- `ddl-auto: update` 在生产环境可能导致意外表结构变更（应使用 Flyway/Liquibase 管理迁移）

### 本项目中 Hibernate 做了什么

1. **启动时自动建表** — 我们从来没有写过 `CREATE TABLE`，所有表（`users`、`project`、`node`、`choice`、`asset`、`character` 等）都是 Hibernate 根据 `@Entity` 类自动创建的
2. **save() = 智能 upsert** — `repository.save(entity)` 时，如果 `id == null` 执行 INSERT，如果 `id != null` 执行 UPDATE（这也是为什么 Choice 的 bug "碰巧能用"）
3. **方法名自动查询** — `findByProjectId`、`findByOwnerId` 这些方法我们只声明了接口，Hibernate 解析方法名自动生成 SQL
4. **切换数据库零代码改动** — 从 H2 迁移到 MySQL 时，只需要改 `application.yaml` 的连接信息，所有 Java 代码不需要任何修改

---

## 8. Docker Compose 一键部署 — 详解

### 什么是 Docker Compose？

**Docker** 把一个应用打包成"容器"——一个隔离的、自包含的运行环境。  
**Docker Compose** 则是用一个 YAML 文件同时定义和管理**多个容器**，用一条命令 `docker compose up` 启动整个系统。

对于本项目，"整个系统"= 前端（Vue）+ 后端（Spring Boot）+ 数据库（MySQL）。

### docker-compose.yml 示例

```yaml
version: '3.8'
services:
  # ───────── 数据库 ─────────
  mysql:
    image: mysql:8.0
    container_name: renpy-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: ai_renpy_studio
      MYSQL_USER: renpy
      MYSQL_PASSWORD: renpy123
    volumes:
      - mysql-data:/var/lib/mysql       # 数据持久化
    ports:
      - "3306:3306"
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      retries: 5

  # ───────── 后端 ─────────
  backend:
    build: .                            # 使用项目根目录的 Dockerfile
    container_name: renpy-backend
    depends_on:
      mysql:
        condition: service_healthy      # 等 MySQL 就绪后再启动
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/ai_renpy_studio?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
      SPRING_DATASOURCE_USERNAME: renpy
      SPRING_DATASOURCE_PASSWORD: renpy123
      DASHSCOPE_API_KEY: ${DASHSCOPE_API_KEY}
      MINIMAX_API_KEY: ${MINIMAX_API_KEY}
    ports:
      - "8081:8081"
    volumes:
      - upload-data:/app/data/uploads   # 上传文件持久化

  # ───────── 前端 ─────────
  frontend:
    build: ./frontend                   # 使用 frontend/ 下的 Dockerfile
    container_name: renpy-frontend
    depends_on:
      - backend
    ports:
      - "80:80"                         # 用户通过 80 端口访问

# ───────── 数据卷（持久化存储）─────────
volumes:
  mysql-data:       # MySQL 数据文件
  upload-data:      # 用户上传的图片/音频
```

### 关键概念逐行解读

| 配置项 | 作用 |
|--------|------|
| `image: mysql:8.0` | 直接使用 Docker Hub 上的官方 MySQL 8.0 镜像 |
| `build: .` | 根据当前目录的 `Dockerfile` 构建镜像（后端） |
| `depends_on` + `condition` | 定义启动顺序：MySQL 健康 → 后端 → 前端 |
| `environment` | 注入环境变量，后端通过 Spring 的 `${SPRING_DATASOURCE_URL}` 读取 |
| `volumes` | 数据持久化——容器删了重建，数据还在 |
| `ports: "8081:8081"` | 宿主机端口:容器内端口 映射 |
| `healthcheck` | 定期检查 MySQL 是否真正可用，避免后端连接失败 |

### 为什么用 Docker Compose？（6 大优势）

#### 优势 1：一条命令启动整个项目

```bash
docker compose up -d
```

不需要：
- ❌ 先开 MySQL → 等它启动 → 再开后端 → 再开前端
- ❌ 记住每个服务的启动命令和参数
- ✅ 一条命令，自动按依赖顺序启动所有服务

#### 优势 2：环境一致性，消灭"在我电脑上能跑"

| 传统方式 | Docker Compose |
|----------|---------------|
| 同学 A 用 JDK 17，同学 B 用 JDK 21，行为不同 | 镜像中锁定 JDK 版本，所有人一致 |
| 有人 MySQL 5.7，有人 8.0，SQL 兼容问题 | 统一 `mysql:8.0` |
| Node 18 vs Node 20，打包结果可能不同 | Dockerfile 中指定 `node:18-alpine` |

#### 优势 3：项目整体迁移极其简单

迁移到新电脑/服务器只需：

1. `git clone` 拿到代码
2. 恢复数据卷（一条 tar 命令）
3. `docker compose up -d`

不再需要在新机器上：装 JDK、装 Node、装 MySQL、配环境变量、导入数据库……

#### 优势 4：数据库数据安全持久

```yaml
volumes:
  - mysql-data:/var/lib/mysql
```

这意味着：
- 容器被删除、重建、升级 → 数据**不丢失**
- 数据存储在 Docker 管理的 Volume 中，独立于容器生命周期
- 备份只需：`docker run --rm -v mysql-data:/data -v /backup:/backup alpine tar czf /backup/db.tar.gz /data`

#### 优势 5：服务间网络自动打通

Docker Compose 自动创建一个虚拟网络，所有 services 可以**通过服务名互相访问**：

```
后端连数据库：jdbc:mysql://mysql:3306/ai_renpy_studio
                          ↑ 这里的 "mysql" 就是 services 中定义的名字
前端代理后端：proxy_pass http://backend:8081
```

不需要知道 IP 地址，不需要配 hosts 文件，容器重启 IP 变了也没关系。

#### 优势 6：生产部署与开发环境统一

同一个 `docker-compose.yml`（或稍作覆盖）可以用于：
- 本地开发：`docker compose up`
- CI/CD 测试：GitHub Actions 中直接跑
- 生产服务器：`docker compose -f docker-compose.prod.yml up -d`

### 完整迁移/部署操作流程

```
┌─────────────────────────────────────────────────────┐
│ 开发阶段（你的电脑）                                   │
│                                                     │
│  1. 写代码 → git push                                │
│  2. docker compose up 本地测试                       │
│  3. 备份：docker compose exec mysql mysqldump ...    │
└─────────────────────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────┐
│ 部署阶段（服务器/新电脑）                              │
│                                                     │
│  1. git clone                                       │
│  2. 创建 .env 文件（API Keys）                       │
│  3. docker compose up -d                            │
│  4. 导入备份数据（如果有）                             │
│  5. 完成！浏览器访问 http://服务器IP                    │
└─────────────────────────────────────────────────────┘
```

### 与不用 Docker 的对比

| 维度 | 不用 Docker | Docker Compose |
|------|-------------|----------------|
| **首次搭建** | 装 JDK + Node + MySQL + 配环境变量（30分钟+） | 装 Docker，`docker compose up`（5分钟） |
| **换电脑** | 重新装所有东西 | git clone + docker compose up |
| **团队协作** | "你先装这个，再配那个，版本要对…" | "装个 Docker 就行" |
| **数据安全** | H2 文件删了就没了 | Volume 持久化 + 一键备份 |
| **部署上线** | 手动在服务器上装环境、配置 | 同一个 compose 文件直接用 |
| **版本冲突** | 可能出现 | 不可能，镜像锁死版本 |

### 学习要点

- **Docker 镜像（Image）** = 打包好的应用快照，只读
- **Docker 容器（Container）** = 镜像的运行实例，可以有多个
- **Docker Volume** = 持久化存储，独立于容器生命周期
- **Docker Compose** = 多容器编排工具，用 YAML 描述整个系统架构
- **Dockerfile** = 构建镜像的"菜谱"，定义如何从源码打包成镜像

### 镜像复用 vs 容器隔离

**多个项目用同一个镜像，不需要重复下载。**

```
mysql:8.0 镜像（本地只有一份）
       │
       ├──► ai-renpy-mysql 容器（本项目，端口 3306，数据卷 ai-renpy-data）
       ├──► my-blog-mysql  容器（其他项目，端口 3307，数据卷 my-blog-data）
       └──► shop-mysql     容器（其他项目，端口 3308，数据卷 shop-data）
```

- **镜像（Image）**：只下载一次，存在本地缓存，所有项目共用，不占额外空间
- **容器（Container）**：每个项目单独 `docker run` 创建，互相隔离
- **数据（Volume）**：每个容器挂载各自的数据卷，数据完全独立，互不干扰
- **端口**：宿主机端口不能冲突，不同容器要映射到不同端口（如 3306、3307）

新项目启动 MySQL，不需要重新拉取镜像：

```powershell
docker run -d --name my-blog-mysql -p 3307:3306 -v my-blog-data:/var/lib/mysql mysql:8.0
```

Docker 检测到本地已有 `mysql:8.0`，会直接使用，不再下载。

### Docker 启动排查：daemon 未运行

执行 `docker run` 时报以下错误：

```
failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine
check if the path is correct and if the daemon is running
```

**原因**：Docker Desktop 没有启动。

**排查步骤**：

1. 确认是否已安装 Docker Desktop：
   ```powershell
   docker --version
   ```
   - 报"找不到命令" → 未安装，前往 https://www.docker.com/products/docker-desktop/ 下载
   - 能显示版本号 → 已安装，只是没启动

2. 启动 Docker Desktop：在开始菜单搜索 **Docker Desktop** 并打开，等右下角托盘鲸鱼图标稳定（约 30 秒~1 分钟）

3. 验证引擎就绪：
   ```powershell
   docker info
   ```
   能正常输出系统信息（而不是连接报错）即可

4. 重新执行原来的 `docker run` 命令

**常见附加问题**：
- WSL2 未启用 → 按弹窗提示安装，或管理员运行 `wsl --update`
- CPU 虚拟化未开启 → 进 BIOS 开启 Intel VT-x / AMD-V

### 拉取镜像时提示 "Unable to find image locally"

```
Unable to find image 'mysql:8.0' locally
```

这是**正常提示，不是错误**。表示本地没有这个镜像，Docker 会自动从 Docker Hub 下载（约 400-600 MB，一次性）。下载完成后输出：

```
Status: Downloaded newer image for mysql:8.0
<容器ID>
```

说明容器已启动成功。之后再用相同镜像时不再下载。

如果下载速度慢，可在 **Docker Desktop → Settings → Docker Engine** 配置国内镜像加速：

```json
{
  "registry-mirrors": ["https://docker.mirrors.ustc.edu.cn"]
}
```

---

## 9. 项目命名与构建环境知识点

### 为什么项目命名不是一个地方改完就结束？

一个 Java/Spring Boot 项目的“名字”其实分布在多个层级，它们作用不同：

| 层级 | 位置 | 作用 |
|------|------|------|
| 文件夹名 | 本地项目目录 | 决定本地路径、IDE 打开目录、通常也影响 GitHub 仓库名 |
| GitHub 仓库名 | GitHub Repository | 决定远程仓库 URL、项目对外展示名称 |
| Maven `artifactId` | `pom.xml` | 决定构建产物名、Maven 模块识别、依赖坐标 |
| Maven `groupId` | `pom.xml` | 表示组织或包归属，通常使用域名反写 |
| Maven `version` | `pom.xml` | 表示当前项目版本 |
| IDEA 模块名 | IntelliJ IDEA 项目配置 | 决定 IDE 内部显示和运行配置引用 |
| Java 包名 | Java 文件顶部的 `package` 声明 | 决定源码命名空间和类的完整路径 |
| Spring Boot 主类 | `MainApplication.java` | 决定后端应用从哪个类启动 |

这些名字可以不完全一样，但长期维护时最好语义一致。否则容易出现类似 `ai-renpy-studio [class10]` 这种新旧名称混杂的状态，导致文档、运行配置、构建产物和代码包路径难以理解。

### Maven 坐标是什么？

Maven 用 `groupId + artifactId + version` 唯一标识一个项目或依赖：

```xml
<groupId>cn.edu.cuc</groupId>
<artifactId>ai-renpy-studio</artifactId>
<version>0.0.1-SNAPSHOT</version>
```

含义如下：

- **`groupId`**：组织或域名反写，例如 `cn.edu.cuc`
- **`artifactId`**：具体项目名或模块名，例如 `ai-renpy-studio`
- **`version`**：版本号，例如 `0.0.1-SNAPSHOT`

把 `artifactId` 从旧的 `class10` 改成 `ai-renpy-studio` 很重要，因为它会影响：

- Maven 构建产物名称
- IDEA Maven 模块导入结果
- 项目对外识别
- 日志和构建输出中显示的项目坐标

### GitHub 仓库命名建议

GitHub 仓库名适合使用：

- 英文
- 小写
- 短小清晰
- 单词之间用连字符 `-` 分隔

例如：

```text
ai-renpy-studio
```

这种命名比中文长目录或 `class10` 更适合：

- URL
- 命令行操作
- 文档引用
- 依赖坐标
- 开源展示

### Maven Wrapper 是什么？

项目根目录中的：

```text
mvnw
mvnw.cmd
.mvn/
```

就是 **Maven Wrapper**。

它的作用是：即使电脑没有全局安装 Maven，也可以使用项目自带的 Maven 启动器来编译和运行项目。

Windows 下推荐使用：

```powershell
.\mvnw.cmd clean compile
```

而不是：

```powershell
mvn clean compile
```

区别如下：

| 命令 | 来源 | 特点 |
|------|------|------|
| `mvn` | 系统全局 Maven | 依赖本机是否安装 Maven、PATH 是否配置正确 |
| `mvnw.cmd` | 项目自带 Wrapper | 更稳定，团队成员即使没装 Maven 也能编译 |

本项目当前环境中 `mvn` 不一定可用，但 `.\mvnw.cmd clean compile` 可用，所以后端构建应优先使用 Maven Wrapper。

### JDK 版本为什么会影响构建？

本项目的 `pom.xml` 使用 Maven Enforcer 要求 **JDK 17 或更高版本**。这是为了保证：

- Spring Boot 版本兼容
- Java 编译参数正确
- 依赖生态在正确的 Java 版本上运行
- 避免用过旧 JDK 编译导致运行期问题

如果命令行仍然指向 JDK 8，执行 Maven 编译时会失败。这不是代码错误，而是构建系统主动阻止了错误环境继续编译。

### JAVA_HOME、Path 和 where java

Windows 上 Java 版本由两个关键环境变量影响：

| 配置 | 作用 |
|------|------|
| `JAVA_HOME` | 指向默认 JDK 安装目录 |
| `Path` | 决定命令行输入 `java` 时优先找到哪个 `java.exe` |

即使电脑安装了多个 JDK，只要 `Path` 里 JDK 8 排在前面，`java -version` 仍然会显示 Java 8。

可以用下面命令检查当前优先使用哪个 Java：

```powershell
where java
java -version
```

`where java` 输出列表中的第一条最关键：

- 如果第一条是 `D:\Program Files\Java\jdk1.8.0_361\bin\java.exe`，说明系统仍优先使用 Java 8
- 如果第一条是 `C:\Users\Mark Chin\.jdks\openjdk-26.0.1\bin\java.exe`，说明 JDK 26 已成为当前命令行优先 Java

### 临时切换 Java 版本

在 PowerShell 中可以临时设置：

```powershell
$env:JAVA_HOME = "C:\Users\Mark Chin\.jdks\openjdk-26.0.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean compile
```

这种方式只影响当前 PowerShell 窗口。关闭窗口后设置会失效。

如果要永久切换，需要在 Windows 环境变量中：

1. 设置 `JAVA_HOME=C:\Users\Mark Chin\.jdks\openjdk-26.0.1`
2. 把 `%JAVA_HOME%\bin` 放到旧 Java 8 路径之前
3. 删除或下移 Oracle Java 8 安装器加入的 `javapath` / `java8path`

### Java 包名修改为什么要谨慎？

Java 包名是源码层面的命名空间，例如：

```java
package cn.edu.cuc.airenpy;
```

如果要修改包名，不能只改文件夹，还要同步修改：

- 每个 Java 文件顶部的 `package` 声明
- 相关 `import`
- Spring Boot 主类路径
- IDEA 运行配置

推荐使用 IDEA 的：

```text
Refactor -> Rename
```

而不是手动改目录。IDEA 的重构工具会同步更新引用，风险更低。

### IDEA 模块名和运行配置

IDEA 模块名不一定等于：

- 文件夹名
- Maven `artifactId`
- Java 包名

因为 IDEA 模块通常是从 Maven 导入的，如果直接在 IDEA 中修改模块名，后续重新导入 Maven 后可能又被覆盖。

所以最终应以：

- `pom.xml`
- Maven 重新导入结果
- Spring Boot 主类

为准。

包名迁移后，旧的 `Class10Application` 运行配置应删除或停用，新的运行配置应指向：

```text
cn.edu.cuc.airenpy.MainApplication
```

否则 IDEA 可能继续尝试运行旧包路径下的类。

### 最终如何验证项目命名和构建环境没问题？

最终标准不是看 IDEA 显示的名称是否“漂亮”，而是看构建是否成功。

本项目验证命令：

```powershell
$env:JAVA_HOME = "C:\Users\Mark Chin\.jdks\openjdk-26.0.1"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean compile
```

如果 Maven Enforcer 检查通过，并输出 `BUILD SUCCESS`，说明：

- JDK 版本满足要求
- Maven 坐标基本正确
- Java 包路径和主类没有破坏后端编译
- 项目命名迁移没有导致源码层面的编译错误

### 学习要点

- 项目名不是单一概念，而是分布在文件夹、GitHub、Maven、IDEA、Java 包名、主类等多个层级。
- Maven 坐标由 `groupId + artifactId + version` 组成，是 Java 项目的重要身份标识。
- 团队项目推荐使用 Maven Wrapper，降低成员本地环境差异。
- JDK 版本不对时，Maven Enforcer 会提前终止构建，这是保护机制，不是代码 bug。
- Windows 上 Java 版本优先级主要看 `Path`，`where java` 的第一条结果最关键。
- 修改 Java 包名应优先使用 IDEA 重构工具，不要只手动改文件夹。
- 最终验证应以 `.\mvnw.cmd clean compile` 是否成功为准。

---

## 10. axios 拦截器（Interceptor）

### 什么是 axios？

**axios** 是前端最常用的 HTTP 请求库，用于从浏览器向后端发起 `GET` / `POST` / `PUT` / `DELETE` 等请求。本项目前端通过 axios 调用所有 `/api/**` 接口。

### 什么是拦截器？

**拦截器（Interceptor）** 是 axios 提供的一种机制，可以在请求**发出之前**或响应**返回之后**统一插入处理逻辑，而不需要在每个接口调用处重复写代码。

分为两类：

| 类型 | 触发时机 | 典型用途 |
|------|----------|----------|
| **请求拦截器** | 请求发出**之前** | 自动加 token、加公共 header、加 loading |
| **响应拦截器** | 响应返回**之后** | 统一错误处理、401 跳登录、统一脱壳数据 |

### 本项目中的实现

文件：`frontend/src/api/index.ts`

```ts
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 90000
})

// 请求拦截器：自动给每个请求加上 token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理 401 未授权
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default api
```

### 逐段解读

**1. 请求拦截器 — 自动携带 token**

```ts
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})
```

- 每次请求发出前，自动从 `localStorage` 读取 token
- 如果有 token，就加到 `Authorization: Bearer <token>` 请求头
- 这样**所有接口都不需要手动传 token**，后端的 `JwtAuthFilter` 就能读到它
- 必须 `return config`，否则请求不会继续发出

**2. 响应拦截器 — 统一处理 401**

```ts
api.interceptors.response.use(
  response => response,            // 成功响应原样返回
  error => {                       // 失败响应统一处理
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)   // 继续把错误抛给调用处
  }
)
```

- 第一个函数处理成功响应，这里原样返回
- 第二个函数处理失败响应：只要后端返回 **401（未授权）**，就清除本地登录信息并强制跳转到登录页
- `return Promise.reject(error)` 让具体调用处仍能 `catch` 到这个错误

### 拦截器的优势

- **集中管理**：token 注入、错误处理只写一次，所有接口共享
- **减少重复代码**：不用在每个 `api.get(...)` 里手动加 header 或判断 401
- **统一用户体验**：任何接口 401，都会自动跳登录页，行为一致

### 踩坑记录：401 拦截器导致首页被强制跳转登录（已修复）

本项目曾出现一个 bug：**未登录访问首页 `/` 时会被自动跳转到 `/login`**。

排查后发现是**前后端联动**导致的：

1. 首页 `HomeView.vue` 挂载时调用了公开接口 `GET /api/assets/gallery`（画廊数据）
2. 后端新增的全局 `JwtAuthFilter` 白名单里**没有**这个接口，于是返回 **401**
3. 前端**响应拦截器**捕获到 401，执行 `window.location.href = '/login'`
4. 结果：用户明明在看首页，却被强制跳走

**修复方式**：把 `/api/assets/gallery` 加入 `JwtAuthFilter` 的白名单 `PUBLIC_PATHS`，让公开接口不再返回 401。

### 学习要点

- **请求拦截器**适合做"出门前的统一准备"，例如加 token。
- **响应拦截器**适合做"回来后的统一收尾"，例如统一错误处理、401 跳登录。
- 响应拦截器中的全局跳转逻辑（如 401 跳 `/login`）很强力，但要小心：**任何一个接口意外返回 401，都会触发跳转**。因此公开接口必须在后端正确放行，否则会引发"页面莫名跳登录"的 bug。
- 拦截器是前端统一鉴权和错误处理的核心位置，排查"自动跳登录""token 没带上"类问题时应优先检查这里。

---

## 附录：修复优先级总结

| 优先级 | 问题 | 修复难度 | 影响范围 |
|--------|------|----------|----------|
| P0 必须修 | Choice update 调用 create | 简单（15 分钟） | 编辑选项可能丢字段 |
| P0 必须修 | 全局认证 + 项目归属校验 | 中等（2-3 小时） | 所有接口的安全性 |
| P1 建议修 | 裸线程改线程池 | 简单（30 分钟） | 构建功能稳定性 |
| P1 建议修 | 密码哈希 + JWT 密钥外置 | 简单（30 分钟） | 用户数据安全 |
| P2 可后续 | 接入 MySQL | 中等（1-2 小时） | 数据持久性 |
| P2 可后续 | 分页 | 中等（每个接口 20 分钟） | 大数据量性能 |
| P3 长期优化 | 单文件拆分 | 较大（逐步进行） | 代码可维护性 |
