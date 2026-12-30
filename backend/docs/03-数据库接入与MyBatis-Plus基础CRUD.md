# 第 3 步：数据库接入与 MyBatis-Plus 基础 CRUD

## 0. 本篇目标

学完这一步，你能：

- 理解多环境配置（`application.yml` + `application-dev.yml`）
- 说清 Entity / DTO / VO 三者的分工
- 看懂 MyBatis-Plus 的 `BaseMapper` 为什么不用写 SQL
- 理解构造器注入（`private final` + `@RequiredArgsConstructor`）
- 跑通文章的新增、查询、修改、删除

## 1. 涉及知识点

| 概念 | 说明 | 前端类比 |
|---|---|---|
| 多环境配置 | 不同 profile 用不同数据源 | `.env.development` / `.env.production` |
| `BaseEntity` | 公共字段基类 | 前端公共类型 `BaseModel` |
| `Entity` | 和数据库表一一对应 | 后端返回的原始数据结构 |
| `DTO` | 入参形状 | 表单提交的数据类型 |
| `VO` | 出参形状 | 页面展示用的 ViewModel |
| `BaseMapper<T>` | MP 提供的通用 CRUD | 封装好的 `crudApi` |
| 构造器注入 | 依赖通过构造器传入 | 依赖注入（DI） |
| `BeanUtils.copyProperties` | 同名属性拷贝 | `Object.assign` / 展开运算符 |

## 2. 新增/修改文件清单

| 路径 | 作用 |
|---|---|
| `backend/pom.xml` | 加 MyBatis-Plus、MySQL 驱动 |
| `docker/docker-compose.yml` | 本地 MySQL + Redis 容器定义（MySQL 映射到宿主 3307） |
| `docker/mysql/init/00-user.sql` | 创建应用专用账号 `app` |
| `docker/mysql/init/01-schema.sql` | MySQL 首次启动建表 |
| `resources/application.yml` | 公共配置 + 默认 profile |
| `resources/application-dev.yml` | MySQL 数据源与 MyBatis-Plus 配置 |
| `common/model/BaseEntity.java` | 公共字段基类 |
| `framework/config/MybatisPlusConfig.java` | `@MapperScan` 扫描 Mapper |
| `modules/article/entity/Article.java` | 文章实体 |
| `modules/article/dto/ArticleDTO.java` | 文章入参 |
| `modules/article/vo/ArticleVO.java` | 文章出参 |
| `modules/article/mapper/ArticleMapper.java` | 数据访问层 |
| `modules/article/service/ArticleService.java` | 业务接口 |
| `modules/article/service/impl/ArticleServiceImpl.java` | 业务实现 |
| `modules/article/controller/ArticleController.java` | 接口层 |

> 已删除脚手架自带的 `application.properties`，统一改用 YAML。

## 3. 核心代码讲解

### 3.1 多环境配置

```yaml
# application.yml
spring:
  profiles:
    active: dev
```

```yaml
# application-dev.yml：本地 Docker MySQL（127.0.0.1:3307）
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3307/first_project?...
    username: ${MYSQL_USER:app}
    password: ${MYSQL_PASSWORD:app123456}
```

`spring.profiles.active` 决定加载哪个 `application-{profile}.yml`。
以后要加测试/生产环境，再补 `application-test.yml` / `application-prod.yml` 即可。

### 3.2 Entity / DTO / VO 的分工

```
前端请求 --ArticleDTO--> Controller --> Service --Article--> Mapper --> 数据库
前端响应 <--ArticleVO--- Controller <-- Service
```

- `Article`（Entity）：和表字段一一对应，只在 Service/Mapper 内部流转
- `ArticleDTO`：只放请求要传的字段，带校验注解
- `ArticleVO`：只放要返回给前端的字段

为什么不直接用 Entity 接请求/返回：会把 `createBy` 等内部字段暴露出去，且表结构一变接口就变。

### 3.3 BaseMapper 为什么不用写 SQL

```java
public interface ArticleMapper extends BaseMapper<Article> {
}
```

`BaseMapper<T>` 内置了 `insert/deleteById/updateById/selectById/selectList` 等方法，
MyBatis-Plus 根据实体上的 `@TableName`、`@TableId` 自动生成 SQL。
复杂查询再补充自定义方法或 XML。

### 3.4 构造器注入

```java
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {
    private final ArticleMapper articleMapper;
}
```

