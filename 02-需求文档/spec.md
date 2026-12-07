# 二手书寄售平台需求规格说明书

版本：V1.0　　编写人：胡欣怡　　编写日期：2026 年 12 月 6 日　　适用项目：软件工程课程大作业

## 修订记录

| 版本 | 日期 | 修订人 | 修订说明 |
|---|---|---|---|
| V1.0 | 2026-12-06 | 胡欣怡 | 首次编写。确定系统功能范围、业务规则与全部数据表字段 |

## 1 引言

### 1.1 编写目的

本文件定义"二手书寄售平台"的功能需求、业务规则与数据结构，作为小组五人并行开发的统一依据。具体用途有三：一是作为数据库建表的直接输入；二是作为各模块接口字段的约定来源；三是作为设计说明书第 3 章功能需求与第 4 章数据需求的基础稿。

读者对象为项目组全体成员与指导教师。

### 1.2 项目背景

校园内二手书流转长期依赖微信群、跳蚤市场等非正式渠道，存在三个问题：价格无标准、交易无担保、书的品相与实际不符。本平台采取"平台代售"模式，即卖家把书寄给平台，平台完成质检、定价、上架、发货与结算，用一道线下质检解决品相争议，用平台担保解决交易信任问题。

与普通二手交易平台（闲鱼式 C2C）的区别在于：普通平台只提供信息撮合，本平台承担仓储与质检职责，因此多出"寄售单""质检""结算"三个核心环节，这也是本项目的主要设计内容。

### 1.3 名词与术语

| 术语 | 说明 |
|---|---|
| 寄售 | 卖家将书籍交给平台，由平台代为定价、上架、销售，售出后向卖家结算 |
| 寄售单 | 卖家一次提交的寄售申请的完整记录，贯穿审核、质检、入库、上架、结算全过程 |
| 品相 | 二手书的物理状况等级，本系统分五级，见 4.1 节 |
| 质检 | 平台对收到的书籍核对 ISBN、检查品相、判定是否为正版的过程 |
| 上架 | 质检合格的书进入在售状态，买家可见并可下单 |
| 结算 | 书籍售出后，平台按抽成比例计算并支付给卖家的款项 |
| 仲裁 | 买卖双方对退款存在争议时，由管理员作出最终判定 |
| SKU | 最小库存单位，本项目中一本书的某一个品相即为一个 SKU |
| ISBN | 国际标准书号，13 位数字，用于唯一标识一本书的版本 |

### 1.4 参考资料

| 资料 | 用途 |
|---|---|
| 《软件工程》课程大作业评分标准 | 确定文档结构与工作量要求 |
| newbee-mall 开源商城（GitHub，约 1.1 万 Star） | 参考分层目录结构、订单状态机设计与接口组织方式 |
| litemall 开源商城（GitHub，约 2 万 Star） | 参考商品分类与购物车的数据模型 |
| 分工方案文档 | 确定模块划分与责任人 |

说明：以上开源项目仅作结构与设计思路参考，本项目代码全部自行实现，不复制其源码。

## 2 项目概述

### 2.1 项目定位

面向校园场景的二手书寄售代卖平台。卖家寄书、平台质检代卖、买家在线购买、平台向卖家结算。技术形态为前后端分离的 Web 应用：买家与卖家使用移动端页面（Vant），管理员使用 PC 端后台（Element Plus）。

### 2.2 用户角色

| 角色 | 说明 | 主要操作 |
|---|---|---|
| 游客 | 未登录用户 | 浏览首页、搜索图书、查看详情 |
| 买家 | 注册用户，role=1 | 加购物车、下单、支付、收货、评价、申请退款 |
| 卖家 | 注册用户，role=2 | 提交寄售、查看寄售状态、绑定收款账户、申请提现 |
| 管理员 | role=3 | 审核寄售、质检核验、商品管理、售后仲裁、提现审核、数据统计 |

同一账号可同时具备买家与卖家身份，通过 role 字段区分默认视角；管理员账号独立，不参与交易。

### 2.3 业务流程

#### 2.3.1 寄售流程

卖家扫码或输入 ISBN → 填写品相与期望售价 → 提交寄售单（状态 0 待审核）→ 管理员审核（通过 / 驳回）→ 卖家寄书 → 平台收货登记 → 质检（合格 / 不合格）→ 入库并分配货位 → 平台定价并上架（生成商品）→ 买家下单售出 → 生成结算单 → 卖家申请提现。

#### 2.3.2 购买流程

游客浏览或搜索 → 进入图书详情 → 加入购物车 → 选择收货地址 → 结算（计算运费与满减）→ 提交订单 → 支付 → 平台发货 → 买家确认收货 → 评价。

#### 2.3.3 售后流程

买家申请退款（仅退款 / 退货退款）→ 平台初审 → 通过则退款，驳回则进入仲裁 → 管理员查看凭证作出判定 → 退款完成或关闭申请。

## 3 功能需求

优先级说明：P0 为必须实现（缺一不可，直接影响"功能完整性"评分）；P1 为应当实现；P2 为可选。

### 3.1 卖家寄售模块

| 编号 | 功能名称 | 功能说明 | 优先级 |
|---|---|---|---|
| F-SELL-01 | ISBN 扫码识别 | 调用摄像头扫码获取 ISBN，查询第三方图书接口返回书名、作者、出版社、定价、封面；识别失败时允许手工录入 | P0 |
| F-SELL-02 | 寄售申请提交 | 选择书籍、填写品相、期望售价、瑕疵说明、上传实物照片，生成寄售单 | P0 |
| F-SELL-03 | 寄售管理列表 | 按状态筛选查看本人寄售单，显示当前所处环节与流转时间 | P0 |
| F-SELL-04 | 寄售状态追踪 | 查看单条寄售单的完整流转记录，含审核结论、质检说明、驳回原因 | P0 |
| F-SELL-05 | 寄送登记 | 卖家填写寄出快递公司与快递单号 | P1 |
| F-SELL-06 | 收款账户绑定 | 绑定银行卡或支付宝账户，用于结算收款，支持设为默认 | P0 |
| F-SELL-07 | 收益查看 | 查看已售书籍的结算单明细：售价、抽成、应付金额、结算状态 | P0 |
| F-SELL-08 | 提现申请 | 对已结算金额发起提现，填写金额与收款账户，查看提现进度 | P0 |
| F-SELL-09 | 寄售单取消 | 待审核状态可主动取消 | P1 |

