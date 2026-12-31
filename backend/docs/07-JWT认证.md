# 第 7 步：JWT 认证

## 0. 本篇目标

学完这一步，你能：

- 理解 JWT 无状态认证与 Session 的区别
- 用 BCrypt 存密码，而不是明文
- 实现注册、登录、签发 token
- 用拦截器校验 token，并把当前用户放进 `UserContext`
- 用两个账号同时登录，验证"多账号在线"

## 1. 涉及知识点

| 概念 | 说明 | 前端类比 |
|---|---|---|
| JWT | 三段式 token，服务端不存会话 | 前端存在 localStorage 的登录凭证 |
| BCrypt | 自带随机盐的慢哈希 | 不可逆的密码加密 |
| Bearer token | `Authorization: Bearer <token>` | 请求头带 token |
| 拦截器 | Spring MVC 层拦截请求 | 路由守卫 |
| ThreadLocal | 一次请求一个线程，存当前用户 | 请求级上下文 |
| 无状态 | 服务端不保存登录状态 | 多端/多账号天然支持 |

## 2. 新增/修改文件清单

| 路径 | 作用 |
|---|---|
| `backend/pom.xml` | 加 jjwt、spring-security-crypto |
| `application.yml` | `app.jwt.secret` / `expire-minutes` |
| `docker/mysql/init/01-schema.sql` | 加 `sys_user` 表 |
| `modules/user/entity/User.java` | 用户实体 |
| `modules/user/mapper/UserMapper.java` | 用户 Mapper |
| `modules/user/dto/RegisterDTO.java` | 注册入参 |
| `modules/user/dto/LoginDTO.java` | 登录入参 |
| `modules/user/vo/UserVO.java` | 用户出参（不含密码） |
| `modules/user/vo/LoginVO.java` | 登录结果（token + 用户） |
| `modules/user/service/UserService.java` | 用户业务接口 |
| `modules/user/service/impl/UserServiceImpl.java` | 注册/登录/当前用户 |
| `modules/user/controller/AuthController.java` | `/api/auth/*` |
| `common/context/LoginUser.java` | 登录用户载体 |
| `common/context/UserContext.java` | ThreadLocal 上下文 |
| `framework/jwt/JwtUtils.java` | 签发/解析 token |
| `framework/interceptor/JwtInterceptor.java` | 登录拦截器 |
| `framework/config/WebMvcConfig.java` | 注册拦截器与放行路径 |
| `framework/config/PasswordConfig.java` | BCrypt Bean |
| `framework/config/MyMetaObjectHandler.java` | 操作人改为当前用户 |

## 3. 核心代码讲解

### 3.1 为什么用 JWT

传统 Session：服务端存一份登录状态，多实例要共享（Redis）。
JWT：登录状态放在 token 里，服务端只验签，不存会话，所以**天然支持多账号、多端同时登录**。

JWT 结构：

```
header.payload.signature
```

- header：算法与类型
- payload：`sub`（用户名）、`userId`、`role`、`iat`、`exp`
- signature：用密钥对前两段签名，防止篡改

注意：payload 只是 Base64 编码，**不是加密**，不要放密码等敏感信息。

### 3.2 注册：BCrypt

```java
user.setPassword(passwordEncoder.encode(dto.getPassword()));
```

- 相同密码每次哈希结果不同（随机盐）
- 校验用 `passwordEncoder.matches(raw, hash)`
- 数据库里只存 `$2a$10$...` 哈希，永不存明文

### 3.3 登录：签发 token

```java
LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole());
String token = jwtUtils.generate(loginUser);
return new LoginVO(token, "Bearer", jwtUtils.getExpireSeconds(), toVO(user));
```

`JwtUtils.generate` 把 userId、username、role 写进 claims，并设置过期时间。

### 3.4 拦截器：解析 token + UserContext

```java
String header = request.getHeader("Authorization");
if (header == null || !header.startsWith("Bearer ")) {
    throw new BusinessException(ErrorCode.UNAUTHORIZED);
}
LoginUser user = jwtUtils.parse(header.substring(7));
UserContext.set(user);
```

请求结束后必须清理：

```java
@Override
public void afterCompletion(...) {
    UserContext.clear();
}
```

否则 Tomcat 线程复用，下一个请求可能拿到上一个用户（串号）。

### 3.5 当前操作人自动填充

`MyMetaObjectHandler` 改为从 `UserContext` 取用户名：

```java
private String currentOperator() {
    String username = UserContext.getUsername();
    return username == null ? "system" : username;
}
```

所以用 editor 的 token 新建文章，`create_by` 就是 `editor`。

### 3.6 第一个用户是管理员

`register` 里：

```java
user.setRole(userMapper.selectCount(null) == 0 ? "ADMIN" : "EDITOR");
```

第一个注册的人是 ADMIN，之后都是 EDITOR。第 8 步会在此基础上做账号管理。

## 4. 运行与验证

```bash
cd backend
./mvnw spring-boot:run
```

