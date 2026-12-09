# 业务模块骨架

本目录不是源代码目录。目录内的 `.java` 文件不参与编译，用于给四位业务模块负责人提供统一骨架。
复制后请放入 `src/main/java/com/book/resale/...`，并按第二节的对应关系命名。

## 一、使用步骤

| 步骤 | 操作 |
|---|---|
| 1 | 复制本目录中属于自己模块的模板，例如 `SellerController_夏雅茹.java` |
| 2 | 放入 `backend/src/main/java/com/book/resale/controller/` 下对应子包 |
| 3 | 将文件内的 `TODO` 逐条替换为实现代码，并删除返回 `Result_胡欣怡.fail(...)` 的占位行 |
| 4 | 执行 `mvn compile`，打开 `http://localhost:8080/doc.html` 确认接口已出现 |

本目录文件为模板基线，请勿修改。若需调整路径或返回结构，由胡欣怡统一修改模板并在群内通知。

## 二、四个模块的模板

| 模块 | 模板文件 | 负责人 | 路径前缀 |
|---|---|---|---|
| 卖家寄售 | `SellerController_夏雅茹.java` | 夏雅茹 | `/api/seller/` |
| 买家购物 | `BuyerController_张慧文.java` | 张慧文 | `/api/buyer/`、`/api/public/` |
| 订单售后 | `OrderController_徐诗灏.java` | 徐诗灏 | `/api/order/` |
| 管理员后台 | `AdminController_张靖宜.java` | 张靖宜 | `/api/admin/` |

完整接口清单见 `backend/docs/接口路径约定_胡欣怡.md`。

## 三、Service 层写法

Controller 只承担三件事：接收参数、调用 Service、包装为 `Result`。
业务判断全部写在 Service 层，Controller 中不得出现业务分支。

```java
// 1) 接口
package com.book.resale.service;

public interface ConsignmentService_夏雅茹 {

    /** 提交寄售申请，返回寄售单号。 */
    String submit(Long sellerId, ConsignmentCreateDTO_夏雅茹 dto);

    /** 我的寄售单分页列表。 */
    PageResult_胡欣怡<ConsignmentVO_夏雅茹> pageMine(Long sellerId, PageQuery_胡欣怡 query, Integer status);
}

// 2) 实现
package com.book.resale.service.impl;

@Service
public class ConsignmentServiceImpl_夏雅茹 implements ConsignmentService_夏雅茹 {

    private final ConsignmentMapper_胡欣怡 consignmentMapper;

    public ConsignmentServiceImpl_夏雅茹(ConsignmentMapper_胡欣怡 consignmentMapper) {
        this.consignmentMapper = consignmentMapper;
    }

    @Override
    public PageResult_胡欣怡<ConsignmentVO_夏雅茹> pageMine(Long sellerId, PageQuery_胡欣怡 query, Integer status) {
        Page<Consignment_胡欣怡> page = query.toPage();
        LambdaQueryWrapper<Consignment_胡欣怡> wrapper = new LambdaQueryWrapper<Consignment_胡欣怡>()
                .eq(Consignment_胡欣怡::getSellerId, sellerId)   // 归属条件写进查询
                .eq(status != null, Consignment_胡欣怡::getStatus, status)
                .orderByDesc(Consignment_胡欣怡::getCreateTime);
        consignmentMapper.selectPage(page, wrapper);
        return PageResult_胡欣怡.of(page, this::toVO);
    }
}
```

## 四、四项强制约定

### 4.1 实体不得直接返回前端

实体包含 `is_deleted`、密码密文、身份证号与银行账号，须转换为 VO 后返回。

```java
// 错误写法，isDeleted 等内部字段会一并返回
return Result_胡欣怡.ok(consignmentMapper.selectById(id));

// 正确写法
return Result_胡欣怡.ok(toVO(consignmentMapper.selectById(id)));
```

### 4.2 数据归属须自行校验

路径前缀只保证角色符合要求，不保证该条数据属于当前用户。

```java
Consignment_胡欣怡 c = consignmentMapper.selectById(id);
if (c == null || !c.getSellerId().equals(UserContext_胡欣怡.userId())) {
    throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "寄售单不存在");
}
```

买家查询订单、购物车、收货地址时同样需要附带归属条件。

### 4.3 库存与状态变更须防并发

下单、支付、审核等操作不得采用先查询后修改的写法，须使用条件更新，由数据库行锁保证仅一次成功：

```java
// 仅当 sale_status = 1 且在售库存大于 0 时扣减，返回影响行数
int affected = bookInfoMapper.update(null, new LambdaUpdateWrapper<BookInfo_胡欣怡>()
        .setSql("stock = stock - 1")
        .eq(BookInfo_胡欣怡::getId, bookId)
        .eq(BookInfo_胡欣怡::getSaleStatus, 1)
        .gt(BookInfo_胡欣怡::getStock, 0));
if (affected == 0) {
    throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STOCK_NOT_ENOUGH);
}
```

### 4.4 图书数据变更后须清首页缓存

首页热门图书走 Redis 缓存，下列操作在修改数据库后须调用一次：

```java
homeService.evictHotBooks();   // HomeService_胡欣怡 已提供
```

涉及上架、下架、售出、审核通过、改价、设置或取消热门标记、删除图书。
遗漏会导致管理端显示已下架而首页仍在展示，属于联调阶段最常见的问题。

## 五、可参照的完整实现

| 文件 | 参照内容 |
|---|---|
| `controller/HomeController_胡欣怡.java` | 最小可用 Controller：返回 `Result`、编写接口文档注解、设置响应头 |
| `service/HomeService_胡欣怡.java` | 完整业务实现：读缓存、回源查询、回填、失效 |

以上两份代码已通过测试，写法可直接沿用。