### 3.2 买家购物模块

| 编号 | 功能名称 | 功能说明 | 优先级 |
|---|---|---|---|
| F-BUY-01 | 首页展示 | 轮播图、分类入口、热门图书推荐（读 Redis 缓存）、新上架图书 | P0 |
| F-BUY-02 | 分类浏览 | 按一级 / 二级分类查看图书列表，支持分页 | P0 |
| F-BUY-03 | 图书搜索 | 按书名、作者、ISBN 模糊搜索，支持关键词高亮 | P0 |
| F-BUY-04 | 多条件筛选排序 | 按品相、价格区间、分类筛选；按价格、上架时间、销量排序 | P0 |
| F-BUY-05 | 图书详情 | 展示封面、多图、品相、瑕疵说明、卖家信息、库存、评价列表 | P0 |
| F-BUY-06 | 购物车管理 | 加入购物车、修改数量、删除、勾选结算、失效商品提示 | P0 |
| F-BUY-07 | 结算页计算 | 展示商品金额、运费、满减优惠、应付金额；选择收货地址 | P0 |
| F-BUY-08 | 提交订单 | 校验库存与商品状态，锁定库存，生成订单 | P0 |
| F-BUY-09 | 收货地址管理 | 新增、编辑、删除、设为默认收货地址 | P0 |
| F-BUY-10 | 我的收藏 | 收藏与取消收藏图书 | P2 |

### 3.3 订单与售后模块

| 编号 | 功能名称 | 功能说明 | 优先级 |
|---|---|---|---|
| F-ORD-01 | 订单创建 | 由结算页提交生成订单主表与明细，写收货信息快照 | P0 |
| F-ORD-02 | 订单支付 | 对接支付，生成支付流水记录，回调更新订单状态 | P0 |
| F-ORD-03 | 订单状态流转 | 按状态机驱动：待付款→待发货→待收货→已完成，旁支已取消 / 退款中 / 已退款 | P0 |
| F-ORD-04 | 订单列表与详情 | 按状态分页查看订单，查看明细、金额构成、物流信息 | P0 |
| F-ORD-05 | 取消订单 | 待付款状态可取消，超时未支付自动关闭并释放库存 | P0 |
| F-ORD-06 | 物流轨迹 | 发货时录入快递公司与单号，展示物流状态与轨迹 | P1 |
| F-ORD-07 | 确认收货 | 买家确认收货，订单转为已完成，触发结算单生成 | P0 |
| F-ORD-08 | 评价提交 | 对订单中每本书评分（1-5 星）与文字评价，支持匿名 | P0 |
| F-ORD-09 | 退款申请 | 选择退款类型、原因，填写说明并上传凭证 | P0 |
| F-ORD-10 | 退款处理 | 平台审核退款申请，通过则退款，驳回则转仲裁 | P0 |

### 3.4 管理员后台模块

| 编号 | 功能名称 | 功能说明 | 优先级 |
|---|---|---|---|
| F-ADM-01 | 管理端登录 | 独立登录入口，仅 role=3 可进入 | P0 |
| F-ADM-02 | 数据看板 | 今日订单数、成交额、待审核寄售数、待处理售后数、库存总量 | P0 |
| F-ADM-03 | 用户管理 | 查看用户列表，启用 / 禁用账号，查看实名信息 | P0 |
| F-ADM-04 | 寄售审核 | 审核寄售申请，通过与驳回（填写原因） | P0 |
| F-ADM-05 | 仓储质检 | 收货登记、质检核验（合格 / 不合格）、分配货位、入库 | P0 |
| F-ADM-06 | 图书定价上架 | 质检通过后核定售价与抽成比例，生成商品并上架 | P0 |
| F-ADM-07 | 商品管理 | 编辑图书信息、上下架、调整价格与库存 | P0 |
| F-ADM-08 | 售后仲裁 | 查看退款争议与凭证，作出退款或驳回判定 | P0 |
| F-ADM-09 | 提现审核 | 审核卖家提现申请，标记打款结果 | P0 |
| F-ADM-10 | 分类管理 | 维护图书分类树 | P1 |
| F-ADM-11 | 操作日志 | 记录每次审核、质检、仲裁的操作人与结论，可追溯 | P1 |

### 3.5 公共基础模块

| 编号 | 功能名称 | 功能说明 | 优先级 |
|---|---|---|---|
| F-COM-01 | 用户注册 | 手机号或用户名注册，密码加密存储，默认角色为买家 | P0 |
| F-COM-02 | 登录与鉴权 | 登录签发 JWT，接口按角色校验权限，无 token 拒绝访问 | P0 |
| F-COM-03 | 个人信息维护 | 修改昵称、头像、手机号、学校信息 | P1 |
| F-COM-04 | 统一返回与异常处理 | 统一响应结构，业务异常统一捕获并返回可读提示 | P0 |
| F-COM-05 | 接口文档 | 集成 Knife4j，提供可在线调试的接口文档 | P1 |

## 4 业务规则

> 本节所有数值为本次编写的**建议默认值**，需组内确认后固化（见第 7 章）。

### 4.1 品相分级规则

| 等级值 | 名称 | 判定标准 |
|---|---|---|
| 1 | 全新 | 未拆封或仅翻阅，无任何痕迹 |
| 2 | 九成新 | 有轻微翻阅痕迹，无笔记、无破损 |
| 3 | 七成新 | 有明显使用痕迹，少量划线或笔记 |
| 4 | 五成新 | 有较多笔记、折角或轻微破损，不影响阅读 |
| 5 | 有笔记 | 大量笔记或荧光笔标记，正文完整可读 |

存在缺页、水渍、盗版特征的，质检判为不合格，退回收件。

### 4.2 定价与抽成规则

