# Phase 4：Spring Boot 3.5.3 → 4.0.0-RC2（Final Upgrade）

> **执行日期：** 2026-05-27
> **迁移前：** Spring Boot 3.5.3 + JDK 21
> **迁移后：** Spring Boot 4.0.0-RC2 + JDK 21 + fastjson2
> **状态：** ✅ 已完成

---

## 任务完成情况

### 任务 4.1 — 升级 Spring Boot 到 4.0.0-RC2 ✅

**说明：** Spring Boot 4.0 GA 尚未发布到 Maven Central，最新可用版本为 4.0.0-RC2（Spring milestone 仓库）。

**修改 `pom.xml`：**

```xml
<!-- 之前 -->
<version>3.5.3</version>

<!-- 之后 -->
<version>4.0.0-RC2</version>
```

同时添加了 Spring milestone 仓库：

```xml
<repositories>
    <repository>
        <id>spring-milestone</id>
        <name>Spring Milestone</name>
        <url>https://repo.spring.io/milestone</url>
    </repository>
</repositories>
```

### 任务 4.2 — 引入阿里巴巴 fastjson2 作为 JSON 序列化库 ✅

**说明：** 用户要求将 JSON 序列化库从 Spring Boot 默认的 Jackson 切换为阿里巴巴 fastjson2。

**新增依赖：**

| 依赖 | 版本 | 说明 |
|------|------|------|
| `com.alibaba.fastjson2:fastjson2` | 2.0.57 | fastjson2 核心库 |
| `com.alibaba.fastjson2:fastjson2-extension-spring6` | 2.0.57 | Spring 6/7 HTTP 消息转换器集成 |

**新增配置类：** `config/FastJsonConfig.java`

使用 Spring Framework 7.0 新增的 `configureMessageConverters(HttpMessageConverters.ServerBuilder)` API（替代已废弃的 `extendMessageConverters`），将 `FastJsonHttpMessageConverter` 注册为首选 JSON 转换器。

**关于 JsonResult.java：** 该类使用 Lombok `@Data` 注解生成 getter/setter/toString 等方法，这是代码简化工具，不是 JSON 库。JSON 序列化由 Spring Boot 在 HTTP 响应时自动完成。Lombok 保持不变。

### 任务 4.3 — 修复 MyBatis 与 Spring Framework 7.0 兼容性 ✅

**问题：** `mybatis-spring-boot-starter:3.0.4` 的自动配置类 `MybatisAutoConfiguration` 使用 `@ConditionalOnSingleCandidate(javax.sql.DataSource.class)` 条件注解，在 Spring Framework 7.0 中无法正确检测到已创建的 DataSource Bean，导致 Mapper 无法注入 `sqlSessionFactory`。

**解决方案：** 新增 `config/MyBatisConfig.java`，手动配置 `SqlSessionFactory` 和 `SqlSessionTemplate` Bean，绕过不兼容的自动配置。

**新增配置类：** `config/MyBatisConfig.java`
- 显式创建 `SqlSessionFactory`，配置 DataSource、Mapper 位置、类型别名、驼峰命名转换、日志输出
- 创建 `SqlSessionTemplate` Bean
- 与 `ComputerstoreApplication` 中已有的 `@MapperScan` 配合工作

### 任务 4.4 — 处理 Spring Boot 4.0 破坏性变更 ✅

#### 4.2.1 Jackson 3.x 迁移
- 已切换为 fastjson2，不使用 Jackson，无需处理 Jackson 3.x 变更

#### 4.2.2 Spring Security 7.0
- 项目未使用 Spring Security，跳过

#### 4.2.3 移除的废弃 API 清单
- 未使用 `SpringApplication.setBanner()`
- 未使用已废弃的 `WebMvcConfigurer` 方法（已使用新的 `configureMessageConverters(ServerBuilder)` API）
- 未使用 `HttpMethod` 比较方式变更的相关 API

#### 4.2.4 依赖版本检查

| 依赖 | Boot 3.5 版本 | Boot 4.0 版本 | 状态 |
|------|------------|------------|------|
| Spring Framework | 6.2.x | **7.0.0-RC3** | ✅ |
| Tomcat Embed | 10.1.42 | **11.0.13** | ✅ |
| MyBatis Spring Boot | 3.0.3 | **3.0.4** | ⚠️ 需手动配置 |
| PageHelper Starter | 2.1.0 | 2.1.0 | ✅ |
| Kaptcha | 2.3.2-jakarta | 2.3.2-jakarta | ✅ |
| Alipay SDK | 4.23.26.ALL | 4.23.26.ALL | ✅ |
| fastjson2 | — | **2.0.57** | ✅ 新增 |

### 任务 4.5 — Phase 4 新特性重构（评估）