`@RequiredArgsConstructor` 为 `final` 字段生成构造器，Spring 用构造器完成注入。
比字段 `@Autowired` 更好：依赖不可变、单测可直接 `new`、循环依赖启动就报错。

### 3.5 DTO → Entity → VO

```java
BeanUtils.copyProperties(dto, article);  // Spring：同名属性拷贝
```

只用一行完成字段搬运，前提是**同名同类型**。这是企业里常见的转换方式；
字段多、映射复杂时，也可以手写 set 或引入 MapStruct。

### 3.6 路由约定

| 方法 | 路径 | 含义 |
|---|---|---|
| `POST` | `/api/articles` | 新增 |
| `GET` | `/api/articles/{id}` | 详情 |
| `GET` | `/api/articles` | 列表 |
| `PUT` | `/api/articles/{id}` | 修改 |
| `DELETE` | `/api/articles/{id}` | 删除 |

## 4. 运行与验证

### 4.1 默认（MySQL）

先确认本地 Docker MySQL 已启动（本机容器 `mysql-local`，宿主端口 3307）：

```bash
docker ps | grep mysql      # 应看到 3307->3306
cd backend
./mvnw spring-boot:run
```

另开终端：

```bash
# 新增
curl -s -X POST http://localhost:9091/api/articles \
  -H 'Content-Type: application/json' \
  -d '{"title":"第一篇文章","content":"hello","status":1}'
# {"code":0,"message":"success","data":1,...}

# 详情
curl -s http://localhost:9091/api/articles/1
# {"code":0,...,"data":{"id":1,"title":"第一篇文章","status":1,...}}

# 列表
curl -s http://localhost:9091/api/articles
# {"code":0,...,"data":[ ... ]}

# 修改
curl -s -X PUT http://localhost:9091/api/articles/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"改过的标题","content":"world","status":0}'
# {"code":0,"message":"success","data":null,...}

# 删除
curl -s -X DELETE http://localhost:9091/api/articles/1
# {"code":0,"message":"success","data":null,...}

# 查不存在的 id
curl -s http://localhost:9091/api/articles/999
# {"code":3001,"message":"数据不存在",...}
```

控制台能看到 MP 打印的 SQL（`log-impl: StdOutImpl`），例如：

```
==>  Preparing: INSERT INTO article ( title, content, status ) VALUES ( ?, ?, ? )
==> Parameters: 第一篇文章(String), hello(String), 1(Integer)
```

> 用仓库自带的 compose 起 MySQL（端口 3307、库 `first_project`、应用账号 `app`）：
> `docker compose -f docker/docker-compose.yml up -d mysql`

## 5. 常见坑与排查

| 现象 | 原因 | 解决 |
|---|---|---|
| 启动报 `Connection refused` | 本地 MySQL 没起，或端口不是 3307 | 启动 Docker 容器，确认 `docker ps` 里 `3307->3306`；端口不同就改 `application-dev.yml` |
| `Table 'first_project.article' doesn't exist` | 建表脚本没执行 | 手动执行 `docker/mysql/init/01-schema.sql`，或删库重建容器 |
| `Invalid bound statement (not found)` | `@MapperScan` 扫得太宽（把 Service 接口也当 Mapper）或没扫到 mapper 包 | 用 `com.hutao.backend.modules.**.mapper` 这种只扫 mapper 子包的写法 |
| 查出来字段是 null | 列名与属性名没对应上 | 确认 `map-underscore-to-camel-case: true` |
| 新增后 id 为空 | 主键策略不对 | 实体主键加 `@TableId(type = IdType.AUTO)` |
| 9091 被占用 | 已有一个实例在跑 | 换端口 `--server.port=9092` 或停掉旧实例 |
| 修改时把 id 也改了 | DTO 里带了 id 并被拷贝 | DTO 不放 id，id 从路径参数取 |

## 6. 本篇讲解要点总结

- 默认 dev 连真实 MySQL，靠 profile 管理不同环境的差异
- Entity 对应表、DTO 收请求、VO 发响应，三者不要混用
- `BaseMapper` 提供单表 CRUD，复杂查询才写 SQL
- 构造器注入优于字段注入
- `BeanUtils.copyProperties` 做同名属性转换，注意"同名同类型"
- Controller 只做接参、调 Service、包 Result

## 7. 过关自测