平台核定价 = 原定价 × 品相系数，取整到 0.1 元。品相系数：1 级 0.55，2 级 0.45，3 级 0.35，4 级 0.25，5 级 0.20。卖家期望价高于核定价时以核定价为准；低于核定价时以卖家期望价为准，但不得低于核定价的 70%。

平台抽成比例默认 20%，质检不合格退回的书不产生费用。运费由买家承担，统一 6 元，单笔订单满 59 元免运费。

### 4.3 运费与满减规则

| 规则 | 内容 |
|---|---|
| 基础运费 | 每单 6 元 |
| 免运费门槛 | 商品金额满 59 元免运费 |
| 满减 | 满 100 元减 10 元，满 200 元减 25 元（不与免运费冲突，可叠加） |
| 计算顺序 | 商品金额 → 满减 → 运费 → 应付金额 |

### 4.4 审核与质检规则

寄售审核在 24 小时内完成，驳回须填写原因，驳回后寄售单终止。质检核对三项：ISBN 与申报一致、非盗版、品相不低于申报等级。任一项不通过即判不合格，书退回卖家，运费由卖家承担。

### 4.5 结算与提现规则

订单完成（买家确认收货）后生成结算单，结算金额 = 售价 − 平台抽成。结算单状态为待结算，T+7 后转为已结算（预留售后期）。提现金额不得高于已结算余额，单次提现不低于 10 元，平台不收提现手续费。

### 4.6 退款仲裁规则

买家在订单完成后 7 天内可申请退款。待发货状态可全额退款；已发货需退货退款，退回并质检无异常后退款。平台驳回后买家可申请仲裁，仲裁由管理员一人判定，判定结果不可再次申诉。

## 5 数据需求

### 5.1 数据需求分析与表清单

本节先说明数据从哪里产生、为什么划分为 17 张表、量级有多大、按什么级别保护，再给出表清单。各表字段明细见 5.2 数据字典。

#### 5.1.1 数据来源

表不是凭"看起来需要"设计的，每一张表的产生点都对应一个具体业务动作，并由确定的角色触发。

| 业务动作 | 写入的表 | 触发角色 |
|---|---|---|
| 注册账号 | user_info | 访客 |
| 保存收货地址 | user_address | 买家 |
| 绑定收款账户 | seller_bank_account | 卖家 |
| 提交寄售申请 | consignment、book_image | 卖家 |
| 审核寄售单 | consignment.audit_status、admin_audit_log | 管理员 |
| 质检入库并上架 | consignment、book_info、book_image | 管理员 |
| 加入购物车 | cart_item | 买家 |
| 提交订单 | order_info、order_item | 买家 |
| 支付订单 | payment_record、order_info.pay_status | 买家 |
| 发货并登记运单 | order_logistics | 管理员 |
| 申请退款 | refund_apply | 买家 |
| 发表评价 | review | 买家 |
| 生成结算单 | settlement | 系统 |
| 申请提现 | withdraw_apply | 卖家 |

可以看出，17 张表并非并列关系，而是沿着"寄售—上架—交易—结算"这一条主链依次产生的：主链上的每一步都留下自己的记录，任何一个环节都不复用上一环节的表去承载新事实。这也是后面拆分依据的来源。

#### 5.1.2 划分依据

数量本身没有意义，关键是每条边界都要有理由。本项目按三条原则切分：

**第一，按对象生命周期拆分。** 最典型的是 `consignment`（寄售单）与 `book_info`（图书商品）。一本书从寄到平台到卖出，经历两段互不重叠的生命周期：寄售单记录"这本书怎么来的、审核过没过、质检合不合格、实物现在在哪"，图书商品记录"这件货现在能不能卖、卖多少钱、卖没卖掉"。质检不合格的书会被退回，根本不会变成商品；已上架商品下架后再重新上架，寄售单的状态也不变。若合成一张表，必然出现"质检前商品字段全空、售出后寄售字段全废"的局面，且两条状态机混在一个 status 字段里无法表达。

**第二，按金额归属拆分。** 订单相关拆成四张表，各自回答不同问题：`order_info` 一单一行，存订单级汇总金额；`order_item` 一单多行，存每本书的成交价与卖家 ID，决定钱分给谁；`payment_record` 记录"钱进来"，同一订单可能有多条（支付失败重试、部分退款）；`settlement` 记录"钱出去给卖家"，一件商品一条。若合并，就无法回答"这一单实际收了几次钱、退了几次、每个卖家该拿多少"。

**第三，按"可变更"与"只追加"拆分。** 状态会被反复改写（订单状态、商品销售状态），流水与日志只追加、不修改不删除（支付记录、物流轨迹、审核日志）。两类数据混存，会使审计失去意义——一条可以被更新的"日志"无法作为凭证。

#### 5.1.3 数据量级估算

按课程演示规模与一个学期的实际使用量估算：

| 数据类别 | 涉及表 | 演示数据量 | 预计年增量 |
|---|---|---|---|
| 基础数据 | user_info、book_category | 5、10 | 数百条 |
| 商品数据 | consignment、book_info、book_image | 6、8、12 | 千级（1 本书 3~5 张图） |
| 交易数据 | cart_item、order_info、order_item | 6、7、10 | 万级，增长最快 |
| 流水数据 | payment_record、order_logistics、refund_apply、settlement、withdraw_apply | 各 5~7 | 万级，只增不删 |
| 日志数据 | admin_audit_log | 6 | 万级，只增不删 |

结论：单表数据量控制在 1 万条以内（与 6.1 性能需求一致），因此不需要分库分表，也不需要引入除 Redis 缓存以外的中间件。索引只按高频查询条件建立——`book_info` 上建了 8 个二级索引，是因为它同时承载首页推荐、分类筛选、关键词搜索、价格排序四类查询；低频字段不建索引，避免写放大。

#### 5.1.4 数据分类与保护级别

