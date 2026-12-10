# 二手书寄售平台 后端工程说明

软件工程课程大作业。后端为 Spring Boot 3.2 单体应用，供五名成员并行开发。

> 数据库密码不进入仓库。密码保存在本机文件 `backend/application-local.yml`，该文件已被 `.gitignore` 排除，仓库内只保留占位符。

---

## 一、工程范围与进度

### 1.1 模块分工

| 模块 | 负责人 | 计划完成 |
|---|---|---|
| 数据库设计与 SQL 脚本 | 胡欣怡 | 已交付 |
| 工程骨架、MyBatis-Plus 配置 | 胡欣怡 | 已交付 |
| 认证与权限 | 胡欣怡 | 已交付 |
| 缓存层 | 胡欣怡 | 已交付 |
| 安全模块 | 胡欣怡 | 已交付 |
| 接口测试集 | 胡欣怡 | 已交付 |
| 卖家寄售模块 | 夏雅茹 | 12 月 11 日 |
| 买家购物模块 | 张慧文 | 12 月 11 日 |
| 订单与售后模块 | 徐诗灏 | 12 月 11 日 |
| 管理员后台模块 | 张靖宜 | 12 月 11 日 |
| 前端工程 | 夏雅茹、张慧文、张靖宜 | 12 月 11 日 |
| 集成联调 | 全组 | 12 月 12 日 |

### 1.2 接口实现状态

| 接口 | 方法 | 状态 |
|---|---|---|
| `/api/ping` | GET | 已实现 |
| `/api/health` | GET | 已实现 |
| `/api/auth/login` | POST | 已实现 |
| `/api/auth/register` | POST | 已实现 |
| `/api/auth/me` | GET | 已实现 |
| `/api/auth/profile` | PUT | 已实现 |
| `/api/auth/admin-check` | GET | 已实现，用于验证角色注解 |
| `/api/home/hot-books` | GET | 已实现 |
| `/api/home/hot-books/refresh` | POST | 已实现 |
| `/api/home/cache-stats` | GET | 已实现 |
| `/api/seller/**` | — | 待实现，模板见 `骨架模板/SellerController_夏雅茹.java` |
| `/api/buyer/**` | — | 待实现，模板见 `骨架模板/BuyerController_张慧文.java` |
| `/api/orders/**` | — | 待实现，模板见 `骨架模板/OrderController_徐诗灏.java` |
| `/api/admin/**` | — | 待实现，模板见 `骨架模板/AdminController_张靖宜.java` |

五十一项接口的路径、方法、权限要求与负责人已在前置约定中确定，详见 `docs/接口路径约定_胡欣怡.md`。新增接口须先在该文件登记。

### 1.3 已具备的公共能力

| 能力 | 说明 |
|---|---|
| 统一返回体 | 所有接口返回 `Result`，前端统一判断 `code == 200` |
| 全局异常处理 | 参数校验、业务异常、系统异常统一转换，不向前端暴露堆栈 |
| 跨域白名单 | 仅允许 `application.yml` 中列出的来源跨域调用 |
| 分页组件 | `PageQuery_胡欣怡` 与 `PageResult_胡欣怡`，全组统一参数名 |
| 接口文档 | Knife4j，启动后访问 `http://localhost:8080/doc.html` |
| 认证与鉴权 | JWT 签发校验、登录拦截器、`@RequireRole` 角色注解、归属校验工具 |
| 密码存储 | BCrypt，统一由 `SecurityConfig_胡欣怡` 提供编码器 |
| 敏感字段加密 | 身份证号与银行账号 AES 加密入库，读取自动解密，展示脱敏 |
| 输入过滤 | 请求体与查询参数统一转义，密码字段豁免 |
| Redis 缓存 | 首页热门图书，含穿透、雪崩、击穿防护与熔断降级 |
| 启动自检 | 启动时检测数据库与 Redis，结果输出到控制台 |
| 代码模板 | `entity/UserInfo_胡欣怡.java` 与 `mapper/UserInfoMapper_胡欣怡.java` 可直接参照 |

---

## 二、协作约定

