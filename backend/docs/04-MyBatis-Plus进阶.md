# 第 4 步：MyBatis-Plus 进阶

## 0. 本篇目标

学完这一步，你能：

- 用分页插件 + `PageVO` 返回标准分页结构
- 用 `LambdaQueryWrapper` 写条件查询（模糊、精确、排序）
- 理解逻辑删除：删了但数据还在
- 理解自动填充：创建/更新时间自动写入
- 理解乐观锁：并发更新时如何避免互相覆盖

## 1. 涉及知识点

| 概念 | 说明 | 前端类比 |
|---|---|---|
| 分页插件 | 自动拼 `LIMIT` 并查总数 | 前端表格的 `page/pageSize` |
| `PageVO<T>` | 分页出参（records/total/pages） | 统一的分页响应结构 |
| `LambdaQueryWrapper` | 用方法引用拼查询条件 | 查询条件构造器 |
| `@TableLogic` | 逻辑删除 | 回收站（软删除） |
| `@TableField(fill=…)` | 字段自动填充 | 自动写入 `createdAt/updatedAt` |
| `@Version` | 乐观锁版本号 | 表单里的 `version` 防覆盖 |

## 2. 新增/修改文件清单

| 路径 | 作用 |
|---|---|
| `backend/pom.xml` | 加 `mybatis-plus-jsqlparser`（分页需要） |
| `common/model/PageVO.java` | 分页出参 |
| `common/model/BaseEntity.java` | 加自动填充注解 |
| `framework/config/MybatisPlusConfig.java` | 分页 + 乐观锁插件 |
| `framework/config/MyMetaObjectHandler.java` | 自动填充处理器 |
| `modules/article/entity/Article.java` | 加 `deleted`、`version` |
| `modules/article/dto/ArticleDTO.java` | 加 `version` |
| `modules/article/dto/ArticleQueryDTO.java` | 分页 + 筛选条件 |
| `modules/article/vo/ArticleVO.java` | 加 `version` |
| `modules/article/service/ArticleService.java` | `list` 改为 `page` |
| `modules/article/service/impl/ArticleServiceImpl.java` | 分页、乐观锁检查 |
| `modules/article/controller/ArticleController.java` | 列表改成分页接口 |
| `docker/mysql/init/01-schema.sql` | 建表加 `deleted`、`version` |

> 已有数据库需要手动加列（本次已执行）：
> ```sql
> ALTER TABLE article
>   ADD COLUMN deleted TINYINT NOT NULL DEFAULT 0 AFTER status,
>   ADD COLUMN version INT NOT NULL DEFAULT 0 AFTER deleted;
> ```

## 3. 核心代码讲解

### 3.1 分页

```java
@Bean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
    interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
    return interceptor;
}
```

```java
Page<Article> page = new Page<>(query.getPageNum(), query.getPageSize());
Page<Article> result = articleMapper.selectPage(page, wrapper);
return PageVO.of(records, result.getTotal(), result.getCurrent(), result.getSize());
```

- 分页插件负责拼 `LIMIT` 和查 `COUNT`。
- `PageVO` 只保留前端需要的字段，不把 MP 的 `Page` 直接暴露出去。

### 3.2 条件查询

```java
wrapper.like(StringUtils.hasText(query.getTitle()), Article::getTitle, query.getTitle())
       .eq(query.getStatus() != null, Article::getStatus, query.getStatus())
       .orderByDesc(Article::getCreateTime);
```

第一个参数是布尔条件：为 `true` 才拼接该条件。这样不用写一堆 `if`。

### 3.3 逻辑删除

```java
@TableLogic  // MyBatis-Plus：delete 实际执行 UPDATE deleted=1
private Integer deleted;
```

- 调用 `deleteById` 时，MP 实际执行 `UPDATE article SET deleted=1 WHERE id=?`
- 之后所有 `select` 自动追加 `deleted=0`，所以接口查不到，但数据库里数据还在

### 3.4 自动填充