| 级别 | 数据内容 | 处理方式 |
|---|---|---|
| 公开 | 图书信息、图书分类、评价 | 无需登录即可读取 |
| 内部 | 订单、物流、结算、提现 | 仅数据归属人本人与管理员可见，按 6.2 做归属校验 |
| 敏感 | 密码、身份证号、银行账号 | 密码单向哈希不可逆；身份证号与银行账号 AES 加密存储、展示脱敏、接口不返回明文 |
| 审计 | 审核日志、资金流水、物流轨迹 | 只增不改不删，写入时记录操作人、IP、操作时间 |

敏感数据的加密方案与字段宽度要求见 5.2 开头的「加密存储字段的统一约定」。

#### 5.1.5 可删除性

按数据性质区分，不做一刀切：

- **业务主数据**（用户、地址、收款账户、分类、寄售单、商品、图片、订单）：允许逻辑删除，用 `is_deleted` 标记。理由是人会注销、地址会作废，物理删除会破坏历史订单的可追溯性，因此只做标记。
- **流水、凭证、日志**（购物车、订单明细、物流、支付、退款、评价、结算、提现、审核日志）：不设删除标记。这类记录一经生成即为事实，只能通过状态字段流转，例如退款单从待审核走到已完成，而不是"删掉重来"。资金与物流轨迹一旦出现缺口，对账就做不成；可被删除的审计日志等于没有审计。

#### 5.1.6 一致性约束

以下约束是后续接口实现的硬性要求，不是可有可无的建议：

1. **金额与状态强一致。** 金额字段、`book_info.sale_status`、`order_info` 的两个状态字段，写入必须在同一事务内完成；一切金额由服务端计算，不接受前端传入的价格。
2. **同一本书的并发下单必须用条件更新抢占。** 正确做法是执行 `UPDATE book_info SET sale_status = 2 WHERE id = ? AND sale_status = 1`，以影响行数判断是否抢到；影响行数为 0 即说明已被他人抢先，转提示"该书刚被下单"。禁止"先查询状态、再修改状态"的写法——两个请求同时查到"在售"时，同一本书会被卖出两次。
3. **支付与退款回调必须幂等。** 按业务单号去重，重复回调不得重复记账、重复改状态。
4. **允许最终一致的范围。** 首页热门图书缓存、分类商品计数等派生数据，与主库存在秒级延迟可以接受，不需要强一致。
5. **关联完整性由应用层保证，不使用数据库外键。** 建表脚本未定义任何 `FOREIGN KEY`，原因有三：逻辑删除与外键级联删除的语义冲突（外键管不住 `is_deleted` 的软删）；演示数据导入有严格顺序依赖，加外键会显著提高新环境初始化失败的几率；高并发写入时外键检查额外占用锁。代价是 Service 层必须先校验关联对象存在再写入，这一点在各模块实现时统一遵守。

#### 5.1.7 表清单

系统共 17 张表，分四组：用户与账户（3 张）、图书与寄售（4 张）、交易（7 张）、平台运营（3 张）。

| 序号 | 表名 | 中文名 | 所属分组 | 主要使用模块 |
|---|---|---|---|---|
| 1 | user_info | 用户表 | 用户与账户 | 公共 |
| 2 | user_address | 收货地址表 | 用户与账户 | 买家购物 |
| 3 | seller_bank_account | 卖家收款账户表 | 用户与账户 | 卖家寄售 |
| 4 | book_category | 图书分类表 | 图书与寄售 | 买家购物、管理员 |
| 5 | consignment | 寄售单表 | 图书与寄售 | 卖家寄售、管理员 |
| 6 | book_info | 图书商品表 | 图书与寄售 | 买家购物、管理员 |
| 7 | book_image | 图书图片表 | 图书与寄售 | 卖家寄售、买家购物 |
| 8 | cart_item | 购物车表 | 交易 | 买家购物 |
| 9 | order_info | 订单主表 | 交易 | 订单售后 |
| 10 | order_item | 订单明细表 | 交易 | 订单售后 |
| 11 | order_logistics | 物流信息表 | 交易 | 订单售后 |
| 12 | payment_record | 支付记录表 | 交易 | 订单售后 |
| 13 | refund_apply | 退款申请表 | 交易 | 订单售后、管理员 |
| 14 | review | 评价表 | 交易 | 订单售后、买家购物 |
| 15 | settlement | 结算单表 | 平台运营 | 卖家寄售、管理员 |
| 16 | withdraw_apply | 提现申请表 | 平台运营 | 卖家寄售、管理员 |
| 17 | admin_audit_log | 审核操作日志表 | 平台运营 | 管理员 |

通用约定：所有表主键为 id，BIGINT 自增；金额字段统一 DECIMAL(10,2)；状态字段统一 TINYINT 并以数字枚举存储；表名与字段名统一小写下划线。

通用字段按表性质区分，不搞一刀切：业务主数据表（用户、收货地址、卖家收款账户、图书分类、寄售单、图书商品、图书图片、订单）均设 is_deleted 与 create_time，并原则上设 update_time；明细、流水、凭证、日志类表（购物车、订单明细、物流、支付记录、退款申请、评价、结算单、提现申请、审核操作日志）不设 is_deleted——这类记录一经生成即不允许删除，只能通过状态字段流转，以保证资金流水与物流轨迹可完整追溯、不出现空洞。update_time 只在记录生成后仍需修改时才设：图书图片、订单明细、评价、审核操作日志生成即终态，故不设该字段。各表实际字段一律以 5.2 数据字典为准。

### 5.2 数据字典

> **加密存储字段的统一约定**
>
> 本项目中 `user_info.id_card_no`（身份证号）与 `seller_bank_account.account_no`（收款账号）属于个人敏感信息，按 6.2 安全需求以 AES-256/GCM 加密后写入数据库，库中保存的不是明文。之所以必须加密，是因为这两类信息一旦泄露即可被用于身份冒用与资金盗取，且无法像密码那样通过重置来止损。
>
> 加密带来的直接后果是**字段宽度必须按密文长度设计，不能按明文长度估算**。每条密文在明文前附加 12 字节随机初始向量、尾部附加 16 字节完整性校验标签，再经 Base64 编码，长度约为明文的 1.9 倍并向上取整。因此 18 位身份证号加密后为 69 个字符，19 位银行卡号加密后同样约为 69 个字符。若按明文的 18 位去定 `VARCHAR(20)` 之类的宽度，写入时会直接报数据截断错误。
>
> 初始向量的作用是不让两条相同的明文产生相同的密文，否则仅凭密文比对就能推断出"这两个用户身份证号相同"；完整性校验标签的作用是密文被改动一个字符即解密失败，而不是安静地解出一段乱码。解密由数据层在读取时自动完成，上层的业务逻辑与接口交互始终按明文处理，不需要也不应该自行加解密。
>
> 另需注意：加密字段不可作为查询条件。同一明文每次加密结果不同，用原值去比对密文永远匹配不上；需要按身份证号或账号检索时，应先通过其它字段定位记录。