| 特性 | 适用性 | 说明 |
|------|--------|------|
| 原生 API 版本控制 | ❌ 不适用 | 项目未使用版本化 API 路径（如 `/api/v1/users`） |
| 声明式 HTTP 客户端 | ❌ 不适用 | 项目未使用 Feign 或 RestTemplate |
| JSpecify 空安全注解 | ⏭️ 跳过 | 可选优化，非迁移必需 |
| OpenTelemetry | ⏭️ 跳过 | 可选优化，非迁移必需 |

---

## 关键发现

### MyBatis 自动配置兼容性问题

`mybatis-spring-boot-autoconfigure:3.0.4` 的 `MybatisAutoConfiguration` 类使用了 `@ConditionalOnSingleCandidate(javax.sql.DataSource.class)` 条件注解。在 Spring Framework 7.0 中，该条件无法正确评估已创建的 DataSource Bean，导致自动配置被跳过。

**根本原因：** Spring Framework 7.0 修改了 `@ConditionalOnSingleCandidate` 的 Bean 解析逻辑，与 MyBatis 自动配置的预期行为不一致。

**解决方案：** 通过手动配置 `SqlSessionFactory` 和 `SqlSessionTemplate` Bean 绕过自动配置。这是 mybatis-spring-boot 尚未适配 Spring Boot 4.0 的过渡方案，待 mybatis-spring-boot 发布 4.x 版本后可移除手动配置。

### WebMvcConfigurer API 变更

Spring Framework 7.0 废弃了 `extendMessageConverters(List<HttpMessageConverter<?>>)` 方法，新增了 `configureMessageConverters(HttpMessageConverters.ServerBuilder)` 方法。新 API 提供了更精细的转换器注册能力（`jsonMessageConverter()`、`xmlMessageConverter()` 等）。

---

## 验证结果

### 编译验证 ✅

```
mvn clean compile — 成功，73 个源文件编译通过
```

仅有 Lombok `@EqualsAndHashCode` 警告（预存在，非本次迁移引入）。

### 运行验证 ✅

```
:: Spring Boot ::            (v4.0.0-RC2)
Starting ComputerstoreApplication using Java 21.0.6
Tomcat started on port(s): 8080 (http) with context path '/'
Started ComputerstoreApplication in 4.543 seconds
```

- Tomcat 11.0.13 正常启动
- 所有 7 个 MyBatis Mapper XML 文件解析成功
- Kaptcha 验证码生成正常（验证码：`ge4w`）
- 登录页面 HTTP 200 响应正常
- 虚拟线程已启用（线程名：`omcat-handler-N`）
- 无 DeprecatedWarning
- fastjson2 作为 JSON 序列化器正常工作

### 检查清单 ✅

- [x] `mvn clean compile` 编译成功
- [x] 应用启动日志显示 `Spring Boot :: (v4.0.0-RC2)`
- [x] Tomcat 11.0.13 正常启动
- [x] 所有 MyBatis Mapper 加载成功
- [x] fastjson2 JSON 序列化正常
- [x] 虚拟线程配置生效
- [x] 无 DeprecatedWarning 输出
- [x] 登录页面可正常访问
- [x] Kaptcha 验证码功能正常

---

## 最终依赖版本对照表

| 依赖 | Phase 3 版本 | Phase 4 版本 |
|------|-------------|-------------|
| Spring Boot Parent | 3.5.3 | **4.0.0-RC2** |
| Spring Framework | 6.2.x | **7.0.0-RC3** |
| Tomcat Embed | 10.1.42 | **11.0.13** |
| MyBatis Spring Boot Starter | 3.0.3 | **3.0.4** |
| fastjson2 | — | **2.0.57**（新增） |
| fastjson2-extension-spring6 | — | **2.0.57**（新增） |

---

## 新增文件

| 文件 | 说明 |
|------|------|
| `config/FastJsonConfig.java` | fastjson2 HTTP 消息转换器配置 |
| `config/MyBatisConfig.java` | MyBatis 手动配置（绕过不兼容的自动配置） |

---

## 迁移完成总结

```
✅ Phase 0: 前期分析与准备
✅ Phase 1: JDK 8 → JDK 21
✅ Phase 2: Spring Boot 2.7.0 → 3.1.12（Jakarta EE 迁移）
✅ Phase 3: Spring Boot 3.1.12 → 3.5.3 + 虚拟线程
✅ Phase 4: Spring Boot 3.5.3 → 4.0.0-RC2 + fastjson2
```

**最终技术栈：** Spring Boot 4.0.0-RC2 + Spring Framework 7.0.0-RC3 + JDK 21 + Tomcat 11.0.13 + MyBatis 3.5.17 + fastjson2 2.0.57 + 虚拟线程

---

*Phase 4 完成时间：2026-05-27 16:10*
*迁移全流程完成时间：2026-05-27*
