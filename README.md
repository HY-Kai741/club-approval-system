# 高校社团活动申请与审批管理系统

管理信息系统开发实践 A 课程设计原型。业务主线为：

**学生填写并提交活动申请 → 社团负责人初审 → 指导教师终审 → 终审通过自动生成活动档案 → 统计驾驶舱汇总**

项目使用 Java Servlet + JDBC 的最小三层实现，数据库为本地 MySQL 8，前端为原生 HTML/CSS/JavaScript，不依赖前端构建工具。

## 快速开始

### 1. 初始化 MySQL

```powershell
.\scripts\init-mysql.ps1
```

脚本会提示输入本机 MySQL 管理员密码，然后创建：

- 数据库：`club_approval`
- 受限应用账号：`club_approval_app`
- 13 张表与演示数据

也可按 `db/README.md` 手动导入 `db/00_create_database.sql`、`db/01_schema.sql`、`db/02_seed.sql`。

### 2. 构建并部署

```powershell
.\scripts\deploy.ps1
```

默认读取 `CATALINA_HOME`；本机未设置时会尝试 `E:\开发环境\TomCat\apache-tomcat-11.0.26`。

访问：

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

## 技术结构

```text
浏览器（HTML/CSS/JS）
        ↓ 同源 HTTP + JSON + Bearer JWT
Controller（Servlet）
  ↑ ApiExceptionFilter 统一异常，AuthFilter 校验 JWT
        ↓ 只依赖 Service 接口
Service 接口 ← Service 实现（业务校验、状态流转、事务）
                        ↓ 只依赖 DAO 接口
                 DAO 接口 ← JDBC DAO（PreparedStatement + JDBC）
        ↓
MySQL 8（club_approval，13 张表）
```

关键设计：

- DAO 与 Service 均采用接口 + 实现分离；Controller 只依赖 Service 接口，Service 实现只依赖 DAO 接口。
- `AppContainer` 是唯一组合根，集中装配 `service.impl` 与 `dao.jdbc`，其他代码不得直接引用实现类。
- `AuthFilter` 校验 JWT，`ApiExceptionFilter` 统一异常响应，`Security.require` 做接口级 RBAC 权限校验。
- 业务校验、访问策略、审批状态、菜单树和文件存储均拆成独立组件，Service 之间不互相调用。
- 密码使用 PBKDF2-HMAC-SHA256 加盐哈希，不保存明文。
- 终审通过使用事务同时写 `approval_record`、更新申请状态、生成 `activity_record`。
- `HttpLogFilter` 记录 API 请求内容、耗时、状态、用户与异常。
- `Db` 记录 SQL、参数、行数、耗时与异常，密码参数自动脱敏。

## 目录

```text
src/main/java/com/club/
  app/           组合根，集中装配依赖
  controller/    Servlet HTTP 适配层
  service/       Service 接口与业务策略组件
    impl/        Service 实现
  dao/           DAO 接口与事务契约
    jdbc/        JDBC DAO 与事务实现
  model/         独立领域数据模型
  web/           路径、查询参数与 JSON 响应工具
  common/        JWT、密码、日志、数据库、统一响应
  filter/        异常响应、请求日志与登录认证
  listener/      启动初始化
src/main/webapp/ 登录页、工作台、前端资源
src/main/resources/db/ 应用自动初始化 SQL
db/             供六人手工导入的 MySQL 脚本
docs/           数据库设计、接口、分工与答辩文档
scripts/        MySQL 初始化、构建、部署脚本
```

## 文档

- `docs/数据库设计说明书.docx`：按课程模板编写，含 E-R、关系模式、13 张表结构与 SQL。
- `docs/数据库E-R图.drawio`：四页 draw.io 数据库图，包含实体属性图、联系图和两张分域完整 E-R 图。
- `docs/原型与接口设计说明书.docx`：架构、页面、接口、前后端数据库连接、答辩分工。
- `docs/接口文档.md`：可检索的 RESTful API 清单。
- `docs/后端设计文档.md`：分层职责、依赖规则、关键流程、异常与安全设计。
- `docs/项目结构.md`：完整目录树与新增功能放置位置。
- `docs/前后端数据库连接设计.md`：从请求到 MySQL 的完整链路。
- `docs/任务分工与答辩手册.md`：六人模块、涉及表、关联 CRUD 与答辩题。
- `docs/测试记录.md`：真实验证结果。

## 日志

Tomcat 运行时日志：

```text
%CATALINA_BASE%\logs\club-approval\app-0.log
%CATALINA_BASE%\logs\catalina.YYYY-MM-DD.log
```

日志覆盖 HTTP 请求内容、状态码、耗时、异常，以及数据库 SQL、参数、行数、耗时和异常原因。
