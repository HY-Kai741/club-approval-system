# 高校社团活动申请与审批管理系统

一套可直接部署的高校社团活动申请与审批系统原型，业务主线为：

**学生填写并提交活动申请 → 社团负责人初审 → 指导教师终审 → 终审通过自动生成活动档案 → 统计驾驶舱汇总**

系统包含账号与 RBAC、社团成员、活动申请与附件、审批流转、活动档案、公告、文件归档、分页查询和统计图表。后端采用 Java Servlet + JDBC 分层实现，结构对齐课程参考工程：`domain` 实体、`dao`/`service` 接口与实现、`servlet` 入口、`query` 查询对象、`factory` 反射工厂；前端为原生 HTML/CSS/JavaScript，不需要前端构建步骤。

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 后端 | Java 17、Jakarta Servlet 6.1 |
| Web 容器 | Tomcat 11 |
| 数据库 | MySQL 8 |
| 构建 | Maven 3.9+ |
| 前端 | 原生 HTML、CSS、JavaScript |

## 快速开始

以下命令面向 Windows PowerShell。其他系统可手动执行 `db/*.sql`，再使用 `mvn clean package` 构建 WAR。

### 1. 环境要求

- JDK 17 或更高版本
- Maven 3.9 或更高版本
- MySQL 8
- Tomcat 11

### 2. 初始化 MySQL

```powershell
$env:CLUB_DB_PASSWORD = "设置一个至少 8 位的应用数据库密码"
.\scripts\init-mysql.ps1
```

脚本会提示输入本机 MySQL 管理员密码，并创建：

- 数据库：`club_approval`
- 受限应用账号：`club_approval_app`
- 13 张表与演示数据

也可以按 `db/README.md` 手动导入 SQL。数据库密码不会写入仓库。

### 3. 配置数据库连接

`src/main/resources/db.properties` 保存非敏感默认值，密码通过环境变量传入。部署 Tomcat 前，请在同一个终端设置：

```powershell
$env:CLUB_DB_PASSWORD = "初始化时设置的应用数据库密码"
```

| 环境变量 | 说明 |
| --- | --- |
| `CLUB_DB_URL` | JDBC 地址，默认连接本机 `club_approval` |
| `CLUB_DB_USER` | 数据库账号，默认 `club_approval_app` |
| `CLUB_DB_PASSWORD` | 应用数据库密码 |
| `CLUB_DB_DRIVER` | JDBC 驱动类 |
| `JWT_SECRET` | JWT 签名密钥；正式部署必须设置 |

如果通过 IDE 直接启动 Tomcat、无法传入环境变量，也可以把本地配置写到
`${CATALINA_BASE}/conf/club-approval.properties`（例如 `db.password=...`），
应用会用它覆盖 `db.properties` 中的同名配置；该文件位于 Tomcat 目录，不进入仓库。

### 4. 构建并部署

```powershell
.\scripts\deploy.ps1 -TomcatHome "C:\apache-tomcat-11.0.32"
```

也可先设置 `CATALINA_HOME`，再运行 `.\scripts\deploy.ps1`。

### 5. 打开系统

- 登录页：<http://localhost:8080/club-approval/login.html>
- 接口基址：<http://localhost:8080/club-approval/api>

## 演示账号

统一密码：`123456`

| 账号 | 角色 | 主要功能 |
| --- | --- | --- |
| `admin` | 系统管理员 | 用户、角色、菜单权限 |
| `clubadmin` | 社团管理员 | 社团资料与成员 |
| `student01` | 学生 | 活动申请、附件、进度 |
| `leader01` | 社团负责人 | 负责社团活动初审 |
| `advisor01` | 指导教师 | 活动终审、活动档案 |
| `editor01` | 宣传与档案管理员 | 公告、文件归档 |

另有 `leader02`、`leader03` 用于两个社团的初审演示。

这些账号仅用于本地演示，部署到公网前必须修改密码和 `JWT_SECRET`。

## 技术结构

```text
浏览器（HTML/CSS/JS）
        ↓ 同源 HTTP + JSON + Bearer JWT
Servlet
  ↑ ApiExceptionFilter 统一异常，AuthFilter 校验 JWT
        ↓ 只依赖 Service 接口
Service 接口 ← Service 实现（业务校验、状态流转、事务）
                        ↓ 只依赖 DAO 接口
                 DAO 接口 ← JDBC DAO（PreparedStatement + JDBC）
        ↓
MySQL 8（club_approval，13 张表）
```

关键设计：

- DAO 与 Service 均采用“接口 + 同包实现”结构；Servlet 只依赖 Service 接口，Service 实现只依赖 DAO 接口。
- `ServiceFactory` 与 `DaoFactory` 用登记表 + 反射创建无状态实例，Servlet 通过 `ServiceFactory.getInstance()` 获取业务接口。
- `AuthFilter` 校验 JWT，`ApiExceptionFilter` 统一异常响应，`Security.require` 做接口级 RBAC 权限校验。
- 业务校验、访问策略、审批状态、菜单树和文件存储均拆成独立组件，Service 之间不互相调用。
- 密码使用 PBKDF2-HMAC-SHA256 加盐哈希，不保存明文。
- 终审通过使用事务同时写 `approval_record`、更新申请状态、生成 `activity_record`。
- `HttpLogFilter` 记录 API 请求内容、耗时、状态、用户与异常。
- `Db` 记录 SQL、参数、行数、耗时与异常，密码参数自动脱敏。

## 目录

```text
src/main/java/com/club/
  factory/       DaoFactory、ServiceFactory 与反射装配
  servlet/       Servlet HTTP 适配层
  service/       Service 接口、实现与业务策略组件
  dao/           DAO 接口、实现与事务边界
  query/         分页与查询条件对象
  domain/        独立领域数据模型
  util/          JWT、密码、日志、数据库、JSON 与请求工具
  filter/        异常响应、请求日志与登录认证
  listener/      启动初始化
src/main/webapp/ 登录页、工作台、前端资源
src/main/resources/db/ 应用自动初始化 SQL
db/             供六人手工导入的 MySQL 脚本
docs/           数据库 E-R 图与开发说明
scripts/        MySQL 初始化、构建、部署脚本
```

## 文档

- `docs/数据库E-R图.drawio`：16 页 draw.io 数据库图，含 10 个实体属性图、社团成员联系属性图、核心联系图、3 张分域 E-R 图和 1 张系统总 E-R 图。
- `docs/接口文档.md`：可检索的 RESTful API 清单。
- `docs/功能模块设计说明.md`：模块划分、模块关系、页面归属与六人分工。
- `docs/后端设计文档.md`：分层职责、依赖规则、关键流程、异常与安全设计。
- `docs/项目结构.md`：完整目录树与新增功能放置位置。
- `docs/前后端数据库连接设计.md`：从请求到 MySQL 的完整链路。

## 日志

Tomcat 运行时日志：

```text
%CATALINA_BASE%\logs\club-approval\app-0.log
%CATALINA_BASE%\logs\catalina.YYYY-MM-DD.log
```

日志覆盖 HTTP 请求内容、状态码、耗时、异常，以及数据库 SQL、参数、行数、耗时和异常原因。
