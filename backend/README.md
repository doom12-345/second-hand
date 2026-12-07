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
| **Redis 缓存** | 首页热门图书走缓存，含穿透/雪崩/击穿防护、命中率统计、Redis 宕机自动降级 |
| 启动自检 | 启动时主动连一次库和 Redis，把结果打进控制台 |
| 写法模板 | `entity/UserInfo.java` + `mapper/UserInfoMapper.java` 可照抄 |

**还没有的**（按分工排期推进）：注册接口、各业务模块的 Service/Controller、接口测试集。

---

## 二、三步跑起来

### 第 1 步：建库建表

```bash
mysql -u root -p < 03-数据库/init_胡欣怡.sql
```

或者用 Navicat / DBeaver 打开 `03-数据库/init_胡欣怡.sql` 全选执行。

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
数据库版本：8.0.xx
当前库：book_resale
Redis 连接成功：首页热门图书走缓存
接口文档：http://localhost:8080/doc.html
健康检查：http://localhost:8080/api/health
================================================
```

然后浏览器打开：

| 地址 | 用途 |
|---|---|
| http://localhost:8080/doc.html | 接口文档（推荐，可直接调试） |
| http://localhost:8080/api/health | 健康检查，含数据库状态 |
| http://localhost:8080/api/ping | 最小连通性测试 |

### 第 4 步：启动 Redis（可选，但答辩建议开）

Redis 目前只服务一个功能：首页热门图书缓存。**不启动也能跑** —— 缓存会自动降级为直查数据库，所有接口都正常，只是看不到命中率，也演示不了缓存效果。

启动自检会明确告诉你状态：

```
Redis 连接成功：首页热门图书走缓存      ← 正常
Redis 未连通：缓存已降级，接口自动改为直查数据库   ← 没启动，但系统能用
```

**Windows 免安装版**（项目开发用的就是这个，12 MB，不用管理员权限）：

1. 下载 https://github.com/tporadowski/redis/releases → 选 `Redis-x64-5.0.14.1.zip`
2. 解压到任意目录，例如 `D:\tools\redis`
3. 在该目录打开命令行，执行：

```bat
redis-server.exe
```

看到 `Ready to accept connections` 就好了。**这个窗口不要关**，关掉 Redis 就停了。

验证（另开一个窗口）：

```bat
redis-cli.exe ping
```

返回 `PONG` 即成功。组员的 Redis 端口默认就是 6379，与本项目配置一致，不需要改配置。

> 如果 Redis 装了密码或改了端口，在 `backend/application-local.yml` 里补一行即可，不要改公共配置：
> ```yaml
> spring:
>   data:
>     redis:
>       password: "你的密码"
>       port: 6379
> ```

---

## 三、目录结构

```
backend/
├── pom.xml                          依赖清单
├── tools/GenHash.java               生成 BCrypt 密码的工具（重置演示账号密码时用）
├── http/                            手工接口测试脚本（IDEA 里点一下就能发请求）
├── docs/接口路径约定_胡欣怡.md       51 个接口的路径/方法/权限/负责人，新增接口先在这里加一行
├── 骨架模板/                        四个业务模块的 Controller 骨架，组员复制后填充（不参与编译）
├── src/test/java/com/book/resale/   自动化测试（mvn test 运行）
└── src/main/
    ├── java/com/book/resale/
    │   ├── BookResaleApplication_胡欣怡.java   启动类
    │   ├── common/      Result_胡欣怡 统一返回体 / PageResult_胡欣怡 分页返回体 /
    │   │                PageQuery_胡欣怡 分页入参 / 业务异常 / 全局异常处理 / 返回码
    │   ├── config/      MyBatis-Plus、跨域、接口文档、拦截器注册、启动自检
    │   ├── security/    JWT 工具、BCrypt、登录拦截器、@RequireRole、UserContext
    │   ├── controller/  AuthController_胡欣怡（登录/当前用户）、
    │   │                HomeController_胡欣怡（热门图书）、HealthController_胡欣怡
    │   ├── service/     业务接口；service/impl/ 下是具体实现
    │   │                CacheService_胡欣怡（缓存封装，所有缓存读写都走它）、HomeService_胡欣怡（首页）
    │   ├── dto/         接口入参对象（带校验注解，如 LoginDTO_胡欣怡）
    │   ├── vo/          接口出参对象（如 UserVO_胡欣怡，不含敏感字段）
    │   ├── mapper/      17 张表各一个 Mapper，均继承 BaseMapper
    │   └── entity/      17 张表各一个实体，字段与 init_胡欣怡.sql 一一对应
    └── resources/
        ├── application.yml          全部配置，改密码不要改这里（见第 2 步）
        └── mapper/                  XML 写复杂 SQL 时放这里（暂空）
