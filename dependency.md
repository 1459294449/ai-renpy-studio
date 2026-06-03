# 项目依赖文档

本文档记录 AI RenPy 创作平台项目的所有技术依赖。

## 后端依赖 (Java/Spring Boot)

### 核心框架

| 依赖 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 4.0.6 | 主框架 |
| spring-boot-starter-webmvc | 4.0.6 | Web MVC 支持 |
| Java | 17 | 运行环境 |

### 数据持久化

| 依赖 | 版本 | 用途 |
|------|------|------|
| spring-boot-starter-data-jpa | 4.0.6 | JPA 数据访问 |
| H2 Database | (managed) | 内嵌开发数据库 |

### 安全与认证

| 依赖 | 版本 | 用途 |
|------|------|------|
| jjwt-api | 0.12.5 | JWT API 接口 |
| jjwt-impl | 0.12.5 | JWT 实现 (runtime) |
| jjwt-jackson | 0.12.5 | JWT JSON 序列化 (runtime) |

### 工具与开发

| 依赖 | 版本 | 用途 |
|------|------|------|
| Lombok | (managed) | 代码生成工具 |
| jackson-databind | (managed) | JSON 处理 |
| spring-boot-devtools | 4.0.6 | 开发热部署工具 |
| spring-boot-starter-webmvc-test | 4.0.6 | 测试框架 |

---

## 前端依赖 (Vue.js/TypeScript)

### 核心框架

| 依赖 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.13 | 前端框架 |
| Vue Router | 4.5.0 | 路由管理 |
| Pinia | 2.3.0 | 状态管理 |
| TypeScript | ~5.6.2 | 类型系统 |

### UI 组件

| 依赖 | 版本 | 用途 |
|------|------|------|
| Element Plus | 2.9.1 | UI 组件库 |
| @vue-flow/core | ^1.41.0 | 节点流程图编辑器 |

### 网络与工具

| 依赖 | 版本 | 用途 |
|------|------|------|
| Axios | 1.7.9 | HTTP 客户端 |

### 构建工具

| 依赖 | 版本 | 用途 |
|------|------|------|
| Vite | 6.0.5 | 构建工具 |
| @vitejs/plugin-vue | 5.2.1 | Vue 插件 |
| vue-tsc | 2.2.0 | Vue TypeScript 编译器 |

---

## 文件位置

- **后端依赖配置**: `pom.xml`
- **前端依赖配置**: `frontend/package.json`
