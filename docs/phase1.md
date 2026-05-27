# Phase 1：JDK 升级（JDK 8 → JDK 21）

> **执行日期：** 2026-05-27
> **迁移前：** Spring Boot 2.7.0 + JDK 8
> **迁移后：** Spring Boot 2.7.0 + JDK 21（编译目标 JDK 17）
> **状态：** ✅ 已完成

---

## 任务完成情况

### 任务 1.1 — 升级 JDK 版本配置 ✅

**修改 `pom.xml`：**

```xml
<!-- 之前 -->
<properties>
    <java.version>1.8</java.version>
</properties>

<!-- 之后 -->
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
</properties>
```

**说明：** 编译目标设为 JDK 17 而非 21，原因见下方"关键发现"。

### 任务 1.2 — 处理 JDK 兼容性问题 ✅

#### 1.2.1 Lombok 升级

| 项目 | 旧版本 | 新版本 | 原因 |
|------|--------|--------|------|
| Lombok | 1.18.24 | 1.18.36 | 旧版本不支持 JDK 21 的注解处理 |

#### 1.2.2 Maven Compiler Plugin 升级

| 项目 | 旧版本 | 新版本 | 原因 |
|------|--------|--------|------|
| maven-compiler-plugin | 3.10.1 | 3.14.0 | 旧版本不支持 JDK 21 的注解处理器（Lombok） |

同时添加了 Lombok 注解处理器路径配置：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.14.0</version>
    <configuration>
        <source>17</source>
        <target>17</target>
        <annotationProcessorPaths>
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>1.18.36</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

#### 1.2.3 Spring Boot Maven Plugin 升级

| 项目 | 旧版本 | 新版本 | 原因 |
|------|--------|--------|------|
| spring-boot-maven-plugin | 2.7.0 | 3.2.5 | 旧版本不支持 JDK 21 编译的 class 文件（major version 65） |

### 任务 1.3 — 验证运行 ✅

使用 JDK 21 成功编译并运行项目：

```
Starting ComputerstoreApplication v0.0.1-SNAPSHOT using Java 21.0.6
Tomcat started on port(s): 8080 (http) with context path ''
Started ComputerstoreApplication in 5.76 seconds
```

- 所有 7 个 MyBatis Mapper XML 文件解析成功
- PageHelper 分页插件注册成功
- Tomcat 9.0.63 正常启动

---

## 关键发现

### 编译目标设为 JDK 17 而非 21 的原因

在尝试将编译目标设为 JDK 21 时，发现 **Spring Framework 5.3.20（Spring Boot 2.7.0 内置）的 ASM 库不支持读取 JDK 21 编译的 class 文件**（major version 65）。

具体错误：
```
Unsupported class file major version 65
at org.springframework.asm.ClassReader.<init>(ClassReader.java:199)
```

**根本原因：** Spring Framework 5.3.20 使用的 ASM 版本最高支持到 JDK 18 的 class 文件格式。JDK 21 对应的 major version 为 65，超出了其支持范围。

**解决方案：** 将编译目标设为 JDK 17（major version 61），这样：
- 使用 JDK 21 作为运行时环境（享受 JDK 21 的性能改进）
- 编译产物为 JDK 17 兼容的字节码（Spring Boot 2.7.0 可正常加载）
- 等 Phase 2 升级到 Spring Boot 3.1+ 后，可将编译目标切换为 21

### JDK 8 → 17 的语言特性检查

未发现项目中使用任何与 JDK 17+ 冲突的 API：
- 未使用 `SecurityManager`（JDK 17 废弃）
- 未使用 Nashorn JavaScript Engine（JDK 15 移除）
- 未使用 RMI Activation（JDK 17 移除）
- 未使用 `sun.*` 或 `com.sun.*` 内部 API
- 未使用 `--illegal-access` JVM 参数

---

## Git 提交记录

| 提交 | 消息 | 变更 |
|------|------|------|
| `3ed19ea` | `chore(pom): upgrade JDK version from 8 to 21` | 修改 java.version 属性 |
| `41be919` | `chore(pom): upgrade Lombok to 1.18.34 and maven-compiler-plugin to 3.14.0` | 升级 Lombok 和编译插件 |
| `9cd8437` | `chore(pom): upgrade build plugins for JDK 21 compatibility` | 升级 spring-boot-maven-plugin，调整编译目标为 17 |

---

## 最终 pom.xml 变更摘要

| 配置项 | 旧值 | 新值 |
|--------|------|------|
| `java.version` | `1.8` | `17` |
| `maven.compiler.source` | (未设置) | `17` |
| `maven.compiler.target` | (未设置) | `17` |
| Lombok 版本 | `1.18.24` (managed) | `1.18.36` (显式指定) |
| maven-compiler-plugin 版本 | `3.10.1` (managed) | `3.14.0` (显式指定) |
| spring-boot-maven-plugin 版本 | `2.7.0` (managed) | `3.2.5` (显式指定) |

---

## 下一步：Phase 2

Phase 2 的任务是将 Spring Boot 从 2.7.0 升级到 3.1.x，这是最关键的阶段：
1. `javax.servlet.*` → `jakarta.servlet.*`（12 个文件）
2. MyBatis Spring Boot Starter 升级到 3.0.3
3. MySQL Connector 替换
4. PageHelper 升级
5. Kaptcha 兼容性处理
6. 编译目标可从 17 切换到 21

---

*Phase 1 完成时间：2026-05-27 11:42*