以下两条为强制约定，与代码实现同等重要。

**第一，拉取代码后不得修改 `application.yml` 并提交。** 该文件是全组共享配置，提交本机数据库密码会覆盖其他成员的配置。需要本地差异化配置时，新建 `application-local.yml`，该文件已在 `.gitignore` 中排除，不会进入仓库。

**第二，建表与字段变更须提前在群里说明。** 表结构为全组共用，任一字段变更都会影响接口实现、前端字段与文档数据字典三处，须同步修改。

补充约定：删除一律使用逻辑删除，实体已配置 `@TableLogic`；返回值统一用 `Result_胡欣怡` 包装；实体不直接返回前端，须转换为 VO。

---

## 三、本地运行

### 3.1 初始化数据库

在仓库根目录执行：

```bash
mysql -u root -p < 03-数据库/init_胡欣怡.sql
```

也可用 Navicat 或 DBeaver 打开 `03-数据库/init_胡欣怡.sql` 全选执行。

执行完成后检查：

```sql
USE book_resale;
SHOW TABLES;                      -- 应为 17 张
SELECT COUNT(*) FROM book_info;   -- 应为 8 条演示数据
```

脚本可重复执行。重复执行会清空并重建全部表，仅用于开发环境。

### 3.2 配置本机数据库密码

在 `backend/` 目录下新建文件 `application-local.yml`，与 `pom.xml` 同级，内容为：

```yaml
spring:
  datasource:
    password: "本机 MySQL 的 root 密码"
```

该文件不可放入 `src/main/resources`，否则会被编译进 jar，分发 jar 即等于分发密码。

启动时 `application.yml` 通过 `spring.config.import` 自动加载该文件并覆盖密码，文件不存在不报错，仅在连接数据库时提示认证失败。

用户名默认为 `root`。若本机不同，在同一文件内补一行 `username: 实际用户名`。

密码无法写入文件时，可用环境变量替代，优先级高于配置文件：

```bash
export DB_PASSWORD=实际密码
```

### 3.3 启动服务

```bash
cd backend
mvn spring-boot:run
```

控制台输出以下内容表示启动成功：

```
==================== 启动自检 ====================
数据库连接成功：jdbc:mysql://localhost:3306/book_resale...
数据库版本：8.0.xx
当前库：book_resale
Redis 连接成功：首页热门图书走缓存
接口文档：http://localhost:8080/doc.html
健康检查：http://localhost:8080/api/health
================================================
```

浏览器可访问：

| 地址 | 用途 |
|---|---|
| `http://localhost:8080/doc.html` | 接口文档，支持在线调试 |
| `http://localhost:8080/api/health` | 健康检查，含数据库与缓存状态 |
| `http://localhost:8080/api/ping` | 最小连通性测试 |

### 3.4 启动 Redis

Redis 当前服务于首页热门图书缓存。未启动时系统仍可运行，缓存自动降级为直查数据库，接口行为不变，仅无法观测命中率。

启动自检会明确输出状态：

```
Redis 连接成功：首页热门图书走缓存
Redis 未连通：缓存已降级，接口自动改为直查数据库
```

Windows 免安装版操作步骤，版本 12 MB，无需管理员权限：

1. 访问 https://github.com/tporadowski/redis/releases 下载 `Redis-x64-5.0.14.1.zip`；
2. 解压至任意目录，例如 `D:\tools\redis`；
3. 在该目录打开命令行，执行 `redis-server.exe`；
4. 控制台出现 `Ready to accept connections` 即启动完成，该窗口不可关闭。

另开一个窗口验证：

```bat
redis-cli.exe ping
```

返回 `PONG` 即正常。默认端口 6379，与本工程配置一致，无需修改。

Redis 设置了密码或修改了端口时，在 `application-local.yml` 中补充：

```yaml
spring:
  data:
    redis:
      password: "实际密码"
      port: 6379
```

---

## 四、目录结构