```

> **⚠️ 命名规范（会影响你写的每一行代码）**
> 按作业要求，源代码文件名后缀补负责人姓名，Java 类名必须与文件名一致，所以**类名也带后缀**。
> 你调用这些公共类时也要带：
> `Result_胡欣怡.ok(...)`、`PageResult_胡欣怡.of(...)`、`UserContext_胡欣怡.userId()`、`@RequireRole_胡欣怡(3)`。
> 写成 `Result.ok(...)` 会编译不过。

分层约定：`controller` 只做参数接收与返回，`service` 写业务判断，`mapper` 只碰数据库。**不允许 controller 直接调 mapper**，否则联调期改字段会牵连两层。

---

## 四、写第一个接口照着这个来

最省事的方式：直接复制 `backend/骨架模板/` 里你那个模块的 Controller，
路径和方法名已经按《接口路径约定》定好了，你只填业务实现。
骨架怎么用、Service 层怎么写、四条必须遵守的约定，见 `backend/骨架模板/README_胡欣怡.md`。

如果你要从零写一个，最小可用形状是这样：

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

四条必须遵守的约定：

1. **返回值一律用 `Result_胡欣怡` 包一层**，不要直接返回实体或 List。
2. **实体不要直接返给前端**，转成 `VO`。`UserInfo_胡欣怡.password` 已加 `@JsonIgnore` 兜底，但不要把兜底当规范。
3. **删除用软删除**。实体里 `is_deleted` 已加 `@TableLogic`，
   Mapper 调 `deleteById(id)` 会自动变成 `UPDATE ... SET is_deleted = 1`，不要手写 delete 语句。
   注意：只有继承 `BaseMapper` 的方法有这个保护，**手写 `@Select`/XML 的 SQL 必须自己带 `is_deleted = 0`**。
4. **分页统一用 `PageQuery_胡欣怡` + `PageResult_胡欣怡`**，不要自己定义 `pageNo`/`pageSize` 字段名，
   否则前端要为每个接口记一套参数名。

---

## 五、演示账号

执行 `init_胡欣怡.sql` 后自动生成，初始密码全部为 `123456`：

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

| 白名单 | 说明 |
|---|---|
| `/api/auth/login` | 登录接口本身 |
| `/api/health`、`/api/ping` | 健康检查 |
| `/api/home/hot-books` | 首页热门图书，游客要能看（精确路径，不是 `/api/home/**`） |
| `/api/public/**` | **唯一整段放行的前缀**，只放"游客可读的只读数据" |

**其余所有 `/api/**` 默认都要登录**——组员新写的接口自动受保护，不需要额外配置。

需要游客访问的新接口，**放到 `/api/public/` 下面**，不用改拦截器配置。
`/api/public/` 是唯一的公开前缀，**管理类接口一律不许挂到这里**——挂上去等于对所有游客敞开。

### 角色限制

两条规则**同时**生效：

**① 路径前缀规则（自动生效，不用写注解）**

| 前缀 | 允许的角色 |
|---|---|
| `/api/admin/` | 仅 3 管理员 |
| `/api/seller/` | 2 卖家、3 管理员 |
| `/api/buyer/` | 1/2/3 任一登录用户 |
| 其他前缀 | 登录即可，不限角色 |

这条兜底是为了防"忘写注解"：5 个人并行开发，漏一个注解管理接口就对所有人敞开，而且不报错。
实现在 `security/AuthInterceptor.java` 的 `PATH_ROLES`，测试在 `PathRoleRuleTest_胡欣怡`。

**② 注解（需要更严时用）**

```java
@RequireRole(3)          // 只有管理员
@RequireRole({2, 3})     // 卖家或管理员
```

样例在 `GET /api/auth/admin-check`：用 buyer01 调返回 403，用 admin 调返回 200。

⚠️ 给整个 Controller 类加 `@RequireRole(2)` 要谨慎：`/api/seller/**` 已允许管理员进入（代操作），
类上再加 `(2)` 会把管理员挡在外面。前缀规则够用时就不必加注解。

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

## 七、缓存怎么用（Redis）

缓存只做了一件事：**首页热门图书列表**（`book_info.is_hot = 1`）。这一节说明怎么写、什么时候必须清，以及怎么拿命中率。

### 接口与观测

```bash
# 不需要登录（游客也能看首页）
curl -i http://localhost:8080/api/home/hot-books
```

响应头里带着数据来源，这是排查缓存有没有生效最直接的方式：

| 响应头 | 含义 |
|---|---|
| `X-Cache: HIT` | 走的缓存，没查数据库 |
| `X-Cache: MISS` | 查了数据库（包含 Redis 不可用时的降级） |
| `X-Cache: NULL_HIT` | 命中"空标记"，说明刚查过且确实没数据 |
| `X-Cost-Ms` | 本次请求耗时（毫秒），可直接对比命中与未命中的差距 |

### 命中率怎么看

```bash
# 先拿管理员 token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# 清缓存 → 清统计 → 连打 10 次 → 看命中率
curl -s -X POST -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/home/hot-books/refresh
curl -s -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/home/cache-stats?reset=true"
for i in $(seq 1 10); do curl -s -o /dev/null http://localhost:8080/api/home/hot-books; done
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/home/cache-stats
```

实测结果：`hit=9 miss=1 命中率=90.0%`（第 1 次回源，后 9 次命中）。

### 三个必须知道的概念（答辩考点）

| 问题 | 后果 | 本项目怎么处理 |
|---|---|---|
| **穿透** | 查不存在的数据，每次都打到数据库 | 查不到也写一个 `__NULL__` 标记，60 秒后自然消失 |
| **雪崩** | 大量 key 同一秒过期，数据库瞬间被压垮 | 过期时间 = 600 秒 + 随机 0~60 秒抖动（实测每次写入 TTL 都不同） |
| **击穿** | 热点 key 刚过期，并发请求同时回源 | 同一个 key 只放一个线程查库，其余等回填后命中（实测 20 并发只有 1 次回源） |

### Redis 挂了会怎样

不会怎样，接口照常返回。分三层保护：

1. 所有缓存调用内部 catch，失败就当"没缓存"，回源查库；
2. 连接超时设 500ms，不会无限等待；
3. **熔断**：连不上就 10 秒内不再尝试，由后台线程探测恢复。

实测数据：

| 场景 | 首页耗时 |
|---|---|
| 缓存命中 | 1~2 ms |
| 缓存未命中，查库 | 30~90 ms |
| Redis 宕机（熔断生效） | 3~7 ms（直接查库） |
| Redis 刚好宕机那一刻 | 约 1.5 秒（Lettuce 连接重试），之后进入熔断 |

Redis 恢复后**不需要重启应用**，后台线程探测到就自动解除熔断，日志会打印 `Redis 已恢复，缓存解除熔断`。

### ⚠️ 组员必看：哪些写操作必须清缓存

这是并行开发时最容易出的事故——**别人改了图书，首页还是旧的**。

凡是会影响热门列表的写操作，**改完数据库就调一次**：

```java
homeService.evictHotBooks();
```

清单（对号入座，你的模块有这些操作就加上）：

| 你的模块 | 必须清缓存的时机 |
|---|---|
| 卖家 / 图书 | 图书上架、下架、售出 |
| 管理员 / 审核 | 审核通过、审核驳回 |
| 管理员 / 运营 | 设置或取消 `is_hot` 热门标记 |
| 卖家 / 图书 | 修改售价、封面、书名 |
| 任意 | 删除图书（逻辑删除） |

> 为什么是"删缓存"而不是"改缓存"：改缓存要先查库拼出完整列表再写回，两步之间若有并发写，写回的可能是旧列表。删掉后由下一次读请求自然回填，简单且不会写错。

### 给自己的模块加缓存（照这个写）

```java
@Service
public class XxxService {

    // 1. key 三段式：业务:对象:版本号。版本号在 VO 结构变化时改，避免读到旧格式
    private static final String KEY = "book:detail:v1";
    private static final TypeReference<BookDetailVO> TYPE = new TypeReference<>() {};

    private final CacheService cacheService;

    public BookDetailVO getDetail(Long id) {
        String key = KEY + ":" + id;

        // 2. 查缓存（三态：HIT / NULL_HIT / MISS）
        CacheService.CacheResult<BookDetailVO> cached = cacheService.get(key, TYPE);
        if (cached.state() == CacheService.CacheResult.State.HIT) {
            return cached.value();          // 命中，直接返回
        }
        if (cached.state() == CacheService.CacheResult.State.NULL_HIT) {
            throw new BusinessException(ResultCode.NOT_FOUND, "图书不存在");  // 命中空标记
        }

        // 3. 未命中 → 查库 → 回填
        BookDetailVO vo = bookMapper.selectDetail(id);
        if (vo == null) {
            cacheService.setNull(key, Duration.ofSeconds(60));   // 防穿透
            throw new BusinessException(ResultCode.NOT_FOUND, "图书不存在");
        }
        cacheService.set(key, vo, Duration.ofSeconds(300));      // 普通数据 5 分钟足够
        return vo;
    }
}
```

三条规矩：

1. **只用 `CacheService`**，不要自己注入 `RedisTemplate` —— 否则降级、熔断、命中率统计全部失效；
2. **TTL 必须显式传**，不要写永不过期的缓存；
3. **key 带版本号**，VO 字段改了就把 `v1` 改成 `v2`，旧的 key 自然过期。

---

## 八、常见问题

| 现象 | 原因 | 处理 |
|---|---|---|
| 启动报 `Access denied for user 'root'` | 数据库密码没填对 | 检查 `application-local.yml` 里的 `password`（见第 2 步） |
| 启动报 `Unknown database 'book_resale'` | 没执行 `init_胡欣怡.sql` | 先执行第 1 步 |
| 8080 端口被占用 | 上次的进程没关 | 换端口：`server.port: 8081`，或关掉旧进程 |
| `doc.html` 打不开 | 端口不通或启动失败 | 先看控制台有没有 `Started BookResaleApplication` |
| Maven 下载依赖很慢 | 首次下载全部依赖 | 工程已配阿里云镜像，首次约 1–3 分钟，属正常 |
| 8080 起不来但改端口就好 | 同端口被别的服务占着 | 建议全组统一用 8080，改端口会让前端对不上 |
| 接口返回 401 | 没带 `Authorization` 头，或 token 过期，或漏了 `Bearer ` 前缀 | 先调登录拿新 token |
| 接口返回 403 | 当前账号角色不够 | 检查接口上的 `@RequireRole` 与登录账号的 role |
| 想看 SQL 日志 | 默认关了 | 把 `application.yml` 里 `com.book.resale.mapper` 改成 `DEBUG`，**调完改回 INFO**（DEBUG 会打印查询结果，含密码密文） |
| 首页接口一直是 `X-Cache: MISS` | Redis 没启动，或已被熔断 | `redis-cli ping` 看是否 `PONG`；测 `/api/health` 看 `cache.status` |
| 日志刷 `缓存熔断` | Redis 长时间不可用，后台每 10 秒探测一次 | 启动 Redis 即可自动恢复，不用重启应用 |
| 改了图书但首页还是旧的 | 写操作后没清缓存 | 调 `homeService.evictHotBooks()`，或管理接口 `POST /api/home/hot-books/refresh` |
| 命中率低于 80% | Redis 刚启动或缓存刚被清空 | 预热几次即可；持续偏低则检查是不是每次请求都走了不同的 key |

---

## 九、给组员的两条提醒

1. **不要改 `src/main/resources/application.yml`，更不要提交你自己的密码**。数据库密码写在 `backend/application-local.yml`（已被 `.gitignore` 排除），各自维护、互不影响。要加新的公共配置再改 `application.yml`，并先在群里说一声。
2. **建表和改字段必须先说一声**。表结构是全组共用的契约，一个人改字段，四个模块都要跟着改。**另外：改了图书相关数据记得清缓存**（见第七节最后一段）。

---

## 十、接口测试

测试分两层：**自动化**（改完代码一条命令验证没改坏）和**手工**（组员调接口、答辩演示）。

### 自动化：`mvn test`

```bash
cd backend
mvn test
```

当前共 **39 个用例**，全部通过：

| 测试类 | 用例数 | 覆盖内容 |
|---|---|---|
| `AuthApiTest` | 16 | 登录成功/失败、账号枚举防护、401/403/404/405、参数校验、OPTIONS 预检、白名单 |
| `HomeApiTest` | 8 | 游客浏览、字段不泄露、首次回源/二次命中、清缓存生效、缓存与查库结果一致、管理接口越权 |
| `CacheServiceTest` | 8 | 存取往返、列表类型不丢、空标记、TTL 过期、删除、命中率统计 |
| `JwtUtilTest` | 7 | 签名篡改、过期、alg 降级、伪造 token |

**前置条件**：MySQL 已建库（README 第 1 步）、`application-local.yml` 已填密码（第 2 步）。

**Redis 不是硬性依赖**：没启动 Redis 时，与缓存相关的 8 个用例会显示 **Skipped**（跳过），构建仍然 SUCCESS。不会因为"我没装 Redis"就把测试跑成红色。

> 实测：用 `mvn test -Dspring.data.redis.port=1` 模拟无 Redis，结果 `Tests run: 8, Failures: 0, Skipped: 8`，构建成功。

### 手工：`.http` 文件

`backend/http/` 下三个文件，在 IDEA 里打开后，点每个请求左侧的绿色箭头即可发送：

| 文件 | 用途 |
|---|---|
| `00-公共.http` | 健康检查、统一返回体、404/405/参数校验 |
| `01-认证与权限.http` | 三个角色登录、取当前用户、401/403 场景 |
| `02-首页缓存.http` | 热门图书、清缓存、命中率统计，含**答辩演示脚本** |

`.http` 文件支持变量串联，例如登录后自动把 token 带到下个请求：

```
### 1. 登录
# @name buyerLogin
POST {{host}}/api/auth/login
...

### 2. 取当前用户
GET {{host}}/api/auth/me
Authorization: Bearer {{buyerLogin.response.body.$.data.token}}
```

> 注意：`.http` 文件不是代码，不会被编译，也不会影响服务运行。它只是可执行的请求清单，用来代替手工在 Postman 里一个个填参数。

### 什么时候该跑测试

| 时机 | 跑什么 |
|---|---|
| 自己模块改完，准备提测 | `mvn test` |
| 动了公共层（拦截器、异常处理、缓存、返回体） | `mvn test`，必跑 |
| 每次合并别人代码前 | `mvn test` |
| 给老师/评委演示前 | `mvn test` + 打开 `.http` 走一遍 |
