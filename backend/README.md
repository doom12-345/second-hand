# 二手书寄售平台 · 后端工程

软件工程课程大作业。Spring Boot 3.2 单体后端，供 5 人并行开发使用。

> **密码不会进仓库**：数据库密码放在本机私有文件 `application-local.yml` 中，
> 该文件已被 `.gitignore` 排除，组员各自维护，仓库里只留占位符。

---

## 一、这个工程现在有什么

| 已有 | 说明 |
|---|---|
| 可启动的骨架 | `mvn spring-boot:run` 或双击 jar 即可跑起来，端口 8080 |
| 统一返回体 | 所有接口返回 `Result`，前端只判断 `code == 200` |
| 全局异常处理 | 参数校验、业务异常、系统异常统一转换，不向前端暴露堆栈 |
| 跨域配置 | 前端 5173 直连后端 8080 不会报跨域错误 |
| MyBatis-Plus | 分页插件 + 防全表更新插件已配好 |
| 接口文档 | Knife4j，启动后打开 http://localhost:8080/doc.html |
| JWT 工具 | 签发与校验已实现（HS256，含 alg 降级、篡改、过期防护） |
| 密码加密 | BCrypt，固定一个 `PasswordEncoder` Bean |
| **登录与鉴权** | 登录接口、拦截器、角色注解 `@RequireRole` 已就绪，新接口默认就要登录 |
| 启动自检 | 启动时主动连一次库，把结果打进控制台 |
| 写法模板 | `entity/UserInfo.java` + `mapper/UserInfoMapper.java` 可照抄 |

**还没有的**（按分工排期推进）：注册接口、各业务模块的 Service/Controller、Redis 缓存、接口测试集。

---

## 二、三步跑起来

### 第 1 步：建库建表

```bash
mysql -u root -p < 03-数据库/init.sql
```

或者用 Navicat / DBeaver 打开 `03-数据库/init.sql` 全选执行。

执行完检查一下：

```sql
USE book_resale;
SHOW TABLES;                          -- 应有 17 张表
SELECT COUNT(*) FROM book_info;       -- 应有 8 条演示数据
```

> 脚本可重复执行。重复执行会**清空并重建**全部表，只用于开发环境。

### 第 2 步：填数据库密码（不改主配置）

在 `backend/src/main/resources/` 下**新建一个文件** `application-local.yml`，内容只有两行：

```yaml
spring:
  datasource:
    password: "你本机 MySQL 的 root 密码"
```

就这么多。**不要改 `application.yml`。**

原理：`application.yml` 里已经写了 `spring.config.import: optional:classpath:application-local.yml`，
启动时会自动加载这个本机文件覆盖密码；文件不存在也不会报错（只是连不上库）。

为什么这样设计：

- `application-local.yml` 已被 `.gitignore` 排除，**永远不会被提交**，密码不会泄漏；
- 你改的是自己的私有文件，不是公共配置，**`git pull` 永远不会和你冲突**；
- 组员之间互不干扰，每个人的密码都留在自己电脑上。

用户名默认 `root`，如果不同，在 `application-local.yml` 里一并加一行 `username: 你的用户名`。

> 如果你的密码不方便写进文件，也可以用环境变量：启动前执行 `export DB_PASSWORD=你的密码`，
> 优先级高于 `application-local.yml`。

### 第 3 步：启动

```bash
cd backend
mvn spring-boot:run
```

控制台出现下面这段就说明成功：

```
==================== 启动自检 ====================
数据库连接成功：jdbc:mysql://localhost:3306/book_resale...
当前库：book_resale
接口文档：http://localhost:8080/doc.html
================================================
```

然后浏览器打开：

| 地址 | 用途 |
|---|---|
| http://localhost:8080/doc.html | 接口文档（推荐，可直接调试） |
| http://localhost:8080/api/health | 健康检查，含数据库状态 |
| http://localhost:8080/api/ping | 最小连通性测试 |

---

## 三、目录结构

```
backend/
├── pom.xml                          依赖清单
├── tools/GenHash.java               生成 BCrypt 密码的工具（重置演示账号密码时用）
└── src/main/
    ├── java/com/book/resale/
    │   ├── BookResaleApplication.java   启动类
    │   ├── common/     Result 统一返回体 / 业务异常 / 全局异常处理 / 返回码
    │   ├── config/     MyBatis-Plus、跨域、接口文档、拦截器注册、启动自检
    │   ├── security/   JWT 工具、BCrypt、登录拦截器、@RequireRole、UserContext
    │   ├── controller/ AuthController（登录/当前用户）、HealthController
    │   ├── service/    业务接口；service/impl/ 下是具体实现
    │   ├── dto/        接口入参对象（带校验注解，如 LoginDTO）
    │   ├── vo/         接口出参对象（如 UserVO / LoginVO，不含敏感字段）
    │   ├── mapper/     数据层（继承 BaseMapper 即可）
    │   └── entity/     实体，一个类对应一张表
    └── resources/
        ├── application.yml          全部配置，改密码不要改这里（见第 2 步）
        └── mapper/                  XML 写复杂 SQL 时放这里（暂空）
```

分层约定：`controller` 只做参数接收与返回，`service` 写业务判断，`mapper` 只碰数据库。**不允许 controller 直接调 mapper**，否则联调期改字段会牵连两层。

---

## 四、写第一个接口照着这个来

```java
@Tag(name = "01 图书")
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "分页查询图书")
    @GetMapping
    public Result<Page<BookVO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                     @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(bookService.page(pageNo, pageSize));
    }
}
```

三条必须遵守的约定：