```
backend/
├── pom.xml                                依赖清单
├── application-local.yml                  本机私有配置，不进入仓库
├── tools/GenHash_胡欣怡.java              生成 BCrypt 密文的工具
├── http/                                  手工接口测试脚本
│   ├── 00-公共_胡欣怡.http
│   ├── 01-认证与权限_胡欣怡.http
│   └── 02-首页缓存_胡欣怡.http
├── docs/接口路径约定_胡欣怡.md            五十一项接口的路径、权限与负责人
├── 骨架模板/                              四个业务模块的 Controller 骨架，不参与编译
├── src/test/java/com/book/resale/         自动化测试，mvn test 执行
└── src/main/
    ├── java/com/book/resale/
    │   ├── BookResaleApplication_胡欣怡.java    启动类
    │   ├── common/      Result 统一返回体、PageResult 分页返回体、
    │   │                PageQuery 分页入参、业务异常、全局异常处理、返回码
    │   ├── config/      DatabaseConfig 分页与防全表更新、CorsConfig 跨域、
    │   │                JacksonConfig 序列化、Knife4jConfig 接口文档、
    │   │                WebMvcConfig 拦截器注册、StartupChecker 启动自检、
    │   │                DataCryptoConfig 加解密装配
    │   ├── security/    SecurityConfig 密码编码器、JwtUtil 令牌、
    │   │                AuthInterceptor 登录与角色校验、RequireRole 角色注解、
    │   │                UserContext 当前用户、XssEscaper 与 XssFilter 输入过滤、
    │   │                AesCipher 与 SensitiveTypeHandler 字段加解密、MaskUtil 脱敏
    │   ├── controller/  AuthController 登录与当前用户、HomeController 热门图书、
    │   │                HealthController 健康检查
    │   ├── service/     业务接口；service/impl/ 下为实现
    │   │                CacheService 缓存封装、HomeService 首页
    │   ├── dto/         入参对象，带校验注解
    │   ├── vo/          出参对象，不含敏感字段
    │   ├── mapper/      17 张表各一个 Mapper，均继承 BaseMapper
    │   └── entity/      17 张表各一个实体，字段与 init_胡欣怡.sql 一致
    └── resources/
        ├── application.yml      公共配置
        └── mapper/              复杂 SQL 的 XML 文件，暂空
```

公共类与工具类调用时须写全类名：

```java
Result_胡欣怡.ok(data);
PageResult_胡欣怡.of(list, total);
UserContext_胡欣怡.userId();
@RequireRole_胡欣怡(3)
```

写成 `Result.ok(...)` 无法通过编译。

分层约定：`controller` 只负责参数接收与结果返回，`service` 承载业务判断，`mapper` 只操作数据库。`controller` 不得直接调用 `mapper`，否则字段变更会牵连两层。

---

## 五、新增接口

### 5.1 使用骨架模板

优先复制 `backend/骨架模板/` 中对应模块的 Controller。路径与方法名已按接口约定写好，只需填充业务实现。模板用法、Service 层写法与约定见 `backend/骨架模板/README_胡欣怡.md`。

### 5.2 最小实现

从零编写时的最小结构如下：

```java
@Tag(name = "卖家寄售")
@RestController
@RequestMapping("/api/seller")
public class SellerController_夏雅茹 {

    private final ConsignmentService_夏雅茹 consignmentService;

    public SellerController_夏雅茹(ConsignmentService_夏雅茹 consignmentService) {
        this.consignmentService = consignmentService;
    }

    @Operation(summary = "我的寄售单分页列表")
    @GetMapping("/consignments")
    public Result_胡欣怡<PageResult_胡欣怡<ConsignmentVO_夏雅茹>> page(
            @Valid PageQuery_胡欣怡 query,
            @RequestParam(required = false) Integer status) {
        return Result_胡欣怡.ok(
                consignmentService.pageMine(UserContext_胡欣怡.userId(), query, status));
    }
}
```

### 5.3 四条约定