```java
@TableField(fill = FieldFill.INSERT)         // 插入时填
private LocalDateTime createTime;

@TableField(fill = FieldFill.INSERT_UPDATE)  // 插入和更新时都填
private LocalDateTime updateTime;
```

```java
@Override
public void insertFill(MetaObject metaObject) {
    this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
}
```

字段标注 `fill`，再由 `MetaObjectHandler` 统一填值，业务代码不用手写时间。

### 3.5 乐观锁

```java
@Version  // MyBatis-Plus：更新时校验版本并自增
private Integer version;
```

更新时 MP 会生成：

```sql
UPDATE article SET ... , version = version + 1
WHERE id = ? AND version = ?
```

如果 `version` 已被别人改过，影响行数为 0；Service 里据此抛业务异常：

```java
int rows = articleMapper.updateById(article);
if (rows == 0) {
    throw new BusinessException(ErrorCode.CONCURRENT_UPDATE);
}
```

## 4. 运行与验证

```bash
cd backend
./mvnw spring-boot:run
```

```bash
B=http://localhost:9091

# 新增 3 条
for i in 1 2 3; do s=$((i % 2)); \
  curl -s -X POST "$B/api/articles" -H 'Content-Type: application/json' \
  -d "{\"title\":\"文章$i\",\"content\":\"内容$i\",\"status\":$s}"; echo; done

# 分页
curl -s "$B/api/articles?pageNum=1&pageSize=2"
# {"code":0,...,"data":{"records":[...],"total":3,"pageNum":1,"pageSize":2,"pages":2}}

# 条件查询
curl -s "$B/api/articles?title=文章&status=1&pageNum=1&pageSize=10"

# 分页参数越界
curl -s "$B/api/articles?pageNum=0&pageSize=1000"
# {"code":1000,"message":"pageSize: pageSize 不能超过 100; pageNum: pageNum 必须大于等于 1"}

# 逻辑删除
curl -s -X DELETE "$B/api/articles/1"
curl -s "$B/api/articles?pageNum=1&pageSize=10"     # 列表里没有 id=1
# 数据库里 id=1 仍在，只是 deleted=1

# 乐观锁
curl -s "$B/api/articles/2"                          # 记下 version，例如 0
curl -s -X PUT "$B/api/articles/2" -H 'Content-Type: application/json' \
  -d '{"title":"第一次更新","status":1,"version":0}'  # 成功，version 变 1
curl -s -X PUT "$B/api/articles/2" -H 'Content-Type: application/json' \
  -d '{"title":"第二次更新","status":1,"version":0}'  # {"code":3002,...}
```

## 5. 常见坑与排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 分页不生效，查了全表 | 没有注册 `PaginationInnerInterceptor` | 在 `MybatisPlusConfig` 里加插件 |
| 启动报 `NoClassDefFoundError: net/sf/jsqlparser` | 3.5.9+ 分页依赖被拆出 | 加 `mybatis-plus-jsqlparser` |
| 删除后数据还在 | 用了 `@TableLogic`，这是正常的逻辑删除 | 需要物理删除时单独写 SQL |
| 自动填充为 null | 字段没加 `@TableField(fill=…)`，或没注册 Handler | 检查注解和 `MetaObjectHandler` |
| 更新把没传的字段清空了 | `updateById` 默认只更新非 null 字段，但要确认 DTO 没传 null | 明确哪些字段允许更新 |
| 乐观锁不生效 | 没加 `@Version` 或没注册 `OptimisticLockerInnerInterceptor` | 两处都要有 |
| 乐观锁更新返回 0 | 版本号已被别人改过 | 提示用户刷新后重试（本项目返回 3002） |

## 6. 本篇讲解要点总结

- 分页 = 插件 + `Page` + `PageVO`，不暴露 MP 类型给前端
- 条件构造器用"布尔条件"控制拼接，省去 if
- 逻辑删除是"标记删除"，查询自动过滤
- 自动填充靠 `@TableField(fill)` + `MetaObjectHandler`
- 乐观锁靠 `@Version` + 拦截器，冲突时影响行数为 0

