# vela-boot 项目集成指南（面向开发者与 AI 辅助开发）

本文档用于指导开发者与 AI 编程助手（如 Codex、Claude Code、Cursor）基于 `vela-boot` 快速初始化和集成新的 Java 21 + Spring Boot 3.5 后端服务，确保技术选型、依赖管理、编码约定和常见避坑规则保持一致。

---

## 1. 核心设计原则与模块选型矩阵

引入依赖时遵循 **按需引入 Starter** 原则，禁止为了省事引入无关中间件。

| 场景 / 需求 | 必选 / 可选模块 | 自动获得的能力 |
| --- | --- | --- |
| 所有业务服务（推荐） | `parent`: `vela-parent`（或 BOM: `vela-dependencies`） | Java 21、Spring Boot `3.5.15`、统一三方版本、Lombok/MapStruct/MyBatis-Flex APT 顺序、打包排除 Lombok |
| HTTP / REST 服务 | `vela-web-starter` | 默认开启虚拟线程、`R`/`PageResult`/`MutationResult`、全局 `Long -> String` + `JsonCountSerializer`、`GlobalExceptionHandler`、TTL 虚拟线程 `velaAsyncExecutor`、`VelaRestClientFactory`、Apache Commons（`lang3`/`collections4`/`io`） |
| 关系型数据库 | `vela-data-starter` + 数据库驱动（如 `postgresql` + `flyway-database-postgresql`） | Druid + MyBatis-Flex + Flyway、`BaseEntity` + 审计监听、`EnableStatus`、`VelaDataPermissionDialect`、`DataExceptionHandler` |
| Redis / 分布式锁 | `vela-redis-starter` | Redisson + `VelaLockTemplate`（Watchdog 续期 + Spring 事务提交后再释放锁） |
| 登录与权限控制 | `vela-auth-starter`（分布式部署需加 `sa-token-redisson` + `vela-redis-starter`） | Sa-Token、CORS 预检放行登录拦截器、多端设备隔离拦截器、`UserContextInterceptor`、`SessionContextCache`、`AuthExceptionHandler` |
| 对象存储（S3 / RustFS / MinIO） | `vela-s3-starter` | `S3Transfer`（流式上传下载）、`S3Signer`（预签名直传直下）、白名单校验、脱敏异常、JVM 代理拦截告警 |
| 消息队列（按需） | `spring-boot-starter-amqp`（由 BOM 托管） | RabbitMQ 客户端 |

---

## 2. 仓库接入方式与完整 `pom.xml` 模板

### 方式 A：通过 JitPack 接入（推荐个人项目，打 Tag 即用）