1. 返回值一律用 `Result_胡欣怡` 包装，不直接返回实体或集合。
2. 实体不直接返回前端，须转换为 VO。`UserInfo_胡欣怡.password` 已加 `@JsonIgnore` 作为兜底，但不应作为常规做法。
3. 删除使用逻辑删除。实体的 `is_deleted` 已加 `@TableLogic`，`deleteById` 会自动转为 `UPDATE ... SET is_deleted = 1`，不得手写 delete 语句。该保护仅对继承 `BaseMapper` 的方法生效，手写 `@Select` 或 XML 的 SQL 必须自行附带 `is_deleted = 0`。
4. 分页统一使用 `PageQuery_胡欣怡` 与 `PageResult_胡欣怡`，不自定义 `pageNo`、`pageSize` 等参数名，避免前端为每个接口记忆不同参数。

---

## 六、演示账号

执行 `init_胡欣怡.sql` 后自动生成，初始密码均为 `123456`：

| 账号 | 角色 | 手机号 |
|---|---|---|
| admin | 管理员，role = 3 | 13800000001 |
| buyer01 | 买家，role = 1 | 13800000002 |
| buyer02 | 买家，role = 1 | 13800000003 |
| seller01 | 卖家，role = 2 | 13800000004 |
| seller02 | 卖家，role = 2 | 13800000005 |

数据库中存储的是 BCrypt 密文，不是明文。需要重置密码时使用 `tools/GenHash_胡欣怡.java`：

```bash
# 在 backend/tools 目录执行，jar 路径替换为本地仓库的实际路径
java --class-path "<本地仓库>/org/springframework/security/spring-security-crypto/6.2.4/spring-security-crypto-6.2.4.jar;<本地仓库>/commons-logging/commons-logging/1.3.5/commons-logging-1.3.5.jar" GenHash_胡欣怡.java
```

---

## 七、认证与权限

### 7.1 登录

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