## 7. 过关自测

1. 分页插件没注册时，`selectPage` 会发生什么？
2. 为什么返回 `PageVO` 而不是直接返回 MP 的 `Page`？
3. 逻辑删除后，数据真的没了吗？查询为什么查不到？
4. 自动填充需要哪两样东西配合？
5. 乐观锁的 SQL 条件里为什么带 `version`？
6. 更新接口为什么要求前端把 `version` 带回来？
7. `updateById` 对 null 字段是怎么处理的？

## 8. 下一步预告

下一步：《05 - 事务管理》。
将实现"发布文章 + 写操作日志"的多表写入，验证 `@Transactional` 的原子性与回滚，并演示事务失效的常见场景。

## 9. 常见疑问

- **乐观锁的"防止并发覆盖"具体指什么？** 指"丢失更新"：A、B 同时打开同一篇文章（`version=0`），A 先提交成功（数据库 `version=1`），B 再用旧 `version=0` 提交时，`WHERE id=? AND version=0` 匹配不到，更新 0 行并返回 3002，从而避免 B 把 A 的修改覆盖掉。多人协作、同一用户多标签页、接口重试都可能触发。
- **多账号同时编辑的场景怎么造出来？** 第 8 步会由 ADMIN 创建 EDITOR 账号，两个账号各登录拿一个 token，同时编辑同一篇文章：先提交的成功，后提交的返回 3002。
- **逻辑删除和物理删除怎么选？** 业务数据（文章、订单）用逻辑删除便于追溯；日志、临时数据可物理删除。
- **乐观锁和悲观锁的区别？** 乐观锁假设冲突少，更新时校验版本；悲观锁直接锁行（`SELECT ... FOR UPDATE`），适合冲突多的场景。
- **`version` 一定要暴露给前端吗？** 要，否则前端拿不到旧版本号，乐观锁无法判断冲突。
- **Java 方法调用为什么不用 `await`？** Java 普通方法是同步阻塞执行：调用后执行完才走下一行，抛异常会立即中断后续代码；Tomcat 每个请求一个线程，阻塞的是当前请求线程。异步要用 `CompletableFuture` / `@Async` / WebFlux；本项目是同步模型，所以 `UserContext` 的 ThreadLocal 全程可用。
- **`eq`、`like` 是 SQL 吗？** 不是，是 MyBatis-Plus `LambdaQueryWrapper` 的方法：`eq(列, 值)` → `列 = ?`；`like(列, 值)` → `列 LIKE '%值%'`；`orderByDesc(列)` → `ORDER BY 列 DESC`；`Page` + 分页插件 → `LIMIT`。最终由 MP 生成 SQL，`?` 是占位符（PreparedStatement，防 SQL 注入）。
- **逻辑删除实际 SQL 是什么？** `deleteById(id)` → `UPDATE article SET deleted = 1 WHERE id = ? AND deleted = 0`；后续 `selectById` / `selectPage` 自动追加 `deleted = 0`。
- **`like` / `eq` 的三个参数分别是什么？** 第一个是 Java boolean 开关：true 才拼这段条件；第二个是列（`Article::getTitle` 方法引用，MP 解析成列名）；第三个是值（进入 `?` 占位符，`like` 会自动包 `%值%`）。两参数重载没有开关、永远拼；三参数等价于外面手写 `if`。

## 10. 注解速查（本篇新增）

| 注解 | 提供方 | 作用 |
|---|---|---|
| `@TableLogic` | MyBatis-Plus | 标记逻辑删除字段 |
| `@Version` | MyBatis-Plus | 标记乐观锁版本字段 |
| `@TableField(fill = …)` | MyBatis-Plus | 声明字段在插入/更新时自动填充 |
| `@Bean` | Spring | 把方法返回值注册为容器中的 Bean |
