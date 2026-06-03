# AI Ren'Py Creator (class10)

> Vue 3 + Spring Boot 4 前后端分离项目，用于创建和编辑 Ren'Py 视觉小说。

---

## 启动方式

```bash
# 后端（端口 8081）
mvn spring-boot:run

# 前端开发服务器（端口 5173，代理 /api → localhost:8081）
cd frontend
npm run dev
```

测试账号：`admin / admin123` 或 `zhangsan / 123456`

---

## 当前项目结构

```
src/main/java/cn/edu/cuc/class10/
├── MainApplication.java              # Spring Boot 主启动类
├── config/
│   ├── JwtUtil.java                  # JWT工具类（签发/验证Token）
│   └── WebMvcConfig.java             # Web MVC配置（CORS、静态资源映射）
├── entity/
│   ├── User.java                     # 用户（内含 Role、Status 枚举）
│   ├── Project.java                  # 项目
│   ├── Character.java                # 角色
│   ├── Node.java                     # 剧情节点（内含 ContentBlock 内嵌类）
│   ├── Choice.java                   # 分支选项
│   ├── Asset.java                    # 素材资源
│   ├── GuiConfig.java                # GUI配置
│   └── StoryBible.java               # 故事设定
├── repository/
│   ├── UserRepository.java           # 用户数据访问层
│   ├── ProjectRepository.java        # 项目数据访问层
│   ├── CharacterRepository.java      # 角色数据访问层
│   ├── NodeRepository.java           # 节点数据访问层
│   ├── ChoiceRepository.java         # 选项数据访问层
│   ├── AssetRepository.java          # 素材数据访问层
│   ├── GuiConfigRepository.java      # GUI配置数据访问层
│   └── StoryBibleRepository.java     # 故事设定数据访问层
├── service/
│   ├── AuthService.java              # 认证服务接口
│   ├── UserService.java              # 用户服务接口
│   ├── ProjectService.java           # 项目服务接口
│   ├── CharacterService.java         # 角色服务接口
│   ├── NodeService.java              # 节点服务接口
│   ├── ChoiceService.java            # 选项服务接口
│   ├── AssetService.java             # 素材服务接口
│   ├── GuiConfigService.java         # GUI配置服务接口
│   ├── StoryBibleService.java        # 故事设定服务接口
│   ├── AiAssistantService.java       # AI辅助服务接口
│   ├── RenpyWebBuildService.java     # Ren'Py Web构建服务接口
│   └── impl/                         # 服务实现类（11个）
├── controller/
│   ├── AuthController.java           # 认证接口 (/api/auth/*)
│   ├── ProjectController.java        # 项目管理 (/api/projects/*)
│   ├── CharacterController.java      # 角色管理 (/api/characters/*)
│   ├── NodeController.java           # 剧情节点 (/api/nodes/*)
│   ├── ChoiceController.java         # 分支选项 (/api/choices/*)
│   ├── AssetController.java          # 素材管理 (/api/assets/*)
│   ├── GuiConfigController.java      # GUI配置 (/api/projects/{id}/gui-config)
│   ├── StoryBibleController.java     # 故事设定 (/api/story-bible/*)
│   ├── AiAssistantController.java    # AI辅助 (/api/ai-assistant/*)
│   └── WebBuildController.java       # Web构建 (/api/projects/{id}/web-build/*)

frontend/src/
├── api/                              # Axios API 封装
├── components/                       # 通用组件
├── layouts/MainLayout.vue            # 主布局（侧栏+顶栏）
├── router/index.ts                   # 路由配置
├── stores/                           # Pinia 状态管理
└── views/                            # 页面视图（11个）
```

---

## 待删除的死代码

以下文件是早期练习/旧架构遗留，功能已被上述有效代码取代，确认后可安全删除。

### 已合并的独立实体文件

| 文件 | 说明 | 已合并至 |
|------|------|----------|
| `entity/ContentBlock.java` | 独立的内容块类 | `Node.java` 内嵌静态类 `Node.ContentBlock` |

### 旧 JSP 登录体系（已被 Vue + JWT 取代）

| 文件 | 说明 |
|------|------|
| `controller/LoginController.java` | JSP 登录页 Controller，使用 HttpSession |
| `controller/HomeController.java` | 测试接口 (`/`, `/hello`, `/api/test`) |
| `service/AuthService.java` | 硬编码验证服务，被 `UserService` + `AuthController` 取代 |
| `webapp/WEB-INF/jsp/login.jsp` | JSP 登录页面 |
| `webapp/WEB-INF/jsp/home.jsp` | JSP 主页 |

### Socket 练习代码（与项目业务无关）

| 文件 | 说明 |
|------|------|
| `client/Client.java` | Socket 客户端练习 |
| `server/Server.java` | Socket 服务端练习 |

### WAR 部署遗留（已改为 jar 打包）

| 文件 | 说明 |
|------|------|
| `ServletInitializer.java` | 传统 Servlet 容器初始化类，jar 打包不需要 |

### 空目录

| 目录 | 说明 |
|------|------|
| `client/` | 删除 Client.java 后为空 |
| `server/` | 删除 Server.java 后为空 |
| `servlet/` | 空目录，无文件 |
| `templates/` | 空目录（resources 下） |

### 根目录杂余文件

| 文件 | 说明 |
|------|------|
| `package-lock.json`（根目录） | 不属于后端，疑似误生成（前端的在 `frontend/` 下） |
| `ai-renpy-creator-mvp-frontend-design.md` | 前端设计文档，可保留作参考或移入 `docs/` |

---

## 配置

| 配置项 | 文件 | 说明 |
|--------|------|------|
| 服务端口 | `application.yaml` | `server.port: 8081` |
| 数据库 | `application.yaml` | H2 文件数据库 `./data/class10` |
| DashScope API Key | `application.yaml` | `dashscope.api-key` |
| Ren'Py SDK 路径 | `application.yaml` | `renpy.sdk-path: D:/CommonFiles/renpy-8.5.3-sdk` |
| 构建输出目录 | `application.yaml` | `renpy.output-dir: ./data/renpy-web-output` |
| 前端代理 | `frontend/vite.config.ts` | `/api` → `http://localhost:8081` |

## 常用命令

```bash
mvn clean compile     # 编译后端
mvn package           # 打包 jar
cd frontend && npm run build   # 构建前端
```
