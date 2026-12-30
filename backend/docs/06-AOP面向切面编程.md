# 第 6 步：AOP 面向切面编程

## 0. 本篇目标

学完这一步，你能：

- 用前端熟悉的概念理解 AOP（切面、切点、通知）
- 自定义一个注解，并让它在运行时生效
- 用 `@Around` 在方法前后收集耗时、参数、结果
- 把"操作日志"从业务代码里抽出来，业务方法只留一个注解

## 1. 涉及知识点

| 概念 | 说明 | 前端类比 |
|---|---|---|
| AOP | 面向切面编程，把横切逻辑抽出来 | axios 拦截器、装饰器、Proxy |
| 切面（Aspect） | 横切逻辑所在的类 | 一个拦截器模块 |
| 切点（Pointcut） | "拦哪些方法"的表达式 | 拦截规则 |
| 通知（Advice） | 在方法前/后/环绕做什么 | 拦截器里的 `before/after` |
| 连接点（JoinPoint） | 被拦截到的那次方法调用 | 一次具体请求 |
| `@Around` | 环绕通知，能拿到参数、返回值、异常 | 包住原函数的 wrapper |

## 2. 新增/修改文件清单

| 路径 | 作用 |
|---|---|
| `backend/pom.xml` | 加 `spring-boot-starter-aop` |
| `common/annotation/OperationLog.java` | 自定义注解 |
| `framework/aspect/OperationLogAspect.java` | 日志切面 |
| `modules/article/controller/ArticleController.java` | 在写操作上标注解 |

## 3. 核心代码讲解

### 3.1 AOP 是什么

正常调用：

```
Controller.create() → Service.create() → Mapper.insert()
```

如果每个写接口都要记日志，就要在每处写重复代码。AOP 的做法是：

```
请求 → [切面：开始计时] → Controller.create() → [切面：写日志] → 响应
```

业务代码只留一个 `@OperationLog`，日志逻辑集中在切面里。

### 3.2 自定义注解

```java
@Target(ElementType.METHOD)                 // 只能标在方法上
@Retention(RetentionPolicy.RUNTIME)         // 运行时保留，AOP 才能读到
@Documented                                 // 生成 Javadoc 时带上
public @interface OperationLog {
    String module() default "";
    String action() default "";
}
```

`@Retention` 必须是 `RUNTIME`，否则运行时反射读不到，切面匹配不上。

### 3.3 切面与环绕通知

```java
@Aspect
@Component
public class OperationLogAspect {

    @Around("@annotation(operationLog)")   // 拦所有带 @OperationLog 的方法
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();   // 执行原方法
            record(operationLog, joinPoint, result, System.currentTimeMillis() - start, null);
            return result;
        } catch (Throwable e) {
            record(operationLog, joinPoint, null, System.currentTimeMillis() - start, e);
            throw e;                               // 异常继续抛出
        }
    }
}
```

要点：

- `joinPoint.proceed()` 才会真正执行原方法，忘了调用等于把方法吞了
- `catch` 里记完日志一定要 `throw e`，否则全局异常处理器收不到
- 在 Controller 上标注解，业务 Service 不用改一行

### 3.4 成功和失败都记

- 成功：`action = create`
- 失败：`action = create:fail`，内容里带异常信息

这样排查问题时能看到"谁在什么时候做了什么、花了多久、成功还是失败"。

### 3.5 为什么 `publish` 不走 AOP

`publish` 的日志必须和"状态更新"在**同一个事务**里：状态改成功、日志没写，就不算完成。
而 AOP 日志是在 Controller 返回后写的，属于"审计日志"，允许业务成功但日志失败。

所以本项目：

- `create/update/delete`：AOP 审计日志
- `publish`：Service 内的事务日志（第 5 步）

### 3.6 把日志写进 `operation_log`

切面复用 `OperationLogService`：

```java
operationLogService.record(
        operationLog.module(),
        error == null ? operationLog.action() : operationLog.action() + ":fail",
        extractTargetId(joinPoint.getArgs(), result),
        truncate(content, 500));
```

- `target_id`：优先取第一个 `Long` 参数（id），没有则取返回值里的 id（新增时）
- `content`：方法名、耗时、参数、结果、异常，超过 500 字截断，避免超列长

## 4. 运行与验证

```bash
cd backend
./mvnw spring-boot:run
```