取得 token 后，每个请求须携带请求头：

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```

### 7.2 免登录接口

| 接口 | 说明 |
|---|---|
| `/api/auth/login` | 登录接口本身 |
| `/api/auth/register` | 注册接口，新用户此时还没有账号 |
| `/api/health`、`/api/ping` | 健康检查 |
| `/api/home/hot-books` | 首页热门图书，游客需可访问，精确匹配而非前缀匹配 |
| `/api/public/**` | 唯一整段放行的前缀 |

其余 `/api/**` 默认要求登录，新接口自动受保护，无需额外配置。

需要游客访问的新接口放在 `/api/public/` 下，不必修改拦截器。管理类接口不得挂到该前缀下。

### 7.3 角色限制

两条规则同时生效。

规则一为路径前缀，自动生效，无需注解：

| 前缀 | 允许的角色 |
|---|---|
| `/api/admin/` | role = 3 |
| `/api/seller/` | role = 2 或 3 |
| `/api/buyer/` | 任意已登录用户 |
| 其他前缀 | 登录即可，不限角色 |

该规则用于防止漏写注解。五人并行开发时，遗漏一个注解会使管理接口对所有已登录用户开放，且不会报错。实现在 `security/AuthInterceptor_胡欣怡.java` 的 `PATH_ROLES`，测试见 `PathRoleRuleTest_胡欣怡`。

规则二为注解，用于需要更严格控制的接口：

```java
@RequireRole_胡欣怡(3)        // 仅管理员
@RequireRole_胡欣怡({2, 3})   // 卖家或管理员
```

样例为 `GET /api/auth/admin-check`：buyer01 调用返回 403，admin 调用返回 200。

注意：在 Controller 类上添加 `@RequireRole_胡欣怡(2)` 会把管理员挡在 `/api/seller/**` 之外。前缀规则已覆盖的场景不必再加注解。

### 7.4 获取当前用户

```java
Long userId = UserContext_胡欣怡.userId();
Integer role = UserContext_胡欣怡.role();   // 1 买家 2 卖家 3 管理员
```

角色注解只判断角色是否具备，不判断数据归属。查询本人数据时 SQL 必须附带 `seller_id = UserContext_胡欣怡.userId()` 等条件，否则替换 URL 中的 id 即可读取他人数据。

需要做归属判断时使用同包提供的工具：`UserContext_胡欣怡.requireSelf(ownerId)`、`requireSelfOrAdmin(ownerId)`、`requireLogin()`。

### 7.5 HTTP 状态码

| 情况 | HTTP 状态码 | body.code |
|---|---|---|
| 成功 | 200 | 200 |
| 未携带 token、token 非法或已过期 | 401 | 401 |
| 角色不足 | 403 | 403 |
| 路径不存在 | 404 | 404 |
| 请求方法不正确 | 405 | 405 |
| 参数校验失败 | 200 | 400 |
| 业务失败 | 200 | 1001 起 |

前端请求拦截器按此约定处理：非 2xx 或 `code != 200` 均视为失败，遇到 401 清除本地 token 并跳转登录页。

### 7.6 安全措施

1. 密码以 BCrypt 加密存储，任何接口均不返回；
2. 账号不存在与密码错误返回相同提示，且均执行一次哈希比对，避免通过响应时间枚举账号；
3. token 校验覆盖签名篡改、过期与 alg 降级；
4. 越权访问记录 WARN 日志，包含用户名、所需角色与实际角色；
5. 身份证号与银行账号 AES 加密入库，接口返回时脱敏；
6. 请求参数统一做 XSS 转义，密码字段豁免；
7. SQL 全部使用预编译占位符，`SecurityGuardTest_胡欣怡` 在每次构建时扫描拼接写法；
8. SQL 日志默认关闭，避免查询 `user_info` 时将密码密文与身份证明文输出到控制台。

---

## 八、缓存使用规范

缓存目前仅服务首页热门图书列表，数据来源为 `book_info.is_hot = 1`。

### 8.1 观测方式

```bash
# 无需登录
curl -i http://localhost:8080/api/home/hot-books
```

响应头标明数据来源：

| 响应头 | 含义 |
|---|---|
| `X-Cache: HIT` | 命中缓存，未查询数据库 |
| `X-Cache: MISS` | 查询数据库，含 Redis 不可用时的降级 |
| `X-Cache: NULL_HIT` | 命中空标记，表示刚查询过且确实无数据 |
| `X-Cost-Ms` | 本次请求耗时，单位毫秒 |

### 8.2 命中率统计

```bash
# 取得管理员 token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# 清缓存、清统计、连续请求十次、查看结果
curl -s -X POST -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/home/hot-books/refresh
curl -s -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/home/cache-stats?reset=true"
for i in $(seq 1 10); do curl -s -o /dev/null http://localhost:8080/api/home/hot-books; done
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/home/cache-stats
```

实测结果为 `hit=9 miss=1 命中率=90.0%`。

### 8.3 三类失效场景

| 场景 | 后果 | 处理方式 |
|---|---|---|
| 缓存穿透 | 查询不存在的数据，每次请求都落到数据库 | 查询结果为空时写入 `__NULL__` 标记，六十秒后失效 |
| 缓存雪崩 | 大量 key 同时过期，数据库瞬时压力激增 | 过期时间为基础值加零至六十秒随机抖动 |
| 缓存击穿 | 热点 key 过期瞬间并发请求同时回源 | 同一 key 仅允许一个线程查询数据库，其余等待回填 |

### 8.4 Redis 不可用时的行为

接口正常返回，分三层保护：

1. 缓存调用内部捕获异常，失败时按无缓存处理，直接查询数据库；
2. 连接超时设为 500 毫秒，不做无限等待；
3. 熔断机制，连接失败后十秒内不再尝试，由后台线程探测恢复。

实测耗时：

| 场景 | 首页耗时 |
|---|---|
| 缓存命中 | 1 至 2 毫秒 |
| 缓存未命中，查询数据库 | 30 至 90 毫秒 |
| Redis 宕机，熔断生效 | 3 至 7 毫秒 |
| Redis 宕机瞬间 | 约 1.5 秒，随后进入熔断 |

Redis 恢复后无需重启应用，后台线程探测成功后自动解除熔断，日志输出 `Redis 已恢复，缓存解除熔断`。

### 8.5 写操作必须清缓存

影响热门列表的写操作，在数据库修改完成后须调用：

```java
homeService.evictHotBooks();
```

| 模块 | 需清缓存的时机 |
|---|---|
| 卖家图书 | 上架、下架、售出 |
| 管理员审核 | 审核通过、审核驳回 |
| 管理员运营 | 设置或取消 `is_hot` 标记 |
| 卖家图书 | 修改售价、封面、书名 |
| 任意 | 逻辑删除图书 |

采用删除缓存而非更新缓存：更新缓存需要先查库拼装完整列表再写回，两步之间若发生并发写，写回的可能是旧数据。删除后由下一次读请求自然回填，逻辑简单且不会写错。

### 8.6 新增缓存

```java
@Service
public class XxxService {

    // key 采用三段式：业务:对象:版本号。VO 结构变化时提升版本号，避免读到旧格式
    private static final String KEY = "book:detail:v1";
    private static final TypeReference<BookDetailVO> TYPE = new TypeReference<>() {};

    private final CacheService_胡欣怡 cacheService;

    public BookDetailVO getDetail(Long id) {
        String key = KEY + ":" + id;

        // 查缓存，结果为 HIT、NULL_HIT 或 MISS
        CacheService_胡欣怡.CacheResult<BookDetailVO> cached = cacheService.get(key, TYPE);
        if (cached.state() == CacheService_胡欣怡.CacheResult.State.HIT) {
            return cached.value();
        }
        if (cached.state() == CacheService_胡欣怡.CacheResult.State.NULL_HIT) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "图书不存在");
        }

        // 未命中，查询数据库后回填
        BookDetailVO vo = bookMapper.selectDetail(id);
        if (vo == null) {
            cacheService.setNull(key, Duration.ofSeconds(60));
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "图书不存在");
        }
        cacheService.set(key, vo, Duration.ofSeconds(300));
        return vo;
    }
}
```

三条约束：

1. 只使用 `CacheService_胡欣怡`，不直接注入 `RedisTemplate`，否则降级、熔断与命中率统计全部失效；
2. 必须显式指定过期时间，不写永久缓存；
3. key 携带版本号，VO 字段变更时提升版本号，旧 key 自然过期。

---

## 九、测试

测试分两层：自动化测试用于验证改动未破坏既有功能，手工脚本用于接口调试与答辩演示。

### 9.1 自动化测试

```bash
cd backend
mvn test
```

当前共 107 个用例，执行的用例全部通过，其中 13 个按条件跳过，跳过原因见本节末尾。

| 测试类 | 用例数 | 覆盖内容 |
|---|---|---|
| `AuthApiTest_胡欣怡` | 16 | 登录成功与失败、账号枚举防护、401 与 403、404 与 405、参数校验、OPTIONS 预检、白名单 |
| `RegisterApiTest_胡欣怡` | 10 | 注册成功与直接签发 token、密文落库、注册后可登录、重复用户名与手机号、非法输入拦截、拒绝注册管理员 |
| `ProfileApiTest_胡欣怡` | 11 | 改昵称与改手机号、旧号释放、手机号与他人重复、提交自己的号不算重复、字段规则与注册一致、空请求体不改数据、请求体带他人 id 无法越权 |
| `HomeApiTest_胡欣怡` | 8 | 游客浏览、字段泄露检查、首次回源与二次命中、清缓存生效、缓存与查库结果一致、越权访问 |
| `CacheServiceTest_胡欣怡` | 8 | 存取往返、集合类型不丢失、空标记、过期、删除、命中率统计 |
| `JwtUtilTest_胡欣怡` | 7 | 签名篡改、过期、alg 降级、伪造 token |
| `XssProtectionTest_胡欣怡` | 12 | 五类字符转义、双重转义、密码豁免、请求体与参数过滤 |
| `DataSecurityTest_胡欣怡` | 17 | 加解密往返、随机初始向量、密文篡改检测、脱敏规则 |
| `DataEncryptionDbTest_胡欣怡` | 3 | 落库后直接查询原始列确认为密文、读取自动解密 |
| `OwnershipCheckTest_胡欣怡` | 6 | 本人、他人、管理员三种身份下的归属判断 |
| `PathRoleRuleTest_胡欣怡` | 4 | 三类路径前缀的角色规则 |
| `SecurityGuardTest_胡欣怡` | 2 | 全工程 SQL 拼接扫描、日志敏感字段扫描 |
| `EntityMappingTest_胡欣怡` | 3 | 实体字段与建表脚本一致性 |

前置条件：数据库已初始化，`application-local.yml` 已填写密码。

Redis 非硬性依赖。未启动 Redis 时，与缓存相关的 12 个用例标记为跳过，构建仍为成功状态。验证方式：`mvn test -Dspring.data.redis.port=1`。

### 9.2 手工测试脚本

`backend/http/` 下三个文件，在 IDEA 中打开后点击请求左侧箭头即可发送：

| 文件 | 用途 |
|---|---|
| `00-公共_胡欣怡.http` | 健康检查、统一返回体、404 与 405、参数校验 |
| `01-认证与权限_胡欣怡.http` | 三类角色登录、取当前用户、401 与 403 场景 |
| `02-首页缓存_胡欣怡.http` | 热门图书、清缓存、命中率统计，含答辩演示脚本 |

脚本支持变量串联，登录后自动携带 token：

```
### 1. 登录
# @name buyerLogin
POST {{host}}/api/auth/login
...

### 2. 取当前用户
GET {{host}}/api/auth/me
Authorization: Bearer {{buyerLogin.response.body.$.data.token}}
```

`.http` 文件不参与编译，不影响服务运行，仅作为可执行请求清单使用。

### 9.3 执行时机

| 时机 | 要求 |
|---|---|
| 模块功能完成后 | `mvn test` |
| 修改公共层，包括拦截器、异常处理、缓存、返回体 | `mvn test`，必须执行 |
| 合并他人代码前 | `mvn test` |
| 演示前 | `mvn test`，并执行一遍 `.http` 脚本 |

---

## 十、常见问题

| 现象 | 原因 | 处理 |
|---|---|---|
| 启动报 `Access denied for user 'root'` | 数据库密码不正确 | 检查 `application-local.yml` 中的 `password` |
| 启动报 `Unknown database 'book_resale'` | 未执行初始化脚本 | 执行 3.1 节 |
| 8080 端口被占用 | 上次进程未退出 | 关闭旧进程，全组统一使用 8080，改端口会导致前端地址不一致 |
| `doc.html` 无法打开 | 端口不通或启动失败 | 检查控制台是否输出 `Started BookResaleApplication` |
| Maven 下载依赖较慢 | 首次下载全部依赖 | 工程已配置阿里云镜像，首次约一至三分钟 |
| 接口返回 401 | 未携带 `Authorization` 头，或 token 过期，或缺少 `Bearer ` 前缀 | 重新调用登录接口获取 token |
| 接口返回 403 | 当前账号角色不足 | 核对接口上的 `@RequireRole` 与账号 role |
| 需要查看 SQL 日志 | 默认关闭 | 将 `application.yml` 中 `com.book.resale.mapper` 临时改为 `DEBUG`，调试后改回 `INFO` |
| 首页接口持续返回 `X-Cache: MISS` | Redis 未启动或已熔断 | 执行 `redis-cli ping` 确认，检查 `/api/health` 的 `cache.status` |
| 日志反复输出缓存熔断 | Redis 长时间不可用，后台每十秒探测一次 | 启动 Redis 后自动恢复，无需重启应用 |
| 修改图书后首页数据未变 | 写操作未清缓存 | 调用 `homeService.evictHotBooks()` 或 `POST /api/home/hot-books/refresh` |
| 命中率低于 80% | Redis 刚启动或缓存刚被清空 | 预热数次；持续偏低时检查每次请求是否使用了不同的 key |
| 插入身份证号报 `Data too long` | 数据库字段长度未更新 | 重新执行 `03-数据库/init_胡欣怡.sql`，该字段已调整为 `VARCHAR(128)` |
| 用户详情报解密失败 | 加密密钥与其他成员不一致 | 确认 `app.security.data-key` 全组一致，或改用 `DATA_KEY` 环境变量统一注入 |
