# first-project — 用实战学 Java 全栈

一个**学习用**的前后端分离项目：极简内容管理后台（登录 + 文章管理 + 账号管理 + 操作日志）。

> 业务刻意保持简单，因为重点不是业务本身，而是借它把 Java 全家桶跑一遍、看懂全套代码逻辑与架构。
> 代码里写了大量中文注释，文档用前端概念做类比，目标是**任意一个前端开发者都能看懂**。

## 技术栈与引入节奏

| 技术 | 作用 | 引入步骤 |
|---|---|---|
| Spring Boot 3.5.16 / Java 21 | 应用骨架 | 已就绪 |
| Maven Wrapper (`./mvnw`) | 锁定构建工具版本 | 已就绪 |
| 统一返回 / 全局异常 / 参数校验 | API 规范 | 第 2 步 |
| MySQL 8 + MyBatis-Plus | 持久化 | 第 3 步 |
| MP 分页 / 逻辑删除 / 乐观锁 / 自动填充 | 企业级常用特性 | 第 4 步 |
| Spring 事务 | 多表原子写入 | 第 5 步 |
| AOP + 自定义注解 | 日志、横切逻辑 | 第 6 步 |
| JWT + 拦截器 + BCrypt | 认证 | 第 7 步 |
| 账号管理 + 角色授权 | ADMIN 管理账号、多账号登录 | 第 8 步 |
| 策略模式 + 多实现 | 内容审核（直通 / 关键词） | 第 9 步 |
| Redis（StringRedisTemplate + Lettuce） | 缓存 | 第 10 步 |
| Knife4j + Actuator + 日志 | 接口文档与可观测性 | 第 11 步 |
| Docker Compose + Nginx + MySQL/Redis | 本地构建上传、反向代理、备份 | 第 11 步 |
| Vue 3.5 + ElementPlus 2.14 + Vite 8 | 前端最小联调 | 第 12 步 |

## 快速开始

```bash
cd backend

./mvnw -q clean compile          # 编译
./mvnw spring-boot:run           # 启动（默认 9091 端口）
```

另开一个终端验证第一个接口：

```bash
curl -i http://localhost:9091/api/ping     # 期望：HTTP 200，返回 {"code":0,...,"data":"pong",...}
```

> `./mvnw` 相当于前端的 `npx`：项目自带构建工具版本，无需系统安装 Maven。
>
> 默认 `dev` 连接本地 Docker MySQL（`127.0.0.1:3307`），启动前请确保 MySQL 容器已运行。

启动前端（另开一个终端）：

```bash
cd frontend
npm install
npm run dev          # http://localhost:5173，/api 自动代理到 http://localhost:9091
```

生产构建：`npm run build`，产物在 `frontend/dist/`。

## 学习文档

所有讲解都在 [`backend/docs/`](backend/docs/) 目录，按顺序阅读：

- [00 - 项目总览与约定](backend/docs/00-项目总览与约定.md) ← 先读这个
- [01 - 工程地基与基线](backend/docs/01-工程地基与基线.md)
- [02 - 统一返回全局异常与参数校验](backend/docs/02-统一返回全局异常与参数校验.md)
- [03 - 数据库接入与 MyBatis-Plus 基础 CRUD](backend/docs/03-数据库接入与MyBatis-Plus基础CRUD.md)
- [04 - MyBatis-Plus 进阶](backend/docs/04-MyBatis-Plus进阶.md)
- [05 - 事务管理](backend/docs/05-事务管理.md)
- [06 - AOP 面向切面编程](backend/docs/06-AOP面向切面编程.md)
- [07 - JWT 认证](backend/docs/07-JWT认证.md)
- [08 - 授权与账号管理（RBAC 雏形）](backend/docs/08-授权与账号管理.md)
- [09 - 策略模式与多实现（内容审核）](backend/docs/09-策略模式与多实现.md)
- [10 - Redis 缓存](backend/docs/10-Redis缓存.md)
- [11 - 接口文档、工程化与部署](backend/docs/11-接口文档工程化与部署.md)
- [12 - 前端最小联调（Vue3）](backend/docs/12-前端最小联调.md)

## 知识库输出

已完成归档到 `/Volumes/T7/Users/ht/Documents/Nutstore/知识库/Java实践`：

- `00-Java实践.md`：本系列关系图谱 / 总导航
- `00-12`：`backend/docs/` 原文同步
- `项目全生命周期.md`：架构、流程、部署、上线检查清单、注意事项与演进方向
- 已在 `Java速通` / `Java进阶` 的关系图中加入本系列链接

学习疑问写在对应文档的"常见疑问"小节，不单独建文档。

## 推进方式

一次只做一步。每步完成后：跑通验证 → 读对应文档 → 你说"继续下一步" → 我先自答过关自测并提交本步改动 → 再进入下一步。