```bash
B=http://localhost:9091

# 新增 → create 日志，target_id = 新 id
A=$(curl -s -X POST "$B/api/articles" -H 'Content-Type: application/json' \
  -d '{"title":"AOP 测试","status":0}' | sed -nE 's/.*"data":([0-9]+).*/\1/p')

# 更新 → update 日志
curl -s -X PUT "$B/api/articles/$A" -H 'Content-Type: application/json' \
  -d "{\"title\":\"AOP 测试-更新\",\"status\":0,\"version\":0}"

# 删除不存在 → delete:fail 日志
curl -s -X DELETE "$B/api/articles/99999"

# 删除刚建的 → delete 日志
curl -s -X DELETE "$B/api/articles/$A"
```

查日志：

```sql
SELECT id, module, action, target_id, LEFT(content, 120) AS content
FROM operation_log ORDER BY id DESC LIMIT 5;
```

本次实际结果：

| 操作 | action | target_id | content 摘要 |
|---|---|---|---|
| 新增 | `create` | 10 | `ArticleController.create 耗时=23ms, 参数=[ArticleDTO(...)]` |
| 更新 | `update` | 10 | `ArticleController.update 耗时=720ms, 参数=[10, ArticleDTO(...)]` |
| 删除不存在 | `delete:fail` | 99999 | `... 异常=数据不存在` |
| 删除 | `delete` | 10 | `... 结果=code=0, data=null` |

发布对照：同一篇文章只会产生 `create`（AOP）+ `publish`（事务日志）两条，不会重复。

## 5. 常见坑与排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 切面不生效 | 注解的 `@Retention` 不是 `RUNTIME` | 改成 `RetentionPolicy.RUNTIME` |
| 切面不生效 | 同类自调用、方法 private/final/static | 走代理调用，方法改 public |
| 切面不生效 | 目标类不是 Spring Bean | 加 `@Component` / `@Service` |
| 原方法不执行 | `@Around` 里忘了 `joinPoint.proceed()` | 补上并 return 结果 |
| 异常被吞 | `catch` 里没 `throw e` | 记完日志继续抛出 |
| 日志插入失败 | 内容超过 `content` 列长度 | 截断到 500 字 |
| 日志泄露密码 | 参数里有敏感字段 | 打印前脱敏，或只记录关键字段 |

## 6. 本篇讲解要点总结

- AOP 把日志这种横切逻辑从业务代码里抽出来
- 自定义注解 + `@Around("@annotation(...)")` 是最常用的组合
- `@Around` 里必须 `proceed()`，异常必须继续抛
- 注解必须 `RUNTIME` 保留
- 审计日志与事务日志要分开看：一个允许失败，一个必须同事务

## 7. 过关自测

1. AOP 里的"切面、切点、通知、连接点"分别是什么？
2. 为什么自定义注解要加 `@Retention(RUNTIME)`？
3. `@Around` 里忘记调用 `proceed()` 会怎样？
4. 切面里 catch 住异常后为什么还要 `throw e`？
5. 为什么 `publish` 的日志不走 AOP？
6. 同类自调用为什么切面不生效？
7. 日志内容为什么要截断？

## 8. 下一步预告

下一步：《07 - JWT 认证》。
将新增用户表、注册/登录接口、BCrypt 密码加密、JWT 签发与拦截器校验，并用两个账号验证多账号同时登录。

## 9. 常见疑问

- **AOP 和拦截器有什么区别？** 拦截器（`HandlerInterceptor`）只拦 HTTP 请求，拿不到 Service 方法；AOP 能拦任意 Spring Bean 的方法，粒度更细。
- **AOP 会影响性能吗？** 有轻微代理开销，日志/权限这种横切逻辑完全值得；不要在切面里做重活。
- **切面能改返回值吗？** 能，`@Around` 可以返回一个不同的对象；但除非明确需要，不要这么做，容易让调用方困惑。
- **create 和 publish 都是写操作，为什么日志写法不同？** 两者日志语义不同：`create/update/delete` 的 `@OperationLog` 是审计日志（耗时/参数/结果，在业务事务外，best-effort）；`publish` 的 `operationLogService.record` 是发布业务的一部分，必须和状态更新同事务。`TransactionDemoService` 才是事务回滚/吞异常的模拟演示。

## 10. 注解速查（本篇新增）

| 注解 | 提供方 | 作用 |
|---|---|---|
| `@Aspect` | AspectJ | 声明一个切面类 |
| `@Around` | AspectJ | 环绕通知，方法前后都能插入逻辑 |
| `@annotation(...)` | AspectJ 切点表达式 | 匹配标注了指定注解的方法 |
| `@Target` | Java | 限定注解能标在哪里 |
| `@Retention` | Java | 限定注解保留到哪个阶段（SOURCE/CLASS/RUNTIME） |
| `@Documented` | Java | 生成 Javadoc 时包含该注解 |
