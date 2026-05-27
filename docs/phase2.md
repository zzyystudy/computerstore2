# Phase 2：Spring Boot 2.7.0 → 3.1.12（Jakarta EE 迁移）

> **执行日期：** 2026-05-27
> **迁移前：** Spring Boot 2.7.0 + JDK 21（编译目标 17）
> **迁移后：** Spring Boot 3.1.12 + JDK 21（编译目标 21）
> **状态：** ✅ 已完成

---

## 任务完成情况

### 任务 2.1 — 升级 Spring Boot 版本到 3.1.12 ✅

**修改 `pom.xml`：**

```xml
<!-- 之前 -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>2.7.0</version>
</parent>

<!-- 之后 -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.1.12</version>
</parent>
```

### 任务 2.2 — Jakarta EE 命名空间全局替换 ✅

**替换范围：** 12 个 Java 文件，17 条 import 语句

| 旧包名 | 新包名 |
|--------|--------|
| `javax.servlet.*` | `jakarta.servlet.*` |

**已替换的文件：**

| 文件 | 替换的 import |
|------|--------------|
| `controller/KaptchaController.java` | `ServletOutputStream`, `HttpServletRequest`, `HttpServletResponse` |
| `controller/UserController.java` | `HttpSession` |
| `controller/OrderController.java` | `HttpSession` |
| `controller/FileController.java` | `HttpSession` |
| `controller/FavoritesController.java` | `HttpSession` |
| `controller/CartController.java` | `HttpSession` |
| `controller/BaseController.java` | `HttpSession` |
| `controller/AliPayController.java` | `HttpServletRequest`, `HttpServletResponse` |
| `controller/AddressController.java` | `HttpSession` |
| `service/IUserService.java` | `HttpSession` |
| `service/impl/IUserServiceImpl.java` | `HttpSession` |
| `interceptor/LoginInterceptor.java` | `HttpServletRequest`, `HttpServletResponse`, `HttpSession` |

**未修改的部分：**
- `javax.imageio.ImageIO`（KaptchaController.java）— 属于 `java.desktop` 模块，无需迁移

### 任务 2.3 — 依赖升级 ✅

#### 2.3.1 MyBatis Spring Boot Starter

| 项目 | 旧版本 | 新版本 | 原因 |
|------|--------|--------|------|
| mybatis-spring-boot-starter | 2.2.2 | 3.0.3 | Jakarta EE 兼容 |

#### 2.3.2 MySQL Connector

| 项目 | 旧值 | 新值 | 原因 |
|------|------|------|------|
| groupId | `mysql` | `com.mysql` | 旧 artifactId 已废弃 |
| artifactId | `mysql-connector-java` | `mysql-connector-j` | Maven Central 更名 |

#### 2.3.3 PageHelper 分页插件

| 项目 | 旧值 | 新值 | 原因 |
|------|------|------|------|
| artifactId | `pagehelper` | `pagehelper-spring-boot-starter` | 自动配置，Jakarta 兼容 |
| version | 3.7.4 | 2.1.0 | 支持 Spring Boot 3.x |

**附带变更：**
- 移除 `ComputerstoreApplication.java` 中手动配置的 `@Bean PageHelper`
- 更新 `application.yml` 中 PageHelper 配置：`dialect` → `helper-dialect`

#### 2.3.4 Kaptcha 验证码库

| 项目 | 旧值 | 新值 | 原因 |
|------|------|------|------|
| groupId | `com.github.penggle` | `top.rwocj` | Jakarta Servlet 兼容 fork |
| artifactId | `kaptcha` | `kaptcha` | 保持不变 |
| version | 2.3.2 | 2.3.2-jakarta | 使用 `jakarta.servlet-api:6.0.0` |

**说明：** `top.rwocj:kaptcha:2.3.2-jakarta` 是原 `com.github.penggle:kaptcha:2.3.2` 的 Jakarta 兼容 fork，包名 `com.google.code.kaptcha` 保持不变，为 drop-in 替换。

### 任务 2.4 — 编译目标升级到 JDK 21 ✅

Spring Boot 3.1.12 内置的 Spring Framework 6.0.x 的 ASM 库支持 JDK 21 class 文件（major version 65），因此可以将编译目标从 17 升级到 21。