1. 为什么不把 `spring.profiles.active` 写死成 dev？
2. Entity、DTO、VO 各自负责什么？为什么不让 Entity 直接当接口入参/出参？
3. `BaseMapper` 的 `insert` 为什么能把自增 id 回填到实体？
4. 构造器注入相比字段 `@Autowired` 有哪些好处？
5. `@MapperScan` 不生效时会出现什么错误？怎么排查？
6. `BeanUtils.copyProperties(dto, article)` 的前提是什么？
7. 现在的新增是"单表插入"，还没有事务；如果以后要同时写两张表，应该怎么做？（第 5 步会讲）

## 8. 下一步预告

下一步：《04 - MyBatis-Plus 进阶》。
将加入分页插件、条件查询、逻辑删除、自动填充、乐观锁，并把列表接口改成分页返回 `PageVO`。

## 9. 注解速查（本篇新增）

| 注解 | 提供方 | 作用 |
|---|---|---|
| `@TableName` | MyBatis-Plus | 指定实体对应的表名 |
| `@TableId` | MyBatis-Plus | 标记主键及主键生成策略 |
| `@Configuration` | Spring | 声明配置类 |
| `@MapperScan` | MyBatis | 扫描并注册 Mapper 接口 |
| `@Service` | Spring | 注册业务层 Bean |
| `@RequiredArgsConstructor` | Lombok | 为 final 字段生成构造器 |
| `@PathVariable` | Spring Web | 取 URL 路径中的变量 |
| `@PutMapping` | Spring Web | 映射 HTTP PUT |
| `@DeleteMapping` | Spring Web | 映射 HTTP DELETE |
| `@NotNull` | Jakarta Bean Validation | 不能为 null |
| `@Size` | Jakarta Bean Validation | 字符串/集合长度限制 |

## 10. 常见疑问

- **Service 为什么要接口 + Impl、还要 `impl` 目录？** Java 一个文件只能有一个 public 类型；`impl/` 收纳实现，天然支持多实现。这是约定而非强制，单实现时直接写一个 `@Service` 类也合法。
- **Controller 和 Service 方法同名会误解吗？** 不会；同一业务动作跨层同名很常见。若依是另一种流派：Controller `list/add/edit/remove`，Service `select/insert/update/delete`。
- **本地 MySQL 为什么是 3307、账号为什么不是 root？** Docker 端口映射到 3307；应用用最小权限 `app` 账号，root 只用于建库授权。
- **`application.yml` 各项是什么意思？** 已逐项注释，见 `application-dev.yml`。
- **多实现在哪里用？** 第 9 步"内容审核策略"：直通 vs 关键词，按 `app.audit.mode` 切换。
- **`ArticleServiceImpl` 在哪里被使用？** 没有被直接 `new`；它在 `ArticleController` 里通过接口 `ArticleService` 注入，create/update/publish/delete/getById/page 六个方法调用它；Spring 按接口类型匹配到唯一实现 `ArticleServiceImpl`。
- **`ArticleServiceImpl` 的构造器参数是谁传的？** 没人手写 `new`；Spring 启动时按构造器参数类型从容器里找 Bean（Mapper 代理、`OperationLogServiceImpl`、当前启用的审核实现、`StringRedisTemplate`、`ObjectMapper`）并传入。找不到会报 `NoSuchBeanDefinitionException`，有多个会报 `NoUniqueBeanDefinitionException`。
- **`@Autowired` 是什么？项目里为什么不用？** Spring 的依赖注入注解，可标在字段/构造器/setter 上，按类型从容器里找 Bean 注入。字段注入写起来短，但不能 `final`、依赖隐藏、难单测；项目统一用构造器注入（`@RequiredArgsConstructor`），单构造器时 Spring 会自动使用，连 `@Autowired` 都不用写。多实现时配合 `@Qualifier` / `@Primary` / 条件装配。
- **`@MapperScan` 里的 `.mapper` 是文件扩展名吗？** 不是，是包名（目录）；`**` 匹配任意层级子包，最终扫描名为 `mapper` 的包里的 Mapper 接口（如 `ArticleMapper.java`）。IDEA 的 Project 视图默认隐藏源目录下 `.java` 扩展名，用类/接口图标区分；可在 Settings → Editor → General → Editor Tabs 勾选 "Show file extensions" 让编辑器标签显示后缀。
- **`map-underscore-to-camel-case` 去掉会怎样？** 删除该行不会变（MyBatis-Plus 默认就是 true）；显式设为 `false` 时，MP 用 Java 属性名当列名（`createBy`、`authorId`），SQL 报 `Unknown column 'createBy' in 'field list'`，接口统一返回 5000。实测登录接口返回 `{"code":5000,...}`。