1. **返回值一律用 `Result` 包一层**，不要直接返回实体或 List。
2. **实体不要直接返给前端**，转成 `VO`。`UserInfo.password` 已加 `@JsonIgnore` 兜底，但不要把兜底当规范。
3. **删除用软删除**。实体里 `is_deleted` 已加 `@TableLogic`，调 `removeById` 会自动变成 update，不要手写 delete 语句。

---

## 五、演示账号

执行 `init.sql` 后自动生成，初始密码全部为 `123456`：

| 账号 | 角色 | 手机号 |
|---|---|---|
| admin | 管理员（role=3） | 13800000001 |
| buyer01 | 买家（role=1） | 13800000002 |
| buyer02 | 买家（role=1） | 13800000003 |
| seller01 | 卖家（role=2） | 13800000004 |
| seller02 | 卖家（role=2） | 13800000005 |

密码在数据库里是 BCrypt 密文，**不是明文**。要改密码时用 `tools/GenHash.java`：

```bash
# 在 backend/tools 目录，把 jar 路径换成你本地仓库里的实际路径
java --class-path "<本地仓库>/org/springframework/security/spring-security-crypto/6.2.4/spring-security-crypto-6.2.4.jar;<本地仓库>/commons-logging/commons-logging/1.3.5/commons-logging-1.3.5.jar" GenHash.java
```

---

## 六、认证与权限（已实现，组员直接用）

### 登录

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"buyer01","password":"123456"}'
```

返回：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "user": { "id": 2, "username": "buyer01", "role": 1, "roleName": "买家" }
  }
}
```

拿到 token 后，**每个请求**都要带上请求头：

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

### 不用登录的接口（白名单）

只有三个：`/api/auth/login`、`/api/health`、`/api/ping`。

**其余所有 `/api/**` 默认都要登录**——组员新写的接口自动受保护，不需要额外配置。
要放行新路径就改 `config/WebMvcConfig.java` 的白名单，改之前想清楚：放行 = 免登录。

### 角色限制

接口上贴注解即可，不贴表示"登录就能访问"：

```java
@RequireRole(3)          // 只有管理员
@RequireRole({2, 3})     // 卖家或管理员
```

样例在 `GET /api/auth/admin-check`：用 buyer01 调返回 403，用 admin 调返回 200。

### 取当前登录用户

```java
Long userId = UserContext.userId();   // 当前用户 ID
Integer role = UserContext.role();    // 1 买家 2 卖家 3 管理员
```

⚠️ **注解只管"角色够不够"，管不了"这条数据是不是我的"**。
卖家查自己的寄售单，SQL 必须带 `seller_id = UserContext.userId()`；
否则把 URL 里的 id 换一个就能看别人的数据（水平越权）。这是答辩常问的点。

### HTTP 状态码约定（前端按这个写）

| 情况 | HTTP 状态码 | body.code |
|---|---|---|
| 成功 | 200 | 200 |
| 没带 token / token 非法或过期 | **401** | 401 |
| 角色不够 | **403** | 403 |
| 路径不存在 | **404** | 404 |
| 请求方法不对 | **405** | 405 |
| 参数校验失败 | 200 | 400 |
| 业务失败（密码错、库存不足…） | 200 | 1001 起 |

前端 axios 拦截器按这个写：非 2xx 或 `code != 200` 都当失败；遇到 401 清掉本地 token 跳登录页。

### 安全上做了什么（答辩可讲）

1. 密码 BCrypt 加密存储，任何接口都不回传；
2. 账号不存在与密码错误返回**同一句提示**，且都执行一次哈希比对——防的是"响应快 = 账号不存在"这种时序枚举；
3. token 校验覆盖 alg 降级攻击、签名篡改、过期；
4. 越权访问记 WARN 日志（含用户名、所需角色、实际角色）；
5. SQL 日志默认关闭，否则查 `user_info` 会把 BCrypt 密文和身份证号一起打到控制台。

---

## 七、常见问题

| 现象 | 原因 | 处理 |
|---|---|---|
| 启动报 `Access denied for user 'root'` | 数据库密码没填对 | 检查 `application-local.yml` 里的 `password`（见第 2 步） |
| 启动报 `Unknown database 'book_resale'` | 没执行 `init.sql` | 先执行第 1 步 |
| 8080 端口被占用 | 上次的进程没关 | 换端口：`server.port: 8081`，或关掉旧进程 |
| `doc.html` 打不开 | 端口不通或启动失败 | 先看控制台有没有 `Started BookResaleApplication` |
| Maven 下载依赖很慢 | 首次下载全部依赖 | 工程已配阿里云镜像，首次约 1–3 分钟，属正常 |
| 8080 起不来但改端口就好 | 同端口被别的服务占着 | 建议全组统一用 8080，改端口会让前端对不上 |
| 接口返回 401 | 没带 `Authorization` 头，或 token 过期，或漏了 `Bearer ` 前缀 | 先调登录拿新 token |
| 接口返回 403 | 当前账号角色不够 | 检查接口上的 `@RequireRole` 与登录账号的 role |
| 想看 SQL 日志 | 默认关了 | 把 `application.yml` 里 `com.book.resale.mapper` 改成 `DEBUG`，**调完改回 INFO**（DEBUG 会打印查询结果，含密码密文） |

---

## 八、给组员的两条提醒

1. **不要改 `src/main/resources/application.yml`，更不要提交你自己的密码**。数据库密码写在 `backend/application-local.yml`（已被 `.gitignore` 排除），各自维护、互不影响。要加新的公共配置再改 `application.yml`，并先在群里说一声。
2. **建表和改字段必须先说一声**。表结构是全组共用的契约，一个人改字段，四个模块都要跟着改。