```bash
B=http://localhost:9091

# 注册（第一个是 ADMIN，第二个是 EDITOR）
curl -s -X POST "$B/api/auth/register" -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123","nickname":"管理员"}'
curl -s -X POST "$B/api/auth/register" -H 'Content-Type: application/json' \
  -d '{"username":"editor","password":"editor123","nickname":"编辑"}'

# 登录拿 token
ADMIN=$(curl -s -X POST "$B/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}' | sed -nE 's/.*"token":"([^"]+)".*/\1/p')
EDITOR=$(curl -s -X POST "$B/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"username":"editor","password":"editor123"}' | sed -nE 's/.*"token":"([^"]+)".*/\1/p')

# 不带 token
curl -s "$B/api/articles"                        # code 2001
# 错误 token
curl -s "$B/api/articles" -H 'Authorization: Bearer bad'   # code 2002
# 正常访问
curl -s "$B/api/articles?pageNum=1&pageSize=2" -H "Authorization: Bearer $ADMIN"
# 当前用户
curl -s "$B/api/auth/me" -H "Authorization: Bearer $EDITOR"
# 密码错误
curl -s -X POST "$B/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"wrong"}'   # code 2004
```

本次实际结果：

| 场景 | 结果 |
|---|---|
| 注册 admin | id=1，role=ADMIN |
| 注册 editor | id=2，role=EDITOR |
| 数据库密码 | `$2a$10$...`（BCrypt 哈希） |
| 无 token | code 2001 |
| 错误 token | code 2002 |
| 密码错误 | code 2004 |
| `/api/auth/me`（editor） | role=EDITOR |
| editor 新建文章 | `create_by = editor` |

多账号：admin 和 editor 两个 token 同时有效，互不影响。

## 5. 常见坑与排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 启动报密钥太短 | HS256 要求至少 32 字节 | 换长密钥或用环境变量 |
| 所有接口都 401 | 登录接口被拦截了 | 放行 `/api/auth/login`、`/api/auth/register` |
| 用户串号 | ThreadLocal 没清理 | `afterCompletion` 里 `UserContext.clear()` |
| 密码泄露 | 把 Entity 直接返回 | 返回 `UserVO`，不含 password |
| token 一直无效 | 多实例密钥不一致 | 所有实例用同一个 `JWT_SECRET` |
| 登录日志泄露密码 | AOP 打印了 LoginDTO | 登录/注册不要标 `@OperationLog` |
| 前端取不到 token | 响应头没有 `Authorization` | 登录结果里返回 token，由前端存 |

## 6. 本篇讲解要点总结

- JWT 无状态，天然支持多账号/多端登录
- 密码用 BCrypt 哈希，`matches` 校验
- 拦截器解析 token，`UserContext` 存当前用户
- ThreadLocal 必须清理
- 操作人自动填充改为当前登录用户
- 第一个注册用户是 ADMIN，为第 8 步账号管理做铺垫

## 7. 过关自测

1. JWT 和 Session 的核心区别是什么？
2. JWT 的 payload 是加密的吗？能不能放密码？
3. BCrypt 为什么相同密码每次哈希结果不同？
4. 拦截器里为什么必须 `UserContext.clear()`？
5. 为什么登录/注册接口要放行？
6. 登录失败时为什么"用户不存在"和"密码错误"返回同一条消息？
7. 多账号同时登录为什么不需要额外配置？

## 8. 下一步预告

下一步：《08 - 授权与账号管理》。
将实现 ADMIN 创建/编辑/禁用账号、分配角色；文章增加 `authorId`，EDITOR 只能改自己的，ADMIN 可改任意；并验证两个账号同时编辑同一篇文章的乐观锁冲突。

## 9. 常见疑问

- **token 存哪里？** 浏览器一般存 `localStorage` 或 `sessionStorage`；更安全的是 HttpOnly Cookie，但需要处理 CSRF。
- **token 过期怎么办？** 让前端跳登录；后续可加 refresh token，本项目暂不展开。
- **JWT 能主动失效吗？** 纯 JWT 不能，除非引入黑名单/版本号；第 10 步 Redis 可以做黑名单。
- **为什么不用 Spring Security？** 本项目用拦截器 + 自定义注解，概念更轻，便于理解；真实项目可以换 Spring Security。
- **单点登录（SSO）必须用 Session 吗？** 不必。SSO 的核心是"多个系统共享一个登录态"，常见三种做法：① 统一认证中心发 token（JWT/OAuth2），各系统各自验签或调认证中心校验，无状态；② 集中存 Session（Redis），各系统共享同一个 Session；③ 同父域 Cookie。JWT 完全能实现 SSO，只是"新设备登录踢掉旧设备/同一账号只能在线一处"这类**主动失效**需要 Redis 记录在线 token（或 token 版本号），纯无状态 JWT 做不到。
- **JWT 的语法细节要背吗？** 不用死记。`preHandle/afterCompletion` 是 `HandlerInterceptor` 的固定回调接口，`Jwts.builder()/parser()` 是 jjwt 的链式 API；记住流程（签发 → 携带 → 解析验签 → 放上下文 → 清理）和"为什么"，具体方法名用时查文档/AI 即可；但**必须能看懂调用含义**，否则线上出问题（串号、过期、验签失败）无法排查。

## 10. 注解速查（本篇新增）

| 注解 | 提供方 | 作用 |
|---|---|---|
| `@Value` | Spring | 读取配置项到字段/构造器参数 |
| `@Component` | Spring | 把拦截器等普通类注册为 Bean |
| `@Pattern` | Jakarta Bean Validation | 正则校验字符串 |