将 `<tag>` 替换为 `vela-boot` 仓库的 Release 标签（如 `v0.1.0`）：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.5.15</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>demo-service</artifactId>
    <version>0.1.0-SNAPSHOT</version>

    <properties>
        <java.version>21</java.version>
        <vela.version>v0.1.0</vela.version>
        <mapstruct.version>1.6.3</mapstruct.version>
        <lombok-mapstruct-binding.version>0.2.0</lombok-mapstruct-binding.version>
        <mybatis-flex.version>1.11.8</mybatis-flex.version>
    </properties>

    <repositories>
        <repository>
            <id>jitpack.io</id>
            <url>https://jitpack.io</url>
        </repository>
    </repositories>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>com.github.mofishless.vela-boot</groupId>
                <artifactId>vela-dependencies</artifactId>
                <version>${vela.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <dependencies>
        <dependency>
            <groupId>com.github.mofishless.vela-boot</groupId>
            <artifactId>vela-web-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.mofishless.vela-boot</groupId>
            <artifactId>vela-data-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.mofishless.vela-boot</groupId>
            <artifactId>vela-redis-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.mofishless.vela-boot</groupId>
            <artifactId>vela-auth-starter</artifactId>
        </dependency>
        <!-- 分布式会话存储（搭配 vela-redis-starter 时引入） -->
        <dependency>
            <groupId>cn.dev33</groupId>
            <artifactId>sa-token-redisson</artifactId>
        </dependency>
        <dependency>
            <groupId>com.github.mofishless.vela-boot</groupId>
            <artifactId>vela-s3-starter</artifactId>
        </dependency>

        <!-- 数据库驱动与 Flyway 方言（以 PostgreSQL 为例；若用 MySQL 则替换为 mysql-connector-j + flyway-mysql） -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- DTO 映射与 Lombok -->
        <dependency>
            <groupId>org.mapstruct</groupId>
            <artifactId>mapstruct</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <configuration>
                    <parameters>true</parameters>
                    <annotationProcessorPaths>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                            <version>${lombok.version}</version>
                        </path>
                        <path>
                            <groupId>org.mapstruct</groupId>
                            <artifactId>mapstruct-processor</artifactId>
                            <version>${mapstruct.version}</version>
                        </path>
                        <path>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok-mapstruct-binding</artifactId>
                            <version>${lombok-mapstruct-binding.version}</version>
                        </path>
                        <path>
                            <groupId>com.mybatis-flex</groupId>
                            <artifactId>mybatis-flex-processor</artifactId>
                            <version>${mybatis-flex.version}</version>
                        </path>
                    </annotationProcessorPaths>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 方式 B：直接继承 `vela-parent`（GitHub Packages / 本地 `mvn install`）

继承 `vela-parent` 后无需在业务项目重复编写 `<properties>`、BOM 导入和 `maven-compiler-plugin` APT 顺序：

```xml
<parent>
    <groupId>io.github.mofishless</groupId>
    <artifactId>vela-parent</artifactId>
    <version>0.1.0-SNAPSHOT</version>
    <relativePath/>
</parent>
```

> **必配文件**：在业务项目根目录创建 `lombok.config`（允许 `@Lazy` 复制到 `@RequiredArgsConstructor` 构造参数，便于断开 Service 间循环依赖）：
> ```properties
> config.stopBubbling = true
> lombok.copyableAnnotations += org.springframework.context.annotation.Lazy
> ```

---

## 3. 标准包结构与分层约定

推荐按业务域拆分模块，每个模块保持一致的分层目录：

```text
com.example.app
├── AppApplication.java            # @SpringBootApplication + @MapperScan("com.example.app.**.mapper")
├── auth/                          # 登录、StpInterface、ContextUserProvider 实现
└── module/
    └── order/
        ├── controller/            # REST 控制器：参数 @Valid 校验、@SaCheckPermission、返回 R<T>
        ├── service/               # 业务接口及 impl/ 实现
        ├── entity/                # 数据库实体（继承 BaseEntity，挂审计监听器）
        ├── mapper/                # MyBatis-Flex BaseMapper<Entity>
        ├── converter/             # MapStruct @Mapper(componentModel = "spring")
        ├── param/                 # 请求入参（优先使用 Java record + Bean Validation 注解）
        └── result/                # 响应出参（分页 paginateAs 映射目标须使用可变 POJO，其余可用 record）
```

---

## 4. 全量配置参考（`application.yml`）

```yaml
server:
  port: 8080

spring:
  application:
    name: demo-service
  # vela-web-starter 默认已通过 EnvironmentPostProcessor 开启虚拟线程；
  # 如需关闭只需显式覆盖为 false：
  threads:
    virtual:
      enabled: true
  datasource:
    url: jdbc:postgresql://${DB_HOST:127.0.0.1}:${DB_PORT:5432}/${DB_NAME:app}
    username: ${DB_USERNAME:app}
    password: ${DB_PASSWORD:app123}
    driver-class-name: org.postgresql.Driver
    druid:
      initial-size: 5
      min-idle: 5
      max-active: 20
      max-wait: 5000
      validation-query: SELECT 1
      test-while-idle: true
      test-on-borrow: false
      keep-alive: true
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      database: 0
      timeout: 3000ms
  flyway:
    enabled: true
    locations: classpath:db/migration
    encoding: UTF-8
    baseline-on-migrate: true
    baseline-version: 1
    validate-on-migrate: true

mybatis-flex:
  global-config:
    print-banner: false
    normal-value-of-logic-delete: 0
    deleted-value-of-logic-delete: 1
  configuration:
    map-underscore-to-camel-case: true

sa-token:
  token-name: Authorization
  timeout: 2592000
  active-timeout: -1
  is-concurrent: false
  # 多端隔离必须为 false：否则后登录端会覆盖先登录端的设备类型
  is-share: false
  token-style: uuid
  is-read-cookie: false
  is-read-header: true
  is-log: false

vela:
  web:
    long-to-string: true
    global-exception-handler: true
    cors:
      enabled: true
      allowed-origin-patterns: ["*"]
      exposed-headers: ["Authorization"]
    async:
      enabled: true
      virtual-threads: true
      thread-name-prefix: "vela-async-"
      concurrency-limit: -1
  scheduling:
    # 定时任务默认关闭；需要 @Scheduled 时设为 true（隔离验证环境可随时设为 false 关闭）
    enabled: false
  data:
    data-permission:
      enabled: false
      db-type: POSTGRE_SQL
      tables: ["biz_order"]
      created-by-column: created_by
      created-org-no-column: created_org_no
      id-column: id
  auth:
    enabled: true
    login-interceptor-enabled: true
    user-context-interceptor-enabled: true
    session-context-key: "vela:context-user"
    exclude-paths:
      - /api/auth/login
      - /api/public/**
      - /error
      - /favicon.ico
      - /actuator/**
    device-rules:
      - include-paths: ["/api/admin/**"]
        allowed-devices: ["web"]
        denied-message: "当前登录态不是管理后台会话"
      - include-paths: ["/api/client/**"]
        allowed-devices: ["client"]
        denied-message: "当前登录态不是客户端会话"
  s3:
    enabled: false
    endpoint: ${VELA_S3_ENDPOINT:http://127.0.0.1:9000}
    public-endpoint: ${VELA_S3_PUBLIC_ENDPOINT:}
    region: us-east-1
    bucket: ${VELA_S3_BUCKET:default}
    access-key: ${VELA_S3_ACCESS_KEY:}
    secret-key: ${VELA_S3_SECRET_KEY:}
    path-style-access: true
    presign-ttl: 15m
    connect-timeout: 5s
    read-timeout: 30s
```

---

## 5. 各模块集成代码范式

### 5.1 虚拟线程与异步上下文透传

- 引入 `vela-web-starter` 后，`VelaVirtualThreadsEnvironmentPostProcessor` 自动设置 `spring.threads.virtual.enabled=true`，Tomcat 请求线程及 Spring 异步/调度任务默认运行在 Java 21 虚拟线程上。
- 默认异步执行器 `velaAsyncExecutor` 使用 `SimpleAsyncTaskExecutor`（开启虚拟线程）并经 `TtlExecutors.getTtlExecutor` 包装，`@Async("velaAsyncExecutor")` 内部可直接调用 `UserContext.getUserId()`、`UserContext.getOrgNo()`。
- **注意**：虚拟线程下应避免在 `synchronized` 代码块内执行阻塞 I/O（数据库、网络调用），需要互斥时优先使用 `ReentrantLock` 或 `VelaLockTemplate`。

### 5.2 统一响应、雪花 ID 与计数序列化

```java
public record OrderSummaryResult(
        Long id, // 自动序列化为 JSON String（防止 JS > 2^53 精度丢失）
        @JsonSerialize(using = JsonCountSerializer.class)
        Long itemCount // 显式按 JSON Number 输出
) {
}
```

- 控制器统一返回 `R<T>`，分页列表返回 `R<PageResult<T>>`（由 `PageResults.of(flexPage)` 转换）。
- 业务错误直接 `throw new BizException("订单已取消")`（400）；并发版本冲突抛 `DataConflictException`（409）。
- 自定义 `@RestControllerAdvice` 时，务必设置 `@Order(Ordered.HIGHEST_PRECEDENCE + 200)` 等高于 `Ordered.LOWEST_PRECEDENCE` 的优先级，避免被 `GlobalExceptionHandler` 的兜底 `Exception` 拦截。

### 5.3 MyBatis-Flex 实体、审计、逻辑删除与数据权限

```java
@Data
@EqualsAndHashCode(callSuper = true)
@Table(value = "biz_order", onInsert = AuditInsertListener.class, onUpdate = AuditUpdateListener.class)
public class BizOrder extends BaseEntity {

    @Id(keyType = KeyType.Generator, value = "snowFlakeId")
    private Long id;

    private String orderNo;

    private EnableStatus status;

    @Column(isLogicDelete = true)
    private Integer deleted;
}
```

- 建表迁移统一放在 `src/main/resources/db/migration/V1__init.sql`、`V2__xxx.sql`，由 Flyway 自动执行。
- 开启 `vela.data.data-permission.enabled=true` 并配置 `tables` 后，对目标表的 `SELECT` 查询会自动按 `UserContext.get().getDataScope()` 拼接 `created_by` / `created_org_no` 过滤条件（零额外查库）。

### 5.4 Sa-Token 登录、快照缓存与权限回源

```java
// 1. 登录时签发设备类型并写入 ContextUser 快照
StpUtil.login(user.getId(), "web");
sessionContextCache.saveCurrent(ContextUser.builder()
        .userId(user.getId())
        .username(user.getUsername())
        .nickname(user.getNickname())
        .orgNo(user.getOrgNo())
        .roles(roleCodes)
        .permissions(permissions)
        .dataScope(dataScope)
        .build());
```

```java
// 2. 实现 ContextUserProvider，在会话快照被清理或失效时自动回源重建
@Component
@RequiredArgsConstructor
public class AppContextUserProvider implements ContextUserProvider {

    @Override
    public ContextUser loadByUserId(long userId) {
        // 查询用户并解析 DataScope 返回；角色/权限可置 null 交由 StpInterface 按需回源
        return ...;
    }
}
```

```java
// 3. 实现 Sa-Token StpInterface，优先读会话快照减少查库
@Component
@RequiredArgsConstructor
public class AppStpInterface implements StpInterface {

    private final SessionContextCache sessionContextCache;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        ContextUser cached = sessionContextCache.getByLoginId(loginId);
        if (cached != null && cached.getPermissions() != null) {
            return cached.getPermissions();
        }
        return loadPermissionsFromDb(Long.parseLong(String.valueOf(loginId)));
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        ContextUser cached = sessionContextCache.getByLoginId(loginId);
        if (cached != null && cached.getRoles() != null) {
            return cached.getRoles();
        }
        return loadRolesFromDb(Long.parseLong(String.valueOf(loginId)));
    }
}
```

- 角色/权限发生变更时，调用 `sessionContextCache.evictByLoginId(userId)` 立即失效缓存快照。

### 5.5 事务感知分布式锁（`VelaLockTemplate`）

```java
@Transactional(rollbackFor = Exception.class)
public void payOrder(Long orderId) {
    velaLockTemplate.run("order:pay:" + orderId, Duration.ofSeconds(5), () -> {
        // 在锁与事务保护下更新订单；
        // VelaLockTemplate 会自动等到事务 commit/rollback 完成后再释放锁
    });
}
```

### 5.6 对象存储（`S3Transfer` / `S3Signer`）

- **后端中转上传/下载**：注入 `S3Transfer`，调用 `upload(key, inputStream, contentLength, contentType)` / `download(key, outputStream)` / `stat(key)` / `delete(key)`。
- **客户端直传/直下**：注入 `S3Signer`，调用 `signUpload(key, contentType)` 或 `signDownload(key, "导出报表.xlsx")`，把返回的 `PresignedUrl`（含 `url`、`method`、`headers`、`expiresAt`）返回给前端；客户端直传完成后由后端调用 `s3Transfer.stat(key)` 确认文件落盘。

### 5.7 外部 HTTP 调用（`VelaRestClientFactory`）

```java
RestClient client = VelaRestClientFactory.builder("https://api.example.com", Duration.ofSeconds(5), Duration.ofSeconds(15))
        .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
        .build();
```

---

## 6. AI 辅助开发必读避坑清单

将 `vela-boot` 交给 AI 生成代码时，建议要求 AI 严格遵守以下约束：

1. **不要用 `@JsonFormat(shape = JsonFormat.Shape.NUMBER)` 覆盖 `Long -> String`**：它压不过全局注册的 `ToStringSerializer`，必须使用 `@JsonSerialize(using = JsonCountSerializer.class)`。
2. **MyBatis-Flex `paginateAs` 的目标类不要用 `record`**：MyBatis-Flex 逐列反射映射依赖无参构造器与 setter，分页结果行项请使用 Lombok `@Data` POJO。
3. **MyBatis-Flex `likeLeft` 与 `likeRight` 语义**：`likeLeft("abc")` 生成 `'abc%'`（前缀匹配），`likeRight("abc")` 生成 `'%abc'`（后缀匹配），与 MyBatis-Plus 相反。
4. **不要向 `vela-s3-starter` 或业务工程重新引入 `apache5-client` / `httpclient5`**：`httpclient5` 出现在 classpath 会导致 Spring Boot 自动把 `RestClient` 默认底层从 JDK `HttpClient` 切换为 Apache HttpComponents 5；`vela-s3-starter` 已改用无侵入、无废弃警告的 `url-connection-client`。
5. **自定义 `@RestControllerAdvice` 必须声明 `@Order`**：优先级须高于 `Ordered.LOWEST_PRECEDENCE`（如 `Ordered.HIGHEST_PRECEDENCE + 200`），否则会被 `GlobalExceptionHandler` 的兜底处理吞掉。
6. **多端隔离场景不要把 `sa-token.is-share` 设为 `true`**：否则不同设备共享同一 Token，后登录设备会覆盖先登录设备的 `loginDeviceType`。
7. **代码注释规范**：新增对外类、接口、枚举、配置属性与公共方法均需按标准 Javadoc（`/** ... */`，标注 `@param`、`@return`、`@throws`）编写注释，避免无意义的碎片化行内注释。