#### 5.2.1 user_info 用户表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| username | VARCHAR(50) | 是 | 无 | 登录名，唯一索引 |
| password | VARCHAR(100) | 是 | 无 | BCrypt 加密后的密码 |
| nickname | VARCHAR(50) | 否 | NULL | 昵称 |
| avatar_url | VARCHAR(255) | 否 | NULL | 头像地址 |
| phone | VARCHAR(20) | 是 | 无 | 手机号，唯一索引 |
| email | VARCHAR(100) | 否 | NULL | 邮箱 |
| gender | TINYINT | 否 | 0 | 0 未知 1 男 2 女 |
| role | TINYINT | 是 | 1 | 1 买家 2 卖家 3 管理员 |
| real_name | VARCHAR(50) | 否 | NULL | 真实姓名，用于寄售实名 |
| id_card_no | VARCHAR(128) | 否 | NULL | 身份证号，AES 密文存储（18 位明文加密后约 69 字符，宽度按密文确定，见本节加密字段约定） |
| school | VARCHAR(100) | 否 | NULL | 所在学校 |
| status | TINYINT | 是 | 1 | 1 正常 0 禁用 2 待审核 |
| last_login_time | DATETIME | 否 | NULL | 最后登录时间 |
| last_login_ip | VARCHAR(50) | 否 | NULL | 最后登录 IP |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 0 未删 1 已删（软删除） |

#### 5.2.2 user_address 收货地址表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| user_id | BIGINT | 是 | 无 | 所属用户，普通索引 |
| receiver_name | VARCHAR(50) | 是 | 无 | 收货人姓名 |
| receiver_phone | VARCHAR(20) | 是 | 无 | 收货人电话 |
| province | VARCHAR(50) | 是 | 无 | 省 |
| city | VARCHAR(50) | 是 | 无 | 市 |
| district | VARCHAR(50) | 是 | 无 | 区 / 县 |
| detail_address | VARCHAR(200) | 是 | 无 | 详细地址 |
| postal_code | VARCHAR(10) | 否 | NULL | 邮政编码 |
| tag | VARCHAR(20) | 否 | NULL | 标签，如"宿舍""家" |
| is_default | TINYINT | 是 | 0 | 1 默认地址 0 非默认 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.3 seller_bank_account 卖家收款账户表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| user_id | BIGINT | 是 | 无 | 所属卖家，普通索引 |
| account_type | TINYINT | 是 | 1 | 1 银行卡 2 支付宝 3 微信 |
| account_name | VARCHAR(50) | 是 | 无 | 开户人姓名，须与实名一致 |
| account_no | VARCHAR(100) | 是 | 无 | 账号，AES 密文存储（19 位银行卡号加密后约 69 字符，支持支付宝/微信账号，见本节加密字段约定） |
| bank_name | VARCHAR(50) | 否 | NULL | 开户银行 |
| branch_name | VARCHAR(100) | 否 | NULL | 开户支行 |
| is_default | TINYINT | 是 | 0 | 1 默认收款账户 |
| verify_status | TINYINT | 是 | 0 | 0 未认证 1 已认证 2 认证失败 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.4 book_category 图书分类表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | INT | 是 | 自增 | 主键 |
| parent_id | INT | 是 | 0 | 父分类，0 表示一级分类 |
| name | VARCHAR(50) | 是 | 无 | 分类名称 |
| level | TINYINT | 是 | 1 | 层级，1 或 2 |
| sort | INT | 是 | 0 | 排序值，越小越靠前 |
| icon_url | VARCHAR(255) | 否 | NULL | 分类图标 |
| status | TINYINT | 是 | 1 | 1 显示 0 隐藏 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.5 consignment 寄售单表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| consignment_no | VARCHAR(32) | 是 | 无 | 寄售单号，唯一索引，格式 CS+日期+序号 |
| seller_id | BIGINT | 是 | 无 | 卖家用户 ID，普通索引 |
| isbn | VARCHAR(20) | 否 | NULL | 书籍 ISBN，扫码或手填 |
| book_title | VARCHAR(200) | 是 | 无 | 书名，识别失败时卖家手填 |
| author | VARCHAR(100) | 否 | NULL | 作者 |
| publisher | VARCHAR(100) | 否 | NULL | 出版社 |
| original_price | DECIMAL(10,2) | 否 | NULL | 原定价 |
| condition_level | TINYINT | 是 | 3 | 卖家自评品相，1-5，见 4.1 |
| quantity | INT | 是 | 1 | 寄售数量 |
| expected_price | DECIMAL(10,2) | 是 | 无 | 卖家期望售价 |
| defect_desc | VARCHAR(500) | 否 | NULL | 瑕疵说明 |
| ship_type | TINYINT | 是 | 2 | 1 上门取件 2 快递寄送 3 到店交付 |
| tracking_no | VARCHAR(50) | 否 | NULL | 卖家寄出快递单号 |
| status | TINYINT | 是 | 0 | 业务总状态，见 5.3 |
| audit_status | TINYINT | 是 | 0 | 0 待审核 1 通过 2 驳回 |
| audit_admin_id | BIGINT | 否 | NULL | 审核人 |
| audit_time | DATETIME | 否 | NULL | 审核时间 |
| reject_reason | VARCHAR(255) | 否 | NULL | 驳回原因 |
| quality_status | TINYINT | 是 | 0 | 0 未质检 1 合格 2 不合格 |
| quality_admin_id | BIGINT | 否 | NULL | 质检人 |
| quality_time | DATETIME | 否 | NULL | 质检时间 |
| quality_remark | VARCHAR(500) | 否 | NULL | 质检说明，记录瑕疵 |
| storage_status | TINYINT | 是 | 0 | 0 未入库 1 已入库 2 已出库 |
| storage_location | VARCHAR(50) | 否 | NULL | 货架位，如 A-03-12 |
| storage_time | DATETIME | 否 | NULL | 入库时间 |
| settle_price | DECIMAL(10,2) | 否 | NULL | 平台核定售价 |
| commission_rate | DECIMAL(5,2) | 否 | 20.00 | 抽成比例，百分数 |
| book_id | BIGINT | 否 | NULL | 上架后生成的商品 ID |
| arrive_time | DATETIME | 否 | NULL | 平台收货时间 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.6 book_info 图书商品表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| consignment_id | BIGINT | 否 | NULL | 来源寄售单，普通索引 |
| isbn | VARCHAR(20) | 否 | NULL | ISBN，普通索引 |
| title | VARCHAR(200) | 是 | 无 | 书名，参与全文检索 |
| subtitle | VARCHAR(200) | 否 | NULL | 副标题 |
| author | VARCHAR(100) | 否 | NULL | 作者 |
| translator | VARCHAR(100) | 否 | NULL | 译者 |
| publisher | VARCHAR(100) | 否 | NULL | 出版社 |
| publish_date | DATE | 否 | NULL | 出版日期 |
| edition | VARCHAR(30) | 否 | NULL | 版次，如"第 3 版" |
| category_id | INT | 是 | 无 | 分类 ID，普通索引 |
| original_price | DECIMAL(10,2) | 否 | NULL | 原定价 |
| sale_price | DECIMAL(10,2) | 是 | 无 | 平台售价 |
| condition_level | TINYINT | 是 | 3 | 品相 1-5 |
| stock | INT | 是 | 1 | 可售库存 |
| sold_count | INT | 是 | 0 | 已售数量 |
| cover_url | VARCHAR(255) | 否 | NULL | 封面图 |
| description | TEXT | 否 | NULL | 内容简介 |
| defect_desc | VARCHAR(500) | 否 | NULL | 瑕疵说明 |
| tags | VARCHAR(255) | 否 | NULL | 标签，逗号分隔 |
| seller_id | BIGINT | 是 | 无 | 寄售人 |
| audit_status | TINYINT | 是 | 1 | 0 待审 1 通过 2 驳回 |
| sale_status | TINYINT | 是 | 1 | 0 下架 1 在售 2 已锁定 3 已售 |
| reject_reason | VARCHAR(255) | 否 | NULL | 驳回原因 |
| view_count | INT | 是 | 0 | 浏览量 |
| is_hot | TINYINT | 是 | 0 | 1 热门，进入 Redis 缓存 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.7 book_image 图书图片表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| book_id | BIGINT | 是 | 无 | 所属商品，普通索引 |
| image_url | VARCHAR(255) | 是 | 无 | 图片地址 |
| image_type | TINYINT | 是 | 2 | 1 封面 2 实物图 |
| sort | INT | 是 | 0 | 排序值 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.8 cart_item 购物车表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| user_id | BIGINT | 是 | 无 | 用户 ID，与 book_id 建联合唯一索引 |
| book_id | BIGINT | 是 | 无 | 商品 ID |
| quantity | INT | 是 | 1 | 数量 |
| checked | TINYINT | 是 | 1 | 1 勾选 0 未勾选 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |

#### 5.2.9 order_info 订单主表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| order_no | VARCHAR(32) | 是 | 无 | 订单号，唯一索引 |
| buyer_id | BIGINT | 是 | 无 | 买家 ID，普通索引 |
| total_amount | DECIMAL(10,2) | 是 | 0.00 | 商品金额 |
| freight_amount | DECIMAL(10,2) | 是 | 0.00 | 运费 |
| discount_amount | DECIMAL(10,2) | 是 | 0.00 | 满减金额 |
| pay_amount | DECIMAL(10,2) | 是 | 0.00 | 应付金额 = 商品金额 − 满减 + 运费 |
| pay_type | TINYINT | 否 | NULL | 1 微信 2 支付宝 |
| pay_status | TINYINT | 是 | 0 | 0 未支付 1 已支付 2 已退款 |
| order_status | TINYINT | 是 | 0 | 订单状态，见 5.3 |
| receiver_name | VARCHAR(50) | 是 | 无 | 收货人姓名（下单快照） |
| receiver_phone | VARCHAR(20) | 是 | 无 | 收货人电话（快照） |
| receiver_address | VARCHAR(300) | 是 | 无 | 完整地址（快照） |
| logistics_id | BIGINT | 否 | NULL | 物流记录 ID |
| remark | VARCHAR(255) | 否 | NULL | 买家备注 |
| cancel_reason | VARCHAR(255) | 否 | NULL | 取消原因 |
| pay_time | DATETIME | 否 | NULL | 支付时间 |
| ship_time | DATETIME | 否 | NULL | 发货时间 |
| finish_time | DATETIME | 否 | NULL | 完成时间 |
| close_time | DATETIME | 否 | NULL | 关闭时间 |
| create_time | DATETIME | 是 | 当前时间 | 下单时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |
| is_deleted | TINYINT | 是 | 0 | 软删除标记 |

#### 5.2.10 order_item 订单明细表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| order_id | BIGINT | 是 | 无 | 订单 ID，普通索引 |
| book_id | BIGINT | 是 | 无 | 商品 ID |
| consignment_id | BIGINT | 否 | NULL | 关联寄售单，用于生成结算 |
| seller_id | BIGINT | 否 | NULL | 卖家 ID，用于结算归属 |
| book_title | VARCHAR(200) | 是 | 无 | 书名（下单快照） |
| book_isbn | VARCHAR(20) | 否 | NULL | ISBN（快照） |
| cover_url | VARCHAR(255) | 否 | NULL | 封面（快照） |
| condition_level | TINYINT | 否 | NULL | 品相（快照） |
| sale_price | DECIMAL(10,2) | 是 | 无 | 成交单价 |
| quantity | INT | 是 | 1 | 数量 |
| total_amount | DECIMAL(10,2) | 是 | 无 | 本行小计 |
| is_reviewed | TINYINT | 是 | 0 | 1 已评价 0 未评价 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |

#### 5.2.11 order_logistics 物流信息表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| order_id | BIGINT | 是 | 无 | 订单 ID，普通索引 |
| express_company | VARCHAR(50) | 是 | 无 | 快递公司 |
| tracking_no | VARCHAR(50) | 是 | 无 | 快递单号，唯一索引 |
| receiver_name | VARCHAR(50) | 是 | 无 | 收货人（快照） |
| receiver_phone | VARCHAR(20) | 是 | 无 | 收货电话（快照） |
| receiver_address | VARCHAR(300) | 是 | 无 | 收货地址（快照） |
| logistics_status | TINYINT | 是 | 0 | 0 待揽收 1 运输中 2 派送中 3 已签收 4 异常 |
| trace_detail | TEXT | 否 | NULL | 物流轨迹，JSON 数组 |
| ship_time | DATETIME | 否 | NULL | 发货时间 |
| receive_time | DATETIME | 否 | NULL | 签收时间 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |

#### 5.2.12 payment_record 支付记录表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| order_id | BIGINT | 是 | 无 | 订单 ID，普通索引 |
| order_no | VARCHAR(32) | 是 | 无 | 订单号，冗余便于对账 |
| pay_no | VARCHAR(64) | 是 | 无 | 平台支付流水号，唯一索引 |
| pay_type | TINYINT | 是 | 1 | 1 微信 2 支付宝 3 余额 |
| pay_amount | DECIMAL(10,2) | 是 | 无 | 支付金额 |
| pay_status | TINYINT | 是 | 0 | 0 待支付 1 成功 2 失败 3 已退款 |
| trade_no | VARCHAR(64) | 否 | NULL | 第三方交易号 |
| refund_amount | DECIMAL(10,2) | 是 | 0.00 | 已退款金额 |
| pay_time | DATETIME | 否 | NULL | 支付成功时间 |
| callback_time | DATETIME | 否 | NULL | 回调到达时间 |
| remark | VARCHAR(255) | 否 | NULL | 备注 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |

#### 5.2.13 refund_apply 退款申请表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| refund_no | VARCHAR(32) | 是 | 无 | 退款单号，唯一索引 |
| order_id | BIGINT | 是 | 无 | 订单 ID，普通索引 |
| order_item_id | BIGINT | 是 | 无 | 订单明细 ID，按行退款 |
| apply_user_id | BIGINT | 是 | 无 | 申请人，普通索引 |
| refund_type | TINYINT | 是 | 1 | 1 仅退款 2 退货退款 |
| reason_code | VARCHAR(20) | 是 | 无 | 原因码：QUALITY 品相不符 / DAMAGE 破损 / WRONG 发错 / OTHER 其他 |
| refund_desc | VARCHAR(500) | 否 | NULL | 问题描述 |
| image_urls | VARCHAR(1000) | 否 | NULL | 凭证图片，逗号分隔 |
| refund_amount | DECIMAL(10,2) | 是 | 无 | 申请退款金额 |
| apply_status | TINYINT | 是 | 0 | 申请状态，见 5.3 |
| audit_admin_id | BIGINT | 否 | NULL | 处理人 |
| audit_time | DATETIME | 否 | NULL | 处理时间 |
| audit_remark | VARCHAR(500) | 否 | NULL | 处理意见 |
| is_arbitration | TINYINT | 是 | 0 | 1 已进入仲裁 |
| return_tracking_no | VARCHAR(50) | 否 | NULL | 退货快递单号 |
| receive_time | DATETIME | 否 | NULL | 平台收到退货时间 |
| refund_time | DATETIME | 否 | NULL | 实际退款时间 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |

#### 5.2.14 review 评价表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| order_id | BIGINT | 是 | 无 | 订单 ID |
| order_item_id | BIGINT | 是 | 无 | 订单明细 ID，唯一索引，一单一行一评价 |
| book_id | BIGINT | 是 | 无 | 商品 ID，普通索引 |
| user_id | BIGINT | 是 | 无 | 评价人 |
| rating | TINYINT | 是 | 5 | 评分 1-5 星 |
| content | VARCHAR(1000) | 否 | NULL | 评价内容 |
| image_urls | VARCHAR(1000) | 否 | NULL | 评价图片 |
| is_anonymous | TINYINT | 是 | 0 | 1 匿名 |
| reply_content | VARCHAR(500) | 否 | NULL | 平台回复 |
| reply_time | DATETIME | 否 | NULL | 回复时间 |
| status | TINYINT | 是 | 1 | 1 显示 0 隐藏 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |

#### 5.2.15 settlement 结算单表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| settlement_no | VARCHAR(32) | 是 | 无 | 结算单号，唯一索引 |
| seller_id | BIGINT | 是 | 无 | 卖家 ID，普通索引 |
| consignment_id | BIGINT | 是 | 无 | 寄售单 ID |
| order_id | BIGINT | 是 | 无 | 订单 ID |
| order_item_id | BIGINT | 是 | 无 | 订单明细 ID，唯一索引，一行一结 |
| sale_price | DECIMAL(10,2) | 是 | 无 | 成交价 |
| commission_rate | DECIMAL(5,2) | 是 | 20.00 | 抽成比例 |
| commission_amount | DECIMAL(10,2) | 是 | 无 | 平台抽成金额 |
| settle_amount | DECIMAL(10,2) | 是 | 无 | 应付卖家金额 |
| settle_status | TINYINT | 是 | 0 | 0 待结算 1 已结算 2 已提现 |
| settle_time | DATETIME | 否 | NULL | 转已结算时间 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |

