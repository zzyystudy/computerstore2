<div align="center">

# Online Mall System

**在线商城**

</div>

## 项目概述

**当前分支为feature分支，已完成Spring框架从2.7至4.0-RC2预发布版本及依赖的全面迭代，核心业务功能尚待重构与测试**

**Computer Store** — 一个基于 Spring Boot + MyBatis 的全栈电商系统，采用前后端不分离架构（Bootstrap 3.0 前端由 Spring Boot 静态资源服务）。

- **GroupId:** `top.year21`
- **ArtifactId:** `computerstore`
- **当前技术栈:** Spring Boot 4.0.0-RC2 + JDK 21 (编译目标 21) + MyBatis 3.5.17 + MySQL 8.0 + fastjson2 2.0.57 + 虚拟线程

## 项目功能 ：

①登录、注册、集成kaptcha验证码防止机器人，以及用户管理(用户信息的修改)

②分页处理展示商品信息、支持通过模糊搜索查找相关商品

③购物车相关功能管理(如购物车商品的展示和结算)

④订单管理页面可以查看不同状态订单以及集成了支付宝沙箱模拟商品支付全过程

⑤收藏界面同样实现分页展示用户收藏商品信息，以及加入收藏、取消收藏和加入购物车

⑥对全部业务方法使用aop拦截计算业务执行时间，为后续优化提供支持

---

## 项目文件结构