```xml
<!-- 之前 -->
<java.version>17</java.version>
<maven.compiler.source>17</maven.compiler.source>
<maven.compiler.target>17</maven.compiler.target>

<!-- 之后 -->
<java.version>21</java.version>
<maven.compiler.source>21</maven.compiler.source>
<maven.compiler.target>21</maven.compiler.target>
```

同时更新了 `maven-compiler-plugin` 配置中的 `<source>` 和 `<target>` 为 21。

---

## 关键发现

### Kaptcha Jakarta 兼容性

原 `com.github.penggle:kaptcha:2.3.2` 依赖 `javax.servlet:javax.servlet-api:4.0.1`，与 Spring Boot 3.x 不兼容。

在 Maven Central 上搜索发现 `top.rwocj:kaptcha:2.3.2-jakarta`，该 fork：
- 使用 `jakarta.servlet:jakarta.servlet-api:6.0.0`
- 保持 `com.google.code.kaptcha` 包名不变
- 为 drop-in 替换，无需修改任何业务代码

### PageHelper 自动配置

升级到 `pagehelper-spring-boot-starter:2.1.0` 后：
- PageHelper 自动注册为 Spring Bean，无需手动 `@Bean` 配置
- 配置文件中 `dialect` 属性名变为 `helper-dialect`

---

## 验证结果

### 编译验证 ✅

```
mvn clean compile — 成功，无错误
```

### 运行验证 ✅

```
Starting ComputerstoreApplication using Java 21.0.6
Spring Boot :: (v3.1.12)
Tomcat started on port(s): 8080 (http) with context path ''
Started ComputerstoreApplication in 5.274 seconds
```

- Tomcat 10.1.24 正常启动
- 所有 7 个 MyBatis Mapper XML 文件解析成功
- Kaptcha 验证码生成正常（验证码：`3fxm`）
- 登录页面 HTTP 200 响应正常

### 检查清单 ✅

- [x] `mvn clean compile` 编译成功
- [x] 应用启动日志显示 `Spring Boot :: (v3.1.12)`
- [x] Tomcat 10.1.24 正常启动
- [x] 所有 MyBatis Mapper 加载成功
- [x] 源码中无残留的 `javax.servlet` import
- [x] `javax.imageio.ImageIO` 未被误改
- [x] Kaptcha 验证码功能正常
- [x] PageHelper 分页插件自动配置正常

---

## 最终依赖版本对照表

| 依赖 | Phase 1 版本 | Phase 2 版本 |
|------|-------------|-------------|
| Spring Boot Parent | 2.7.0 | **3.1.12** |
| Spring Framework | 5.3.20 | **6.0.x** |
| Tomcat Embed | 9.0.63 | **10.1.24** |
| MyBatis Spring Boot Starter | 2.2.2 | **3.0.3** |
| MySQL Connector | mysql:mysql-connector-java | **com.mysql:mysql-connector-j** |
| PageHelper | pagehelper:3.7.4 | **pagehelper-spring-boot-starter:2.1.0** |
| Kaptcha | com.github.penggle:kaptcha:2.3.2 | **top.rwocj:kaptcha:2.3.2-jakarta** |
| Lombok | 1.18.36 | 1.18.36（不变） |
| 编译目标 | 17 | **21** |

---

## 配置文件变更

### application.yml

```yaml
# 之前
pagehelper:
  dialect: mysql
  reasonable: true
  support-methods-arguments: true
  params: count=countSql

# 之后
pagehelper:
  helper-dialect: mysql
  reasonable: true
  support-methods-arguments: true
  params: count=countSql
```

### ComputerstoreApplication.java

移除了手动配置的 `@Bean PageHelper` 方法和相关 import（`com.github.pagehelper.PageHelper`、`java.util.Properties`、`org.springframework.context.annotation.Bean`）。

---

## 跳过的任务

| 任务 | 原因 |
|------|------|
| Spring Security 迁移 | 项目未使用 Spring Security |
| Swagger/OpenAPI 迁移 | 项目未使用 Swagger/OpenAPI |
| Hibernate/JPA 迁移 | 项目使用 MyBatis，不使用 JPA |
| OpenRewrite 自动迁移 | 手动完成所有替换，无需自动工具 |

---

## 下一步：Phase 3

Phase 3 的任务是将 Spring Boot 从 3.1.12 升级到 3.5.x：
1. 升级 `spring-boot-starter-parent` 版本到 3.5.x
2. 启用 JDK 21 虚拟线程
3. 处理 3.x 系列积累的废弃 API

---

*Phase 2 完成时间：2026-05-27 13:30*
