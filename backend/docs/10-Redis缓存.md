# 第 10 步：Redis 缓存

## 0. 本篇目标

学完这一步，你能：

- 用 Redis 缓存文章详情，理解 Cache-Aside 模式
- 设计缓存 key 与 TTL
- 写操作后正确让缓存失效
- 处理缓存穿透，并知道击穿/雪崩的基本思路
- 让 Redis 故障时接口自动降级查库

## 1. 涉及知识点

| 概念 | 说明 | 前端类比 |
|---|---|---|
| Cache-Aside | 读缓存 → 没有查库 → 回写缓存 | 本地缓存 + 请求回源 |
| TTL | 缓存过期时间 | 缓存有效期 |
| 缓存穿透 | 查不存在的数据，每次都打到 DB | 无效请求刷接口 |
| 缓存击穿 | 热点 key 过期瞬间大量请求回源 | 热点数据同时失效 |
| 缓存雪崩 | 大量 key 同时过期 | 集体过期 |
| 缓存一致性 | 写操作后删缓存 | 数据变更后刷新缓存 |

## 2. 新增/修改文件清单

| 路径 | 作用 |
|---|---|
| `backend/pom.xml` | 加 `spring-boot-starter-data-redis` |
| `application.yml` | `spring.data.redis.*`、`app.cache.article-ttl-minutes` |
| `modules/article/service/impl/ArticleServiceImpl.java` | 详情缓存、写后失效、降级 |

## 3. 核心代码讲解

### 3.1 为什么加缓存

文章详情是"读多写少"的数据，每次都查 MySQL 不划算。
缓存后：

- 第一次：查库，写缓存
- 之后：直接读 Redis

本次实测：第一次 `0.163s`，第二次 `0.005s`，快了约 30 倍。

### 3.2 key 与 TTL

```java
private static final String ARTICLE_KEY_PREFIX = "article:detail:";
```

- key：`article:detail:16`
- 前缀带业务名，避免和别的业务 key 冲突
- TTL：`app.cache.article-ttl-minutes: 10`（10 分钟）

### 3.3 读流程（Cache-Aside）

```java
String cached = cacheGet(key);
if (cached != null) {
    if (NULL_MARKER.equals(cached)) {
        throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
    }
    return objectMapper.readValue(cached, ArticleVO.class);
}

Article article = articleMapper.selectById(id);
if (article == null) {
    cacheSet(key, NULL_MARKER, Duration.ofMinutes(1));   // 防穿透
    throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
}
ArticleVO vo = toVO(article);
cacheSet(key, objectMapper.writeValueAsString(vo), Duration.ofMinutes(articleTtlMinutes));
return vo;
```

### 3.4 写流程：更新/删除/发布后删缓存

```java
evictCache(id);  // delete article:detail:{id}
```

为什么是"删"而不是"更新缓存"：

- 更新缓存容易和数据库不一致（并发、部分字段）
- 删缓存更简单：下次读取自然回源

> 严格做法是**事务提交后再删**（`TransactionSynchronization` / `afterCommit`）。
> 本项目为简化在事务方法内删除；如果更新回滚，最多多删一次缓存，不会造成脏数据。

### 3.5 穿透 / 击穿 / 雪崩

| 问题 | 场景 | 本项目处理 |
|---|---|---|
| 穿透 | 一直查不存在的 id | 缓存 `__NULL__`，TTL 1 分钟 |
| 击穿 | 热点 key 过期瞬间大量回源 | 文档说明：可加互斥锁/逻辑过期，本项目未实现 |
| 雪崩 | 大量 key 同时过期 | 文档说明：TTL 加随机值/集群，本项目未实现 |

### 3.6 降级与序列化

**降级**：Redis 挂了不能让接口挂。

```java
private String cacheGet(String key) {
    try {
        return stringRedisTemplate.opsForValue().get(key);
    } catch (Exception e) {
        log.warn("Redis 读取失败，降级查库 key={}", key, e);
        return null;
    }
}
```

写缓存、删缓存同理：失败只记日志，不影响业务。

**序列化**：用 `StringRedisTemplate` + Jackson 手动转 JSON，避免 JDK 序列化的兼容问题。

## 4. 运行与验证

```bash
cd backend
./mvnw spring-boot:run
```