```
store/
├── pom.xml                          # Maven 构建配置
├── database.sql                     # 数据库初始化脚本（DDL + 种子数据）
├── README.md                        # 项目说明
├── CLAUDE.md                        # 本文档
├── docs/
│   ├── spring-boot-migration-guide.md   # 迁移指南
│   ├── migration-risk-report.md         # 迁移风险评估报告
│   ├── phase0.md                        # Phase 0 迁移记录
│   ├── phase1.md                        # Phase 1 JDK 升级记录
│   ├── phase2.md                        # Phase 2 Spring Boot 3.1 迁移记录
│   ├── phase3.md                        # Phase 3 Spring Boot 3.5 + 虚拟线程
│   └── phase4.md                        # Phase 4 Spring Boot 4.0 + fastjson2
└── src/main/
    ├── java/top/year21/computerstore/
    │   ├── ComputerstoreApplication.java    # 启动类 (@SpringBootApplication + @MapperScan)
    │   │
    │   ├── controller/                      # 控制器层（REST API）
    │   │   ├── BaseController.java          # 基础控制器：统一异常处理 + Session 工具方法
    │   │   ├── UserController.java          # 用户：注册/登录/重置密码/信息查询与更新/登出
    │   │   ├── AddressController.java       # 地址：增删改查/设置默认地址
    │   │   ├── ProductController.java       # 商品：热销/新品/详情/模糊搜索（分页）
    │   │   ├── CartController.java          # 购物车：增删改查/批量查询
    │   │   ├── OrderController.java         # 订单：创建/查询/更新状态
    │   │   ├── FavoritesController.java     # 收藏：查询/添加/取消
    │   │   ├── FileController.java          # 文件：图片上传与下载
    │   │   ├── DistrictController.java      # 地区：省市区三级联动查询
    │   │   ├── AliPayController.java        # 支付：支付宝沙箱支付（发起/异步回调/同步回调）
    │   │   ├── KaptchaController.java       # 验证码：生成并输出 CAPTCHA 图片
    │   │   └── exception/                   # 控制器层自定义异常
    │   │       ├── FileEmptyException.java
    │   │       ├── FileSizeException.java
    │   │       ├── FileStatusException.java
    │   │       ├── FileTypeNotMatchException.java
    │   │       ├── FileUploadException.java        # 基类
    │   │       ├── FileUploadIOException.java
    │   │       └── ValidCodeNotMatchException.java
    │   │
    │   ├── service/                         # 业务逻辑层
    │   │   ├── IUserService.java            # 用户服务接口
    │   │   ├── IAddressService.java         # 地址服务接口
    │   │   ├── IDistrictService.java        # 地区服务接口
    │   │   ├── IProductService.java         # 商品服务接口
    │   │   ├── ICartService.java            # 购物车服务接口
    │   │   ├── IOrderService.java           # 订单服务接口
    │   │   ├── IFavoritesService.java       # 收藏服务接口
    │   │   ├── impl/                        # 服务实现类
    │   │   │   ├── IUserServiceImpl.java
    │   │   │   ├── IAddressServiceImpl.java
    │   │   │   ├── IDistrictServiceImpl.java
    │   │   │   ├── IProductServiceImpl.java
    │   │   │   ├── ICartServiceImpl.java
    │   │   │   ├── IOrderServiceImpl.java
    │   │   │   └── IFavoritesServiceImpl.java
    │   │   └── exception/                   # 业务层自定义异常
    │   │       ├── ServiceException.java            # 基类（extends RuntimeException）
    │   │       ├── UsernameDuplicateException.java
    │   │       ├── InsertException.java
    │   │       ├── UserNotExistException.java
    │   │       ├── WrongPasswordException.java
    │   │       ├── OriginalPasswordNotMatchException.java
    │   │       ├── AddressCountLimitException.java
    │   │       ├── AddressNotExistsException.java
    │   │       ├── DeleteException.java
    │   │       ├── ProductNotExistsException.java
    │   │       ├── ProductBadStatusException.java
    │   │       ├── CartInfoNotExistsException.java
    │   │       ├── OrderNotExistsException.java
    │   │       └── UpdateException.java
    │   │
    │   ├── mapper/                          # 数据访问层（MyBatis Mapper 接口）
    │   │   ├── UserMapper.java              # 用户表 CRUD
    │   │   ├── AddressMapper.java           # 地址表 CRUD
    │   │   ├── DistrictMapper.java          # 地区字典表查询
    │   │   ├── ProductMapper.java           # 商品表查询
    │   │   ├── CartMapper.java              # 购物车表 CRUD
    │   │   ├── OrderMapper.java             # 订单表 + 订单项表 CRUD
    │   │   └── FavoritesMapper.java         # 收藏表 CRUD
    │   │
    │   ├── entity/                          # 实体类（对应数据库表）
    │   │   ├── BaseEntity.java              # 基础实体（createdUser/Time, modifiedUser/Time）
    │   │   ├── User.java                    # t_user 表
    │   │   ├── Address.java                 # t_address 表
    │   │   ├── District.java                # t_dict_district 表
    │   │   ├── Product.java                 # t_product 表
    │   │   ├── Cart.java                    # t_cart 表
    │   │   ├── Order.java                   # t_order 表
    │   │   ├── OrderItem.java               # t_order_item 表
    │   │   └── Favorites.java               # t_favorites 表
    │   │
    │   ├── vo/                              # 视图对象（JOIN 查询结果）
    │   │   ├── CartVo.java                  # 购物车 + 商品信息
    │   │   └── OrderVo.java                 # 订单 + 订单项信息
    │   │
    │   ├── config/                          # 配置类
    │   │   ├── LoginConfig.java             # WebMvcConfigurer：登录拦截器注册
    │   │   ├── KaptchaConfig.java           # 验证码生成器配置
    │   │   └── AlipayConfig.java            # 支付宝沙箱配置
    │   │
    │   ├── interceptor/                     # 拦截器
    │   │   └── LoginInterceptor.java        # 登录状态检查（Session uid）
    │   │
    │   ├── aop/                             # AOP 切面
    │   │   └── TimerAspect.java             # 业务方法执行时间统计
    │   │
    │   └── utils/                           # 工具类
    │       ├── JsonResult.java              # 统一 JSON 响应封装 {status, message, data}
    │       └── PasswordEncryptedUtils.java  # MD5 三次加盐哈希密码加密
    │
    └── resources/
        ├── application.yml                  # 应用配置
        └── mybatis/mapper/                  # MyBatis XML 映射文件
            ├── UserMapper.xml
            ├── AddressMapper.xml
            ├── DistrictMapper.xml
            ├── ProductMapper.xml
            ├── CartMapper.xml
            ├── OrderMapper.xml
            └── FavoritesMapper.xml
```

---

## 架构说明

### 分层架构

```
Controller 层 → Service 层 → Mapper 层 → MySQL 数据库
    ↓               ↓
  异常处理        业务逻辑
  (@ExceptionHandler)  (接口 + 实现)
```

- **Controller 层：** 处理 HTTP 请求，参数校验，调用 Service，统一异常处理（在 `BaseController` 中通过 `@ExceptionHandler` 实现）
- **Service 层：** 业务逻辑，接口在 `service/` 目录，实现在 `service/impl/` 目录
- **Mapper 层：** 数据访问，Java 接口 + XML 映射文件（位于 `resources/mybatis/mapper/`）
- 所有 Mapper 接口通过 `@MapperScan("top.year21.computerstore.mapper")` 自动扫描注册

### 数据库表

