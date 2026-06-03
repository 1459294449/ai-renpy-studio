# 关键修改记录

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

## 2026-06-01 项目命名与构建环境知识点

- 项目名称不是单一概念，而是分布在多个层级：文件夹名决定本地路径和 GitHub 仓库名，Maven 的 `artifactId` 决定构建产物名，IDEA 模块名决定 IDE 中的显示和运行配置，Java 包名决定源码的命名空间。它们可以不同，但长期维护时最好语义一致，避免出现 `ai-renpy-studio [class10]` 这种新旧名称混杂的状态。
- GitHub 仓库名适合使用短小、英文、小写、连字符分隔的形式，例如 `ai-renpy-studio`。这类命名比中文长目录或 `class10` 更适合 URL、命令行、依赖坐标、文档引用和开源展示。
- Maven 是 Java 项目的构建和依赖管理工具，负责读取 `pom.xml`，下载依赖，执行编译、测试、打包等生命周期任务。本项目编译时显示 `cn.edu.cuc:ai-renpy-studio`，说明 Maven 坐标已经从旧的 `class10` 方向调整为新的项目语义。
- `groupId`、`artifactId`、`version` 共同构成 Maven 坐标。`groupId` 通常表示组织或域名反写，`artifactId` 表示具体项目或模块，`version` 表示版本。把 `artifactId` 从 `class10` 改为 `ai-renpy-studio` 很重要，因为它会影响构建产物、IDEA Maven 导入结果和项目对外识别。
- Maven Wrapper 是项目自带的 Maven 启动器，Windows 下是 `mvnw.cmd`。当系统没有安装全局 Maven 或 `mvn` 不在 PATH 中时，仍然可以使用 `.\mvnw.cmd clean compile` 编译项目。团队项目推荐保留 Wrapper，因为它能降低本地环境差异带来的问题。
- `mvn` 和 `mvnw.cmd` 的区别在于来源不同：`mvn` 使用系统全局安装的 Maven，`mvnw.cmd` 使用项目自带的 Wrapper 引导 Maven。当前机器上 `mvn` 不可用，但 `.\mvnw.cmd clean compile` 可用，因此本项目应优先使用 Wrapper 命令。
- JDK 是 Java 编译和运行环境。项目的 `pom.xml` 使用 Maven Enforcer 要求 JDK 17 或更高版本，这是为了保证 Spring Boot、编译参数和依赖生态在正确的 Java 版本上运行。命令行原先指向 JDK 8，所以 Maven 在正式编译前就中止，这是构建保护机制，不是代码错误。
- `JAVA_HOME` 指向默认 JDK 安装目录，`Path` 决定命令行输入 `java` 时优先找到哪个 `java.exe`。即使电脑安装了多个 JDK，只要 `Path` 里 JDK 8 排在前面，`java -version` 仍会显示 Java 8。
- 临时切换 Java 版本可以在 PowerShell 中设置 `$env:JAVA_HOME` 和 `$env:Path`，只影响当前窗口。永久切换需要在 Windows 环境变量中设置 `JAVA_HOME=C:\Users\Mark Chin\.jdks\openjdk-26.0.1`，并把 `%JAVA_HOME%\bin` 放到旧 Java 8 路径之前。
- `where java` 用于检查 Windows 当前会优先使用哪个 Java。输出列表第一条最关键；如果第一条是 `D:\Program Files\Java\jdk1.8.0_361\bin\java.exe`，说明系统仍优先使用 Java 8；如果第一条是 `C:\Users\Mark Chin\.jdks\openjdk-26.0.1\bin\java.exe`，说明 JDK 26 已成为默认命令行 Java。
- Oracle Java 8 安装器常会在 `Path` 中加入 `java8path` 或 `javapath`，这些路径可能抢先命中旧版本 Java。对于需要 JDK 17+ 的项目，应删除、下移这些旧路径，或确保 `%JAVA_HOME%\bin` 排在它们前面。
- Java 包名是源码层面的命名空间，例如 `cn.edu.cuc.airenpy`。修改包名不能只改文件夹，还要同步修改每个 Java 文件顶部的 `package` 声明和相关 `import`。使用 IDEA 的 `Refactor -> Rename` 比手工改目录更安全。
- IDEA 模块名是 IDE 对项目结构的内部识别，不一定等于文件夹名、Maven `artifactId` 或 Java 包名。因为模块是从 Maven 导入的，直接在 IDEA 中改模块名可能在重新导入 Maven 后被覆盖，所以最终应以 `pom.xml` 和 Maven 重新导入结果为准。
- Spring Boot 运行配置依赖主类和模块。包名迁移后，旧的 `Class10Application` 运行配置应删除或停用，新的运行配置应指向 `cn.edu.cuc.airenpy.MainApplication`，否则 IDEA 可能继续尝试运行旧包路径下的类。
- 最终验证不是看名称是否显示漂亮，而是看构建是否成功。切换到 `openjdk version "26.0.1"` 后执行 `.\mvnw.cmd clean compile`，Maven Enforcer 检查通过，55 个 Java 源文件完成编译并输出 `BUILD SUCCESS`，说明项目命名和 Java 包迁移没有破坏后端编译。