```bash
B=http://localhost:9091
EDITOR=$(curl -s -X POST "$B/api/auth/login" -H 'Content-Type: application/json' \
  -d '{"username":"editor","password":"editor123"}' | sed -nE 's/.*"token":"([^"]+)".*/\1/p')

# 第一次：未命中，回源
curl -w "\n[time=%{time_total}s]\n" "$B/api/articles/16" -H "Authorization: Bearer $EDITOR"

# 第二次：命中
curl -w "\n[time=%{time_total}s]\n" "$B/api/articles/16" -H "Authorization: Bearer $EDITOR"

# 查看 key / TTL
docker exec redis-local redis-cli ttl article:detail:16      # 600
docker exec redis-local redis-cli get article:detail:16

# 更新后缓存应被删除
curl -s -X PUT "$B/api/articles/16" -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $EDITOR" -d '{"title":"缓存失效验证","status":0,"version":0}'
docker exec redis-local redis-cli exists article:detail:16   # 0

# 查不存在的 id：空值缓存
curl -s "$B/api/articles/99999" -H "Authorization: Bearer $EDITOR"
docker exec redis-local redis-cli get article:detail:99999   # __NULL__
docker exec redis-local redis-cli ttl article:detail:99999   # 60
```

本次实际结果：

| 操作 | 结果 |
|---|---|
| 第一次查 16 | 未命中，`0.163s`，回源并写缓存 |
| 第二次查 16 | 命中，`0.005s` |
| Redis TTL | `600` 秒 |
| 更新 16 | 成功，`exists article:detail:16 = 0` |
| 更新后再查 | 未命中，返回新标题，随后重建缓存 |
| 查 99999 | `3001`，写入 `__NULL__`，TTL 60 |
| 再次查 99999 | `3001`，`0.0029s`，不再回源 |

## 5. 常见坑与排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 启动连不上 Redis | 端口/密码/容器没起 | 检查 `docker ps`、`redis-cli ping`、`spring.data.redis.*` |
| 缓存一直不命中 | key 前缀/序列化不一致 | 打印 key，确认读写用同一套 |
| 更新后还是旧数据 | 忘了删缓存 | update/delete/publish 都要 `evictCache` |
| 不存在的数据打爆 DB | 没做空值缓存 | 缓存 `__NULL__`，TTL 要短 |
| Redis 挂了接口全 500 | 没有降级 | 缓存操作 try/catch，失败回源 |
| 大量 key 同时过期 | TTL 固定 | TTL 加随机值/集群 |
| 缓存内容反序列化失败 | 结构变更/脏数据 | 捕获异常，删 key 回源 |

## 6. 本篇讲解要点总结

- 读多写少的数据适合缓存
- Cache-Aside：读缓存 → 回源 → 回写
- 写操作后删缓存，而不是更新缓存
- 空值缓存防穿透；TTL 加随机防雪崩；互斥锁防击穿
- Redis 故障要降级，不能拖垮接口
- 缓存一致性严格做法是"事务提交后删缓存"

## 7. 过关自测

1. Cache-Aside 的读流程是什么？
2. 为什么更新数据后是删缓存，而不是更新缓存？
3. 缓存穿透、击穿、雪崩分别是什么？
4. 空值缓存的 TTL 为什么不能太长？
5. Redis 挂了，接口应该怎样？
6. 为什么缓存 key 要加业务前缀？
7. 严格来说，删缓存应该放在事务提交前还是提交后？为什么？

## 8. 下一步预告

下一步：《11 - 接口文档、工程化与部署》。
加入 Knife4j、Actuator、Logback，并按"本地构建、上传服务器"的方式部署：后端 jar、前端 dist、Nginx 反代、Docker Compose（MySQL/Redis/应用）、备份与 2C2G 调优。

## 9. 常见疑问

- **缓存和 Redis 是一回事吗？** 不是。缓存是思路，Redis 只是常用的缓存中间件；也可以用本地 Caffeine。
- **为什么用 StringRedisTemplate 而不是 RedisTemplate？** 前者强制字符串，配合 Jackson 手动 JSON，序列化行为可控；后者默认 JDK 序列化，可读性差。
- **缓存一定要设 TTL 吗？** 建议要，作为一致性兜底；即使删缓存失败，TTL 也能让脏数据最终过期。

## 10. 注解速查（本篇新增）

| 注解 | 提供方 | 作用 |
|---|---|---|
| `@Value` | Spring | 读取 `app.cache.article-ttl-minutes` |
| 无新增框架注解 | — | 缓存主要用 `StringRedisTemplate` API |