#### 5.2.16 withdraw_apply 提现申请表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| withdraw_no | VARCHAR(32) | 是 | 无 | 提现单号，唯一索引 |
| seller_id | BIGINT | 是 | 无 | 卖家 ID，普通索引 |
| bank_account_id | BIGINT | 是 | 无 | 收款账户 ID |
| amount | DECIMAL(10,2) | 是 | 无 | 申请提现金额 |
| fee | DECIMAL(10,2) | 是 | 0.00 | 手续费 |
| actual_amount | DECIMAL(10,2) | 是 | 无 | 实际到账金额 |
| status | TINYINT | 是 | 0 | 0 待审核 1 审核通过 2 已打款 3 驳回 4 已取消 |
| audit_admin_id | BIGINT | 否 | NULL | 审核人 |
| audit_time | DATETIME | 否 | NULL | 审核时间 |
| audit_remark | VARCHAR(500) | 否 | NULL | 审核意见 |
| pay_voucher | VARCHAR(255) | 否 | NULL | 打款凭证图片 |
| finish_time | DATETIME | 否 | NULL | 打款完成时间 |
| create_time | DATETIME | 是 | 当前时间 | 创建时间 |
| update_time | DATETIME | 是 | 当前时间 | 更新时间 |

#### 5.2.17 admin_audit_log 审核操作日志表

| 字段名 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| id | BIGINT | 是 | 自增 | 主键 |
| admin_id | BIGINT | 是 | 无 | 操作人 ID，普通索引 |
| admin_name | VARCHAR(50) | 是 | 无 | 操作人姓名，冗余便于追溯 |
| biz_type | TINYINT | 是 | 无 | 1 寄售审核 2 质检 3 售后仲裁 4 提现审核 5 用户管理 6 商品管理 |
| biz_id | BIGINT | 是 | 无 | 业务主键 |
| biz_no | VARCHAR(32) | 否 | NULL | 业务单号 |
| action | VARCHAR(50) | 是 | 无 | 操作动作，如"审核通过""驳回" |
| before_status | TINYINT | 否 | NULL | 变更前状态值 |
| after_status | TINYINT | 否 | NULL | 变更后状态值 |
| remark | VARCHAR(500) | 否 | NULL | 操作说明 |
| ip | VARCHAR(50) | 否 | NULL | 操作 IP |
| create_time | DATETIME | 是 | 当前时间 | 操作时间 |

### 5.3 状态枚举字典

| 枚举组 | 字段 | 取值与含义 |
|---|---|---|
| 寄售单状态 | consignment.status | 0 待审核、1 待寄送、2 运输中、3 待质检、4 已入库待售、5 已上架、6 已售出待结算、7 已结算、8 拒收退回、9 已取消 |
| 寄售审核状态 | consignment.audit_status | 0 待审核、1 通过、2 驳回 |
| 质检状态 | consignment.quality_status | 0 未质检、1 合格、2 不合格 |
| 入库状态 | consignment.storage_status | 0 未入库、1 已入库、2 已出库 |
| 商品销售状态 | book_info.sale_status | 0 下架、1 在售、2 已锁定、3 已售 |
| 订单状态 | order_info.order_status | 0 待付款、1 待发货、2 待收货、3 已完成、4 已取消、5 退款中、6 已退款 |
| 支付状态 | order_info.pay_status | 0 未支付、1 已支付、2 已退款 |
| 物流状态 | order_logistics.logistics_status | 0 待揽收、1 运输中、2 派送中、3 已签收、4 异常 |
| 退款状态 | refund_apply.apply_status | 0 待审核、1 已同意、2 已驳回、3 退货中、4 退款中、5 已完成、6 已关闭 |
| 结算状态 | settlement.settle_status | 0 待结算、1 已结算、2 已提现 |
| 提现状态 | withdraw_apply.status | 0 待审核、1 审核通过、2 已打款、3 驳回、4 已取消 |

## 6 非功能需求

### 6.1 性能需求

首页首次加载不超过 2 秒；搜索接口响应不超过 500 毫秒；单表数据量按 1 万条设计；热门图书查询走 Redis 缓存，命中率不低于 80%；支持 50 个用户并发浏览与下单不出现超时。

### 6.2 安全需求

密码使用 BCrypt 加密存储，禁止明文与可逆加密；所有 SQL 使用参数化查询，禁止字符串拼接；对用户输入做 XSS 过滤；接口统一 JWT 鉴权，按角色做越权校验（买家不能调用管理接口，卖家不能操作他人寄售单）；身份证号与银行账号加密存储；敏感操作写审计日志。

### 6.3 可用性需求

核心页面在移动端 375px 宽度下布局不错位；主要操作提供成功 / 失败提示；异常时给出可读的错误信息而非堆栈；数据库脚本可重复执行且带演示数据，保证新环境开箱可用。

### 6.4 可维护性需求

后端按 controller / service / mapper / entity / dto / vo 分层，不允许跨层调用；统一返回体与统一异常处理；核心方法写注释；接口提供在线文档；配置与代码分离，数据库连接、Redis 地址等写在配置文件中。

## 7 待确认事项

以下事项为本次编写的建议取值，需组内确认后固化到设计中。

| 编号 | 事项 | 当前取值 | 影响范围 |
|---|---|---|---|
| Q-01 | 品相系数与抽成比例 | 见 4.1、4.2 | 定价、结算、管理员定价页 |
| Q-02 | 运费与满减档位 | 6 元 / 满 59 免邮 / 满 100 减 10 | 结算页、订单金额字段 |
| Q-03 | 结算周期 | 确认收货后 T+7 | 结算单、提现 |
| Q-04 | 退款时限 | 订单完成后 7 天内 | 退款申请校验 |
| Q-05 | 寄售数量是否允许多本同书 | 允许，quantity 字段已保留 | 寄售单、库存 |
| Q-06 | 是否需要收藏功能 | 暂列 P2，可不实现 | 用户中心 |
| Q-07 | 支付是否接真实第三方 | 建议做模拟支付 + 状态回调 | 支付记录表、订单状态 |
| Q-08 | Redis 是否部署 | 建议部署，仅用于热门图书缓存 | 首页、环境搭建 |
| Q-09 | 说明书章节编号 | 本文按 1-7 章编排，需与模板核对 | 文档统稿 |