| 表名 | 对应实体 | 说明 |
|------|---------|------|
| `t_user` | `User` | 用户表 |
| `t_address` | `Address` | 收货地址表 |
| `t_dict_district` | `District` | 省市区字典表 |
| `t_product` | `Product` | 商品表 |
| `t_cart` | `Cart` | 购物车表 |
| `t_order` | `Order` | 订单表 |
| `t_order_item` | `OrderItem` | 订单项表 |
| `t_favorites` | `Favorites` | 收藏表 |

### 认证机制

- 基于 Session 的登录认证
- `LoginInterceptor` 拦截所有请求，检查 Session 中是否存在 `uid`
- 登录页面：`/web/login.html`
- 静态资源和 API 路径通过 `LoginConfig` 配置排除

---

## 调试与运行方式

### 前置条件

1. **JDK 8**（当前版本）或 JDK 17/21（迁移后）
2. **MySQL 8.0** 数据库服务
3. **Maven 3.8+**

### 数据库准备

```bash
# 创建数据库并导入数据
mysql -u root -p < database.sql
```

数据库名：`computer_store`，默认连接：`localhost:3306`，用户名 `root`，密码 `123456`

### 方式一：命令行运行（推荐）

```bash
# 编译项目
mvn clean compile

# 运行项目
mvn spring-boot:run

# 或者打包后运行
mvn clean package -DskipTests
java -jar target/computerstore-0.0.1-SNAPSHOT.jar
```

### 方式二：IDE 运行

1. **IntelliJ IDEA：** 直接运行 `ComputerstoreApplication.java` 的 main 方法
2. **VSCode：**
  - 安装 Java Extension Pack 插件
  - 打开项目后，找到 `ComputerstoreApplication.java`
  - 点击 `Run` 或 `Debug` 按钮运行 main 方法

### 方式三：Maven 打包

```bash
mvn clean package -DskipTests
# 生成的 JAR 文件位于 target/computerstore-0.0.1-SNAPSHOT.jar
```

### 访问地址

- 应用地址：`http://127.0.0.1:8080`
- 登录页面：`http://127.0.0.1:8080/web/login.html`

---

## 关键依赖版本

| 依赖 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 4.0.0-RC2 | Web 框架 |
| Spring Framework | 7.0.0-RC3 | 核心框架 |
| MyBatis Spring Boot Starter | 3.0.4 | MyBatis 集成 |
| MySQL Connector J | 8.x | 数据库驱动 (com.mysql:mysql-connector-j) |
| Tomcat Embed | 11.0.13 | 内嵌 Web 服务器 |
| fastjson2 | 2.0.57 | JSON 序列化库 |
| PageHelper Spring Boot Starter | 2.1.0 | MyBatis 分页插件 |
| Kaptcha | 2.3.2-jakarta | 验证码生成 (top.rwocj:kaptcha) |
| Alipay SDK | 4.23.26.ALL | 支付宝沙箱支付 |
| Lombok | 1.18.36 | 代码简化 |
| AspectJ | 1.9.7 | AOP 支持 |
| maven-compiler-plugin | 3.14.0 | 编译插件 |
| spring-boot-maven-plugin | 3.2.5 | 打包插件 |

---

## 注意事项

1. **密码加密：** 使用 MD5 三次加盐哈希（salt + password + salt，重复 3 次），迁移时不可修改此逻辑
2. **SQL 注入风险：** `ProductMapper.xml` 中的模糊搜索使用 `${title}`（字符串拼接），存在 SQL 注入风险，但迁移时保持原样不修改业务逻辑
3. **无测试套件：** 项目没有完整的单元测试和集成测试，迁移时需手动验证功能
4. **软删除：** 地址和用户使用 `is_delete` 字段进行软删除
5. **Session 认证：** 项目使用 HttpSession 存储 `uid` 进行登录状态管理

---

## Git 提交规范

采用 Conventional Commits 规范：

```
<type>(<scope>): <subject>
```

- **type（必填）：** 提交类型
- **scope（选填）：** 作用范围，可以是目录名称
- **subject（必填）：** 简短描述，冒号后有空格

### type 取值

| type | 说明 |
|------|------|
| `feat` | 新功能 feature |
| `fix` | 修复 bug |
| `docs` | 文档注释 |
| `style` | 代码格式（不影响代码运行的变动） |
| `refactor` | 重构、优化（既不增加新功能，也不是修复 bug） |
| `perf` | 性能优化 |
| `test` | 增加测试 |
| `chore` | 构建过程或辅助工具的变动 |
| `revert` | 回退 |
| `build` | 打包 |

### 示例

```
feat(cart): add batch delete items API
fix(user): resolve login session timeout issue
docs(readme): update project setup instructions
chore(pom): upgrade JDK version from 8 to 21
refactor(service): extract common validation logic
```
