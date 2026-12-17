# vela-boot

基于 **Java 21 + Spring Boot 3.5** 的现代 Java 后端开发基座（Parent POM + BOM + 按需自动装配 Starter），沉淀一套开箱即用、经生产验证的轻量技术栈与工程约定。

## 技术栈基线

| 领域 | 选型 | 说明 |
| --- | --- | --- |
| 运行时 / 框架 | Java 21（默认开启虚拟线程） + Spring Boot `3.5.15` | 统一父 POM、依赖仲裁与默认 `spring.threads.virtual.enabled=true` |
| 数据库 / ORM | PostgreSQL 16 + Druid `1.2.25` + MyBatis-Flex `1.11.8` + Flyway | 支持逻辑删除、枚举映射、审计监听、方言级数据权限 |
| 缓存 / 锁 | Redis 7 + Redisson `3.52.0` | 内置事务感知的分布式锁模板（事务提交后再解锁） |
| 认证鉴权 | Sa-Token `1.45.0` + `sa-token-redisson` | 轻量替代 Spring Security，支持多端设备隔离与 TTL 上下文 |
| 对象存储 | AWS SDK v2 `2.59.11`（`s3` + `url-connection-client`） | 兼容 RustFS / MinIO / S3，无废弃警告、不引入 `httpclient5` 劫持 Spring `RestClient` |
| 映射 / 并发 | MapStruct `1.6.3` + Lombok + `TransmittableThreadLocal` `2.14.5` | 固化 Maven APT 顺序与异步上下文透传 |
| 常用工具库 | `commons-lang3` `3.17.0`、`commons-collections4` `4.5.0`、`commons-io` `2.18.0`、`commons-text` `1.13.0` | 前三项随 `vela-core` 默认提供，`commons-text` 纳入 BOM 按需引入 |

> **AI 与团队集成文档**：完整的选型规则、完整 `pom.xml` / `application.yml` 模板、各 Starter 集成代码范式及避坑清单请查阅 [`docs/INTEGRATION.md`](docs/INTEGRATION.md)。

## 模块结构

- `vela-dependencies`：纯 BOM，集中管理 Vela 模块与三方依赖版本及排坑 exclusions。
- `vela-parent`：继承 `spring-boot-starter-parent:3.5.15`，固化 Java 21、UTF-8、APT 处理器链顺序及打包插件配置。
- `vela-core`：零框架耦合核心契约（`R`、`PageResult`、`MutationResult`、`BizException`、`DataConflictException`、`ContextUser`、`UserContext`、`DataScope`）。
- `vela-web-starter`：默认开启虚拟线程（`VelaVirtualThreadsEnvironmentPostProcessor` + 虚拟线程版 `velaAsyncExecutor`）、`Long -> String` 全局序列化 + `JsonCountSerializer`、`GlobalExceptionHandler`、CORS 配置、`VelaRestClientFactory`。
- `vela-data-starter`：Druid + MyBatis-Flex + Flyway、`BaseEntity` + 审计监听器、`EnableStatus`、`VelaDataPermissionDialect`、`DataExceptionHandler`。
- `vela-redis-starter`：Redisson + `VelaLockTemplate`（watchdog 续期 + `TransactionSynchronizationManager` 提交后释放锁）。
- `vela-auth-starter`：Sa-Token + 可选 Redisson DAO、放行 CORS 预检的登录与设备校验拦截器、`UserContextInterceptor`、`SessionContextCache`、`AuthExceptionHandler`。
- `vela-s3-starter`：`S3Transfer` + `S3Signer` + 白名单校验 + 脱敏异常 + JVM 代理拦截告警（`vela.s3.enabled=true` 启用）。
- `vela-example`：最小可运行参考工程与集成测试。

## 快速接入

### 方式一：通过 JitPack（零运维，推荐个人项目）

在业务项目 `pom.xml` 中添加 JitPack 仓库后引入 BOM 与所需 Starter（将 `<tag>` 替换为 GitHub Release 标签，如 `v0.1.0`）：

```xml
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
            <version>v0.1.0</version>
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
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

### 方式二：继承 `vela-parent`（GitHub Packages 或本地安装）

远程使用时，在 `~/.m2/settings.xml` 的 `<servers>` 中添加以下条目。环境变量分别设置为 GitHub 用户名和具备 `read:packages` 权限的个人访问令牌（classic），账号需有包读取权限。不要把令牌提交到项目。

```xml
<server>
    <id>github</id>
    <username>${env.GITHUB_ACTOR}</username>
    <password>${env.GITHUB_TOKEN}</password>
</server>
```

业务项目 `pom.xml`（本地安装可省略 `repositories`）：

```xml
<parent>
    <groupId>io.github.mofishless</groupId>
    <artifactId>vela-parent</artifactId>
    <version>0.1.1</version>
    <relativePath/>
</parent>

<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/mofishless/vela-boot</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.github.mofishless</groupId>
        <artifactId>vela-web-starter</artifactId>
    </dependency>
</dependencies>
```

建议在业务项目根目录放置一份 `lombok.config`（可直接复用本仓库根目录的 `lombok.config`），让 `@Lazy` 可被 `@RequiredArgsConstructor` 复制到构造参数。

## 本地构建与基础设施

```bash
# 全量编译与测试
mvn clean verify

# 安装到本地 Maven 仓库
mvn clean install -DskipTests

# 启动本地 PostgreSQL + Redis（加 --profile storage 一并启动 RustFS）
docker compose up -d
```
