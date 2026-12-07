# 业务模块骨架（胡欣怡提供）

> 这个目录**不是源代码目录**，里面的 `.java` 不参与编译，是给四位组员抄的骨架。
> 抄完之后请把你自己那份放进 `src/main/java/com/book/resale/...` 下，并按下表改名。

## 一、怎么用（四步）

| 步骤 | 动作 |
|---|---|
| 1 | 从本目录复制你那个模块的模板，例如 `SellerController_夏雅茹.java` |
| 2 | 粘贴到 `backend/src/main/java/com/book/resale/controller/seller/` 下 |
| 3 | 文件里的 `TODO` 逐条替换成你的实现（返回 `Result_胡欣怡.fail(...)` 的占位行删掉） |
| 4 | 跑一次 `mvn compile`，然后打开 `http://localhost:8080/doc.html` 确认接口出现在文档里 |

**这个目录里的文件不要改**——它是模板基线。改了别人抄到的就是错的。
需要调整约定（路径、返回结构）找胡欣怡改模板，并在群里通知。

## 二、四个模块的模板

| 模块 | 模板文件 | 接手人 | 路径前缀 |
|---|---|---|---|
| 卖家寄售 | `SellerController_夏雅茹.java` | 夏雅茹 | `/api/seller/` |
| 买家购物 | `BuyerController_张慧文.java` | 张慧文 | `/api/buyer/`、`/api/public/` |
| 订单售后 | `OrderController_徐诗灏.java` | 徐诗灏 | `/api/order/` |
| 管理员后台 | `AdminController_张靖宜.java` | 张靖宜 | `/api/admin/` |

完整接口清单见 `backend/docs/接口路径约定_胡欣怡.md`。

## 三、Service 层怎么写（照着抄，不用我再建模板）

Controller 只做三件事：接参数、调 Service、包成 `Result`。
**业务判断一律写在 Service，Controller 里不许出现 if 业务判断。**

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
                .eq(Consignment_胡欣怡::getSellerId, sellerId)   // 归属校验写进查询条件
                .eq(status != null, Consignment_胡欣怡::getStatus, status)
                .orderByDesc(Consignment_胡欣怡::getCreateTime);
        consignmentMapper.selectPage(page, wrapper);
        return PageResult_胡欣怡.of(page, this::toVO);
    }
}
```

## 四、四条必须遵守的约定

### 1. 实体不能直接返回给前端

实体里有 `is_deleted`、密码密文、身份证号、银行账号。**一律转成 VO 再返回。**

```java
// ❌ 错：把 isDeleted 也吐出去了
return Result_胡欣怡.ok(consignmentMapper.selectById(id));

// ✅ 对
return Result_胡欣怡.ok(toVO(consignmentMapper.selectById(id)));
```

### 2. 数据归属必须自己校验

路径前缀只保证「你是卖家」，**不保证「这张单是你的」**。

```java
Consignment_胡欣怡 c = consignmentMapper.selectById(id);
if (c == null || !c.getSellerId().equals(UserContext_胡欣怡.userId())) {
    throw new BusinessException_胡欣怡(ResultCode_胡欣怡.NOT_FOUND, "寄售单不存在");
}
```

同理：买家只能看自己的订单、自己的购物车、自己的地址。

### 3. 库存与状态变更必须防并发

下单、支付、接单这类操作，不要「先查再改」，会有并发覆盖。
用带条件的更新，靠数据库行锁保证只成功一次：

```java
// 只有 sale_status=1（在售）且 stock>0 时才扣减，返回影响行数
int affected = bookInfoMapper.update(null, new LambdaUpdateWrapper<BookInfo_胡欣怡>()
        .setSql("stock = stock - 1")
        .eq(BookInfo_胡欣怡::getId, bookId)
        .eq(BookInfo_胡欣怡::getSaleStatus, 1)
        .gt(BookInfo_胡欣怡::getStock, 0));
if (affected == 0) {
    throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STOCK_NOT_ENOUGH);
}
```

### 4. 改了图书数据要清首页缓存

首页热门图书走 Redis。以下操作改完数据库必须调一句：

```java
homeService.evictHotBooks();   // HomeService_胡欣怡 已提供
```

涉及的写操作：**上架、下架、售出、审核通过、改价、设置/取消热门、删除图书**。
漏了会出现「管理端显示已下架、首页还在卖」，这是联调期最容易被抓到的 bug。

## 五、动手前先看一眼这两个现成的完整例子

| 文件 | 看什么 |
|---|---|
| `controller/HomeController_胡欣怡.java` | 一个最小可用的 Controller：怎么返回 `Result`、怎么写接口文档注解、怎么设响应头 |
| `service/HomeService_胡欣怡.java` | 一个完整业务实现：读缓存、回源、写回、失效 |

这两个是已实现并通过测试的代码，写法可以直接照搬。
