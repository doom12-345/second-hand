-- =============================================================
-- 二手书寄售平台 数据库初始化脚本
-- 版本：V1.0        编写：胡欣怡        日期：2026-12-06
-- 对应文档：《二手书寄售平台需求规格说明书》5.2 数据字典
-- 内容：建库 + 17 张表 + 索引 + 演示数据
--
-- 使用方式（任选其一）
--   命令行：mysql -u root -p < init.sql
--   图形工具：Navicat / DBeaver 打开本文件，全选执行
--
-- 重要说明
--   1. 本脚本可重复执行（幂等）。重复执行会 DROP 并重建全部表，
--      原有数据会被清空，只用于开发和演示环境。
--   2. 表之间只建索引、不建物理外键。原因：5 人并行开发，
--      物理外键会让插入顺序、删改顺序变严格，联调期容易互相阻塞。
--      逻辑关联写在每张表末尾的注释里，答辩时可说明为
--      "应用层保证引用完整性"。
--   3. 金额统一 DECIMAL(10,2)，禁止 float/double。
--   4. 状态字段统一 TINYINT，取值见文档 5.3 状态枚举字典。
-- =============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `book_resale`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE `book_resale`;

-- -------------------------------------------------------------
-- 1. user_info 用户表
-- 角色：1 买家 2 卖家 3 管理员
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `user_info`;
CREATE TABLE `user_info`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`        VARCHAR(50)  NOT NULL COMMENT '登录名',
    `password`        VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    `nickname`        VARCHAR(50)           DEFAULT NULL COMMENT '昵称',
    `avatar_url`      VARCHAR(255)          DEFAULT NULL COMMENT '头像地址',
    `phone`           VARCHAR(20)  NOT NULL COMMENT '手机号',
    `email`           VARCHAR(100)          DEFAULT NULL COMMENT '邮箱',
    `gender`          TINYINT      NOT NULL DEFAULT 0 COMMENT '0 未知 1 男 2 女',
    `role`            TINYINT      NOT NULL DEFAULT 1 COMMENT '1 买家 2 卖家 3 管理员',
    `real_name`       VARCHAR(50)           DEFAULT NULL COMMENT '真实姓名，用于寄售实名',
    `id_card_no`      VARCHAR(128)          DEFAULT NULL COMMENT '身份证号，AES 加密存储（18 位明文加密后约 69 字符，故不能是 64）',
    `school`          VARCHAR(100)          DEFAULT NULL COMMENT '所在学校',
    `status`          TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常 0 禁用 2 待审核',
    `last_login_time` DATETIME              DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip`   VARCHAR(50)           DEFAULT NULL COMMENT '最后登录 IP',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0 未删 1 已删',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_role_status` (`role`, `status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- -------------------------------------------------------------
-- 2. user_address 收货地址表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`         BIGINT       NOT NULL COMMENT '所属用户',
    `receiver_name`   VARCHAR(50)  NOT NULL COMMENT '收货人姓名',
    `receiver_phone`  VARCHAR(20)  NOT NULL COMMENT '收货人电话',
    `province`        VARCHAR(50)  NOT NULL COMMENT '省',
    `city`            VARCHAR(50)  NOT NULL COMMENT '市',
    `district`        VARCHAR(50)  NOT NULL COMMENT '区/县',
    `detail_address`  VARCHAR(200) NOT NULL COMMENT '详细地址',
    `postal_code`     VARCHAR(10)           DEFAULT NULL COMMENT '邮政编码',
    `tag`             VARCHAR(20)           DEFAULT NULL COMMENT '标签，如 宿舍/家',
    `is_default`      TINYINT      NOT NULL DEFAULT 0 COMMENT '1 默认地址 0 非默认',
    `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='收货地址表；user_id -> user_info.id';

-- -------------------------------------------------------------
-- 3. seller_bank_account 卖家收款账户表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `seller_bank_account`;
CREATE TABLE `seller_bank_account`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`       BIGINT       NOT NULL COMMENT '所属卖家',
    `account_type`  TINYINT      NOT NULL DEFAULT 1 COMMENT '1 银行卡 2 支付宝 3 微信',
    `account_name`  VARCHAR(50)  NOT NULL COMMENT '开户人姓名，须与实名一致',
    `account_no`    VARCHAR(100) NOT NULL COMMENT '账号，加密存储',
    `bank_name`     VARCHAR(50)           DEFAULT NULL COMMENT '开户银行',
    `branch_name`   VARCHAR(100)          DEFAULT NULL COMMENT '开户支行',
    `is_default`    TINYINT      NOT NULL DEFAULT 0 COMMENT '1 默认收款账户',
    `verify_status` TINYINT      NOT NULL DEFAULT 0 COMMENT '0 未认证 1 已认证 2 认证失败',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`    TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='卖家收款账户表；user_id -> user_info.id';

-- -------------------------------------------------------------
-- 4. book_category 图书分类表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `book_category`;
CREATE TABLE `book_category`
(
    `id`          INT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`   INT         NOT NULL DEFAULT 0 COMMENT '父分类，0 表示一级分类',
    `name`        VARCHAR(50) NOT NULL COMMENT '分类名称',
    `level`       TINYINT     NOT NULL DEFAULT 1 COMMENT '层级，1 或 2',
    `sort`        INT         NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    `icon_url`    VARCHAR(255)         DEFAULT NULL COMMENT '分类图标',
    `status`      TINYINT     NOT NULL DEFAULT 1 COMMENT '1 显示 0 隐藏',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT     NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='图书分类表；parent_id -> book_category.id';

-- -------------------------------------------------------------
-- 5. consignment 寄售单表（本项目核心表）
-- 业务总状态 status：0待审核 1待寄送 2运输中 3待质检 4已入库待售
--                    5已上架 6已售出待结算 7已结算 8拒收退回 9已取消
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `consignment`;
CREATE TABLE `consignment`
(
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `consignment_no`   VARCHAR(32)   NOT NULL COMMENT '寄售单号，格式 CS+日期+序号',
    `seller_id`        BIGINT        NOT NULL COMMENT '卖家用户 ID',
    `isbn`             VARCHAR(20)            DEFAULT NULL COMMENT '书籍 ISBN，扫码或手填',
    `book_title`       VARCHAR(200)  NOT NULL COMMENT '书名',
    `author`           VARCHAR(100)           DEFAULT NULL COMMENT '作者',
    `publisher`        VARCHAR(100)           DEFAULT NULL COMMENT '出版社',
    `original_price`   DECIMAL(10, 2)         DEFAULT NULL COMMENT '原定价',
    `condition_level`  TINYINT       NOT NULL DEFAULT 3 COMMENT '卖家自评品相 1-5',
    `quantity`         INT           NOT NULL DEFAULT 1 COMMENT '寄售数量',
    `expected_price`   DECIMAL(10, 2) NOT NULL COMMENT '卖家期望售价',
    `defect_desc`      VARCHAR(500)           DEFAULT NULL COMMENT '瑕疵说明',
    `ship_type`        TINYINT       NOT NULL DEFAULT 2 COMMENT '1 上门取件 2 快递寄送 3 到店交付',
    `tracking_no`      VARCHAR(50)            DEFAULT NULL COMMENT '卖家寄出快递单号',
    `status`           TINYINT       NOT NULL DEFAULT 0 COMMENT '业务总状态 0-9，见 5.3',
    `audit_status`     TINYINT       NOT NULL DEFAULT 0 COMMENT '0 待审核 1 通过 2 驳回',
    `audit_admin_id`   BIGINT                 DEFAULT NULL COMMENT '审核人',
    `audit_time`       DATETIME               DEFAULT NULL COMMENT '审核时间',
    `reject_reason`    VARCHAR(255)           DEFAULT NULL COMMENT '驳回原因',
    `quality_status`   TINYINT       NOT NULL DEFAULT 0 COMMENT '0 未质检 1 合格 2 不合格',
    `quality_admin_id` BIGINT                 DEFAULT NULL COMMENT '质检人',
    `quality_time`     DATETIME               DEFAULT NULL COMMENT '质检时间',
    `quality_remark`   VARCHAR(500)           DEFAULT NULL COMMENT '质检说明，记录瑕疵',
    `storage_status`   TINYINT       NOT NULL DEFAULT 0 COMMENT '0 未入库 1 已入库 2 已出库',
    `storage_location` VARCHAR(50)            DEFAULT NULL COMMENT '货架位，如 A-03-12',
    `storage_time`     DATETIME               DEFAULT NULL COMMENT '入库时间',
    `settle_price`     DECIMAL(10, 2)         DEFAULT NULL COMMENT '平台核定售价',
    `commission_rate`  DECIMAL(5, 2)          DEFAULT 20.00 COMMENT '抽成比例，百分数',
    `book_id`          BIGINT                 DEFAULT NULL COMMENT '上架后生成的商品 ID',
    `arrive_time`      DATETIME               DEFAULT NULL COMMENT '平台收货时间',
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`       TINYINT       NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_consignment_no` (`consignment_no`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_status` (`status`),
    KEY `idx_isbn` (`isbn`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='寄售单表；seller_id -> user_info.id，book_id -> book_info.id';

-- -------------------------------------------------------------
-- 6. book_info 图书商品表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `book_info`;
CREATE TABLE `book_info`
(
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `consignment_id`  BIGINT                  DEFAULT NULL COMMENT '来源寄售单',
    `isbn`            VARCHAR(20)             DEFAULT NULL COMMENT 'ISBN',
    `title`           VARCHAR(200)   NOT NULL COMMENT '书名',
    `subtitle`        VARCHAR(200)            DEFAULT NULL COMMENT '副标题',
    `author`          VARCHAR(100)            DEFAULT NULL COMMENT '作者',
    `translator`      VARCHAR(100)            DEFAULT NULL COMMENT '译者',
    `publisher`       VARCHAR(100)            DEFAULT NULL COMMENT '出版社',
    `publish_date`    DATE                    DEFAULT NULL COMMENT '出版日期',
    `edition`         VARCHAR(30)             DEFAULT NULL COMMENT '版次，如 第3版',
    `category_id`     INT            NOT NULL COMMENT '分类 ID',
    `original_price`  DECIMAL(10, 2)          DEFAULT NULL COMMENT '原定价',
    `sale_price`      DECIMAL(10, 2) NOT NULL COMMENT '平台售价',
    `condition_level` TINYINT        NOT NULL DEFAULT 3 COMMENT '品相 1-5',
    `stock`           INT            NOT NULL DEFAULT 1 COMMENT '可售库存',
    `sold_count`      INT            NOT NULL DEFAULT 0 COMMENT '已售数量',
    `cover_url`       VARCHAR(255)            DEFAULT NULL COMMENT '封面图',
    `description`     TEXT                    DEFAULT NULL COMMENT '内容简介',
    `defect_desc`     VARCHAR(500)            DEFAULT NULL COMMENT '瑕疵说明',
    `tags`            VARCHAR(255)            DEFAULT NULL COMMENT '标签，逗号分隔',
    `seller_id`       BIGINT         NOT NULL COMMENT '寄售人',
    `audit_status`    TINYINT        NOT NULL DEFAULT 1 COMMENT '0 待审 1 通过 2 驳回',
    `sale_status`     TINYINT        NOT NULL DEFAULT 1 COMMENT '0 下架 1 在售 2 已锁定 3 已售',
    `reject_reason`   VARCHAR(255)            DEFAULT NULL COMMENT '驳回原因',
    `view_count`      INT            NOT NULL DEFAULT 0 COMMENT '浏览量',
    `is_hot`          TINYINT        NOT NULL DEFAULT 0 COMMENT '1 热门，进入 Redis 缓存',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT        NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_consignment_id` (`consignment_id`),
    KEY `idx_isbn` (`isbn`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_sale_status` (`sale_status`),
    KEY `idx_is_hot` (`is_hot`),
    KEY `idx_title` (`title`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_price` (`sale_price`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='图书商品表；consignment_id -> consignment.id，category_id -> book_category.id，seller_id -> user_info.id';

-- -------------------------------------------------------------
-- 7. book_image 图书图片表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `book_image`;
CREATE TABLE `book_image`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `book_id`     BIGINT       NOT NULL COMMENT '所属商品',
    `image_url`   VARCHAR(255) NOT NULL COMMENT '图片地址',
    `image_type`  TINYINT      NOT NULL DEFAULT 2 COMMENT '1 封面 2 实物图',
    `sort`        INT          NOT NULL DEFAULT 0 COMMENT '排序值',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `is_deleted`  TINYINT      NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    KEY `idx_book_id` (`book_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='图书图片表；book_id -> book_info.id';

-- -------------------------------------------------------------
-- 8. cart_item 购物车表
-- 说明：购物车按物理删除设计，不设 is_deleted，与文档数据字典一致
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `cart_item`;
CREATE TABLE `cart_item`
(
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT   NOT NULL COMMENT '用户 ID',
    `book_id`     BIGINT   NOT NULL COMMENT '商品 ID',
    `quantity`    INT      NOT NULL DEFAULT 1 COMMENT '数量',
    `checked`     TINYINT  NOT NULL DEFAULT 1 COMMENT '1 勾选 0 未勾选',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_book` (`user_id`, `book_id`),
    KEY `idx_book_id` (`book_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='购物车表；user_id -> user_info.id，book_id -> book_info.id';

-- -------------------------------------------------------------
-- 9. order_info 订单主表
-- 订单状态 order_status：0待付款 1待发货 2待收货 3已完成 4已取消 5退款中 6已退款
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info`
(
    `id`               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no`         VARCHAR(32)    NOT NULL COMMENT '订单号',
    `buyer_id`         BIGINT         NOT NULL COMMENT '买家 ID',
    `total_amount`     DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '商品金额',
    `freight_amount`   DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    `discount_amount`  DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '满减金额',
    `pay_amount`       DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '应付金额 = 商品金额 - 满减 + 运费',
    `pay_type`         TINYINT                 DEFAULT NULL COMMENT '1 微信 2 支付宝',
    `pay_status`       TINYINT        NOT NULL DEFAULT 0 COMMENT '0 未支付 1 已支付 2 已退款',
    `order_status`     TINYINT        NOT NULL DEFAULT 0 COMMENT '订单状态 0-6，见 5.3',
    `receiver_name`    VARCHAR(50)    NOT NULL COMMENT '收货人姓名（下单快照）',
    `receiver_phone`   VARCHAR(20)    NOT NULL COMMENT '收货人电话（快照）',
    `receiver_address` VARCHAR(300)   NOT NULL COMMENT '完整地址（快照）',
    `logistics_id`     BIGINT                  DEFAULT NULL COMMENT '物流记录 ID',
    `remark`           VARCHAR(255)            DEFAULT NULL COMMENT '买家备注',
    `cancel_reason`    VARCHAR(255)            DEFAULT NULL COMMENT '取消原因',
    `pay_time`         DATETIME                DEFAULT NULL COMMENT '支付时间',
    `ship_time`        DATETIME                DEFAULT NULL COMMENT '发货时间',
    `finish_time`      DATETIME                DEFAULT NULL COMMENT '完成时间',
    `close_time`       DATETIME                DEFAULT NULL COMMENT '关闭时间',
    `create_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    `update_time`      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`       TINYINT        NOT NULL DEFAULT 0 COMMENT '软删除标记',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_order_status` (`order_status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单主表；buyer_id -> user_info.id，logistics_id -> order_logistics.id';

-- -------------------------------------------------------------
-- 10. order_item 订单明细表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item`
(
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`        BIGINT         NOT NULL COMMENT '订单 ID',
    `book_id`         BIGINT         NOT NULL COMMENT '商品 ID',
    `consignment_id`  BIGINT                  DEFAULT NULL COMMENT '关联寄售单，用于生成结算',
    `seller_id`       BIGINT                  DEFAULT NULL COMMENT '卖家 ID，用于结算归属',
    `book_title`      VARCHAR(200)   NOT NULL COMMENT '书名（下单快照）',
    `book_isbn`       VARCHAR(20)             DEFAULT NULL COMMENT 'ISBN（快照）',
    `cover_url`       VARCHAR(255)            DEFAULT NULL COMMENT '封面（快照）',
    `condition_level` TINYINT                 DEFAULT NULL COMMENT '品相（快照）',
    `sale_price`      DECIMAL(10, 2) NOT NULL COMMENT '成交单价',
    `quantity`        INT            NOT NULL DEFAULT 1 COMMENT '数量',
    `total_amount`    DECIMAL(10, 2) NOT NULL COMMENT '本行小计',
    `is_reviewed`     TINYINT        NOT NULL DEFAULT 0 COMMENT '1 已评价 0 未评价',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_seller_id` (`seller_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='订单明细表；order_id -> order_info.id，book_id -> book_info.id';

-- -------------------------------------------------------------
-- 11. order_logistics 物流信息表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `order_logistics`;
CREATE TABLE `order_logistics`
(
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`         BIGINT       NOT NULL COMMENT '订单 ID',
    `express_company`  VARCHAR(50)  NOT NULL COMMENT '快递公司',
    `tracking_no`      VARCHAR(50)  NOT NULL COMMENT '快递单号',
    `receiver_name`    VARCHAR(50)  NOT NULL COMMENT '收货人（快照）',
    `receiver_phone`   VARCHAR(20)  NOT NULL COMMENT '收货电话（快照）',
    `receiver_address` VARCHAR(300) NOT NULL COMMENT '收货地址（快照）',
    `logistics_status` TINYINT      NOT NULL DEFAULT 0 COMMENT '0 待揽收 1 运输中 2 派送中 3 已签收 4 异常',
    `trace_detail`     TEXT                  DEFAULT NULL COMMENT '物流轨迹，JSON 数组',
    `ship_time`        DATETIME              DEFAULT NULL COMMENT '发货时间',
    `receive_time`     DATETIME              DEFAULT NULL COMMENT '签收时间',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tracking_no` (`tracking_no`),
    KEY `idx_order_id` (`order_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='物流信息表；order_id -> order_info.id';

-- -------------------------------------------------------------
-- 12. payment_record 支付记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record`
(
    `id`            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`      BIGINT         NOT NULL COMMENT '订单 ID',
    `order_no`      VARCHAR(32)    NOT NULL COMMENT '订单号，冗余便于对账',
    `pay_no`        VARCHAR(64)    NOT NULL COMMENT '平台支付流水号',
    `pay_type`      TINYINT        NOT NULL DEFAULT 1 COMMENT '1 微信 2 支付宝 3 余额',
    `pay_amount`    DECIMAL(10, 2) NOT NULL COMMENT '支付金额',
    `pay_status`    TINYINT        NOT NULL DEFAULT 0 COMMENT '0 待支付 1 成功 2 失败 3 已退款',
    `trade_no`      VARCHAR(64)             DEFAULT NULL COMMENT '第三方交易号',
    `refund_amount` DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '已退款金额',
    `pay_time`      DATETIME                DEFAULT NULL COMMENT '支付成功时间',
    `callback_time` DATETIME                DEFAULT NULL COMMENT '回调到达时间',
    `remark`        VARCHAR(255)            DEFAULT NULL COMMENT '备注',
    `create_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pay_no` (`pay_no`),
    KEY `idx_order_id` (`order_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='支付记录表；order_id -> order_info.id';

-- -------------------------------------------------------------
-- 13. refund_apply 退款申请表
-- 申请状态 apply_status：0待审核 1已同意 2已驳回 3退货中 4退款中 5已完成 6已关闭
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `refund_apply`;
CREATE TABLE `refund_apply`
(
    `id`                 BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `refund_no`          VARCHAR(32)    NOT NULL COMMENT '退款单号',
    `order_id`           BIGINT         NOT NULL COMMENT '订单 ID',
    `order_item_id`      BIGINT         NOT NULL COMMENT '订单明细 ID，按行退款',
    `apply_user_id`      BIGINT         NOT NULL COMMENT '申请人',
    `refund_type`        TINYINT        NOT NULL DEFAULT 1 COMMENT '1 仅退款 2 退货退款',
    `reason_code`        VARCHAR(20)    NOT NULL COMMENT 'QUALITY 品相不符 / DAMAGE 破损 / WRONG 发错 / OTHER 其他',
    `refund_desc`        VARCHAR(500)            DEFAULT NULL COMMENT '问题描述',
    `image_urls`         VARCHAR(1000)           DEFAULT NULL COMMENT '凭证图片，逗号分隔',
    `refund_amount`      DECIMAL(10, 2) NOT NULL COMMENT '申请退款金额',
    `apply_status`       TINYINT        NOT NULL DEFAULT 0 COMMENT '申请状态 0-6，见 5.3',
    `audit_admin_id`     BIGINT                  DEFAULT NULL COMMENT '处理人',
    `audit_time`         DATETIME                DEFAULT NULL COMMENT '处理时间',
    `audit_remark`       VARCHAR(500)            DEFAULT NULL COMMENT '处理意见',
    `is_arbitration`     TINYINT        NOT NULL DEFAULT 0 COMMENT '1 已进入仲裁',
    `return_tracking_no` VARCHAR(50)             DEFAULT NULL COMMENT '退货快递单号',
    `receive_time`       DATETIME                DEFAULT NULL COMMENT '平台收到退货时间',
    `refund_time`        DATETIME                DEFAULT NULL COMMENT '实际退款时间',
    `create_time`        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_refund_no` (`refund_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_apply_user_id` (`apply_user_id`),
    KEY `idx_apply_status` (`apply_status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='退款申请表；order_id -> order_info.id，order_item_id -> order_item.id';

-- -------------------------------------------------------------
-- 14. review 评价表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review`
(
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`      BIGINT        NOT NULL COMMENT '订单 ID',
    `order_item_id` BIGINT        NOT NULL COMMENT '订单明细 ID，一单一行一评价',
    `book_id`       BIGINT        NOT NULL COMMENT '商品 ID',
    `user_id`       BIGINT        NOT NULL COMMENT '评价人',
    `rating`        TINYINT       NOT NULL DEFAULT 5 COMMENT '评分 1-5 星',
    `content`       VARCHAR(1000)          DEFAULT NULL COMMENT '评价内容',
    `image_urls`    VARCHAR(1000)          DEFAULT NULL COMMENT '评价图片',
    `is_anonymous`  TINYINT       NOT NULL DEFAULT 0 COMMENT '1 匿名',
    `reply_content` VARCHAR(500)           DEFAULT NULL COMMENT '平台回复',
    `reply_time`    DATETIME               DEFAULT NULL COMMENT '回复时间',
    `status`        TINYINT       NOT NULL DEFAULT 1 COMMENT '1 显示 0 隐藏',
    `create_time`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_item_id` (`order_item_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='评价表；order_item_id -> order_item.id，book_id -> book_info.id';

-- -------------------------------------------------------------
-- 15. settlement 结算单表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `settlement`;
CREATE TABLE `settlement`
(
    `id`                BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `settlement_no`     VARCHAR(32)    NOT NULL COMMENT '结算单号',
    `seller_id`         BIGINT         NOT NULL COMMENT '卖家 ID',
    `consignment_id`    BIGINT         NOT NULL COMMENT '寄售单 ID',
    `order_id`          BIGINT         NOT NULL COMMENT '订单 ID',
    `order_item_id`     BIGINT         NOT NULL COMMENT '订单明细 ID，一行一结',
    `sale_price`        DECIMAL(10, 2) NOT NULL COMMENT '成交价',
    `commission_rate`   DECIMAL(5, 2)  NOT NULL DEFAULT 20.00 COMMENT '抽成比例',
    `commission_amount` DECIMAL(10, 2) NOT NULL COMMENT '平台抽成金额',
    `settle_amount`     DECIMAL(10, 2) NOT NULL COMMENT '应付卖家金额',
    `settle_status`     TINYINT        NOT NULL DEFAULT 0 COMMENT '0 待结算 1 已结算 2 已提现',
    `settle_time`       DATETIME                DEFAULT NULL COMMENT '转已结算时间',
    `create_time`       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_settlement_no` (`settlement_no`),
    UNIQUE KEY `uk_order_item_id` (`order_item_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_settle_status` (`settle_status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='结算单表；seller_id -> user_info.id，order_item_id -> order_item.id';

-- -------------------------------------------------------------
-- 16. withdraw_apply 提现申请表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `withdraw_apply`;
CREATE TABLE `withdraw_apply`
(
    `id`              BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    `withdraw_no`     VARCHAR(32)    NOT NULL COMMENT '提现单号',
    `seller_id`       BIGINT         NOT NULL COMMENT '卖家 ID',
    `bank_account_id` BIGINT         NOT NULL COMMENT '收款账户 ID',
    `amount`          DECIMAL(10, 2) NOT NULL COMMENT '申请提现金额',
    `fee`             DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '手续费',
    `actual_amount`   DECIMAL(10, 2) NOT NULL COMMENT '实际到账金额',
    `status`          TINYINT        NOT NULL DEFAULT 0 COMMENT '0 待审核 1 审核通过 2 已打款 3 驳回 4 已取消',
    `audit_admin_id`  BIGINT                  DEFAULT NULL COMMENT '审核人',
    `audit_time`      DATETIME                DEFAULT NULL COMMENT '审核时间',
    `audit_remark`    VARCHAR(500)            DEFAULT NULL COMMENT '审核意见',
    `pay_voucher`     VARCHAR(255)            DEFAULT NULL COMMENT '打款凭证图片',
    `finish_time`     DATETIME                DEFAULT NULL COMMENT '打款完成时间',
    `create_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_withdraw_no` (`withdraw_no`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_status` (`status`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='提现申请表；seller_id -> user_info.id，bank_account_id -> seller_bank_account.id';

-- -------------------------------------------------------------
-- 17. admin_audit_log 审核操作日志表
-- 业务类型 biz_type：1寄售审核 2质检 3售后仲裁 4提现审核 5用户管理 6商品管理
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `admin_audit_log`;
CREATE TABLE `admin_audit_log`
(
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `admin_id`      BIGINT       NOT NULL COMMENT '操作人 ID',
    `admin_name`    VARCHAR(50)  NOT NULL COMMENT '操作人姓名，冗余便于追溯',
    `biz_type`      TINYINT      NOT NULL COMMENT '1 寄售审核 2 质检 3 售后仲裁 4 提现审核 5 用户管理 6 商品管理',
    `biz_id`        BIGINT       NOT NULL COMMENT '业务主键',
    `biz_no`        VARCHAR(32)           DEFAULT NULL COMMENT '业务单号',
    `action`        VARCHAR(50)  NOT NULL COMMENT '操作动作，如 审核通过/驳回',
    `before_status` TINYINT               DEFAULT NULL COMMENT '变更前状态值',
    `after_status`  TINYINT               DEFAULT NULL COMMENT '变更后状态值',
    `remark`        VARCHAR(500)          DEFAULT NULL COMMENT '操作说明',
    `ip`            VARCHAR(50)           DEFAULT NULL COMMENT '操作 IP',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_admin_id` (`admin_id`),
    KEY `idx_biz` (`biz_type`, `biz_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='审核操作日志表；admin_id -> user_info.id';

-- =============================================================
-- 演示数据
-- 说明：所有账号初始密码统一为 123456（BCrypt 加密存储，见文末说明）
--       插入顺序按依赖关系排列，保证引用一致
-- =============================================================

-- ---------- 1 用户（5 条） ----------
INSERT INTO `user_info` (`id`, `username`, `password`, `nickname`, `avatar_url`, `phone`, `email`, `gender`, `role`,
                         `real_name`, `school`, `status`)
VALUES (1, 'admin', '$2a$10$Oi08yv0tpnLJa70KlcsNmOKNMEEx9CGoFwgKF8aBei9W6c30U6kAq', '平台管理员', NULL, '13800000001', 'admin@book.com', 1, 3, '李管理',
        '演示大学', 1),
       (2, 'buyer01', '$2a$10$3ZtfrSPi7Y2FI/J.4EQ3Q./nNIijrhhIylcxs1aaGpLsrS5ditJ6O', '林小满', NULL, '13800000002', 'buyer01@163.com', 2, 1, '林小满',
        '演示大学', 1),
       (3, 'buyer02', '$2a$10$U1jg02xgANXRQEft.COfjO.jxe4SwLdqwWr.qz7sjiS9cfkmI9XLe', '周亦然', NULL, '13800000003', 'buyer02@163.com', 1, 1, '周亦然',
        '理工大学', 1),
       (4, 'seller01', '$2a$10$ZQDqOTZVqdsoDFpNKvsx9eJDTZKNKzxHyQmriBFKFPfMUPWNTGCH.', '陈书山', NULL, '13800000004', 'seller01@163.com', 1, 2, '陈书山',
        '演示大学', 1),
       (5, 'seller02', '$2a$10$d25I2kvbzgQMplFcW.N.m.6C5qXS0B2BPyhUXWAJuBJFvyq2RCjfC', '许清和', NULL, '13800000005', 'seller02@163.com', 2, 2, '许清和',
        '师范大学', 1);

-- ---------- 1.1 卖家实名信息（身份证号，同样以密文存储） ----------
-- 单独用 UPDATE 补写，而不是塞进上面的 INSERT：不打乱原有列顺序，改错的概率更低。
-- 原文分别为 320102199001011234（陈书山）、330106199508152028（许清和），均为演示假号。
-- 为什么要给演示数据也加密：老师若直接查库，看到 id_card_no 是 AES1: 开头才算真的加密；
-- 如果这里留明文，会出现"代码加密了、演示数据没加密"的不一致。
UPDATE `user_info` SET `id_card_no` = 'AES1:3hu9KnpRLTaHafCTR0TXcz83xZuVDZhrO/6d17gghxpk30Q0Qf/ubrs7+t1XUQ==' WHERE `id` = 4;
UPDATE `user_info` SET `id_card_no` = 'AES1:ceNsFNsXPveb9NPGb+e0hr97tqyfcO0fbSZjpisKUrt8vu/oXTwrh2i0hoIuug==' WHERE `id` = 5;

-- ---------- 2 收货地址（5 条，买家 2、3 各 2 条，卖家 4 一条用于退货） ----------
INSERT INTO `user_address` (`id`, `user_id`, `receiver_name`, `receiver_phone`, `province`, `city`, `district`,
                            `detail_address`, `postal_code`, `tag`, `is_default`)
VALUES (1, 2, '林小满', '13800000002', '江苏省', '南京市', '鼓楼区', '汉中路 180 号 学生公寓 3 栋 412', '210029',
        '宿舍', 1),
       (2, 2, '林小满', '13800000002', '江苏省', '南京市', '栖霞区', '文苑路 9 号 6 幢 201', '210046', '家', 0),
       (3, 3, '周亦然', '13800000003', '浙江省', '杭州市', '西湖区', '文三路 259 号 2-501', '310012', '宿舍', 1),
       (4, 3, '周亦然', '13800000003', '浙江省', '杭州市', '余杭区', '良运街 8 号 1 幢 302', '311100', '家', 0),
       (5, 4, '陈书山', '13800000004', '江苏省', '南京市', '玄武区', '四牌楼 2 号 教师公寓 5-101', '210096', '家',
        1);

-- ---------- 3 卖家收款账户（5 条） ----------
-- 账号列存的是 AES/GCM 密文，不是原文 —— 这是需求 6.2「银行账号加密存储」的落地结果。
-- 每行末尾注释里标了原文，只为方便对照阅读；密文只能由后端用同一把密钥解开
-- （application.yml -> app.security.data-key）。换密钥后这些值会全部失效，需要重新生成。
-- 演示时可以对本表做一次 SELECT，能看到 account_no 是 AES1: 开头的一串，而不是明文账号。
-- 明文写作 6222021234567890123 这样的假号，不是真实卡号。
INSERT INTO `seller_bank_account` (`id`, `user_id`, `account_type`, `account_name`, `account_no`, `bank_name`,
                                   `branch_name`, `is_default`, `verify_status`)
VALUES (1, 4, 1, '陈书山', 'AES1:WnICovkmsPAYQ77p6BxEZupoWs3MrFFaSirjMWNcBCSi09k+5HzY2jlm0sMQqI8=', '中国工商银行', '南京汉中路支行', 1, 1),  -- 原文 6222021234567890123
       (2, 4, 2, '陈书山', 'AES1:5s9+xHHcGbAl0julePG8ZzCQumsw3ThYZOQFMR2fVCqOtZihOHk1knAxOlMG', NULL, NULL, 0, 1),  -- 原文 chenss@alipay.com
       (3, 5, 1, '许清和', 'AES1:DPeXLVi+IdH3ZJFfJsdY8IO/6gN0BChaa4+Bv/OXKrpgajBflJDV4RKNAgQ=', '中国建设银行', '杭州文三路支行', 1, 1),  -- 原文 6217001234567889
       (4, 5, 3, '许清和', 'AES1:/eH+m1OJ+yul/B9/tv9+JQFo6DSxK+G5qDTJsYT8aAkw/YyIMX7O', NULL, NULL, 0, 0),  -- 原文 wx_xuqinghe
       (5, 5, 2, '许清和', 'AES1:7K2TEaAjPcPqMdowHwW6A2Hu0nrYJDyXFfykbCwa0DIYnwkV7zLvGSIXjA==', NULL, NULL, 0, 2);  -- 原文 xuqh@alipay.com

-- ---------- 4 图书分类（10 条：4 个一级 + 6 个二级） ----------
INSERT INTO `book_category` (`id`, `parent_id`, `name`, `level`, `sort`, `icon_url`, `status`)
VALUES (1, 0, '教材教辅', 1, 10, NULL, 1),
       (2, 0, '计算机', 1, 20, NULL, 1),
       (3, 0, '文学小说', 1, 30, NULL, 1),
       (4, 0, '考研考证', 1, 40, NULL, 1),
       (5, 1, '高等数学', 2, 10, NULL, 1),
       (6, 1, '大学英语', 2, 20, NULL, 1),
       (7, 2, '编程语言', 2, 10, NULL, 1),
       (8, 2, '数据库', 2, 20, NULL, 1),
       (9, 3, '中国文学', 2, 10, NULL, 1),
       (10, 4, '考研政治', 2, 10, NULL, 1);

-- ---------- 5 寄售单（6 条，覆盖主要状态） ----------
INSERT INTO `consignment` (`id`, `consignment_no`, `seller_id`, `isbn`, `book_title`, `author`, `publisher`,
                           `original_price`, `condition_level`, `quantity`, `expected_price`, `defect_desc`,
                           `ship_type`, `tracking_no`, `status`, `audit_status`, `audit_admin_id`, `audit_time`,
                           `reject_reason`, `quality_status`, `quality_admin_id`, `quality_time`, `quality_remark`,
                           `storage_status`, `storage_location`, `storage_time`, `settle_price`, `commission_rate`,
                           `book_id`, `arrive_time`)
VALUES (1, 'CS20261201001', 4, '9787040396638', '高等数学（上册）第七版', '同济大学数学系', '高等教育出版社',
        45.80, 3, 1, 18.00, '第 3 章有少量铅笔划线', 2, 'SF1234567890', 5, 1, 1, '2026-12-01 10:20:00', NULL, 1, 1,
        '2026-12-03 09:15:00', 'ISBN 一致，非盗版，品相与申报一致', 1, 'A-01-03', '2026-12-03 09:40:00', 20.60, 20.00,
        1, '2026-12-02 16:00:00'),
       (2, 'CS20261202001', 4, '9787115546081', '深入理解计算机系统（原书第 3 版）', 'Randal E. Bryant', '人民邮电出版社',
        139.00, 2, 1, 62.00, '仅翻阅，无笔记', 2, 'SF1234567891', 7, 1, 1, '2026-12-02 11:00:00', NULL, 1, 1,
        '2026-12-04 10:00:00', '品相良好', 2, 'A-02-01', '2026-12-04 10:30:00', 62.60, 20.00, 2,
        '2026-12-03 15:20:00'),
       (3, 'CS20261203001', 5, '9787020002207', '红楼梦（全两册）', '曹雪芹', '人民文学出版社', 59.70, 3, 1, 25.00,
        '书脊有轻微磨损', 3, NULL, 4, 1, 1, '2026-12-03 14:00:00', NULL, 1, 1, '2026-12-04 09:00:00', '品相合格',
        1, 'B-01-07', '2026-12-04 09:20:00', 21.00, 20.00, 3, '2026-12-03 18:00:00'),
       (4, 'CS20261205001', 5, '9787121362309', '数据结构与算法分析（C 语言描述）', 'Mark Allen Weiss', '电子工业出版社',
        69.00, 3, 1, 22.00, '前两章有荧光笔标记', 2, 'YT9876543210', 3, 1, 1, '2026-12-05 09:30:00', NULL, 0, NULL,
        NULL, NULL, 0, NULL, NULL, NULL, 20.00, NULL, NULL),
       (5, 'CS20261206001', 5, '9787302565208', '算法导论（第 3 版）', 'Thomas H. Cormen', '清华大学出版社', 128.00, 2, 1,
        55.00, '无笔记，封面有折痕', 2, NULL, 0, 0, NULL, NULL, NULL, 0, NULL, NULL, NULL, 0, NULL, NULL, NULL,
        20.00, NULL, NULL),
       (6, 'CS20261206002', 4, '9787532747993', '万历十五年', '黄仁宇', '生活·读书·新知三联书店', 28.00, 5, 1, 6.00,
        '全书大量划线', 1, NULL, 8, 2, 1, '2026-12-06 10:00:00', '品相低于申报等级，且有大量笔记，不符合寄售要求',
        0, NULL, NULL, NULL, 0, NULL, NULL, NULL, 20.00, NULL, NULL);

-- ---------- 6 图书商品（8 条，首页与详情页数据来源） ----------
INSERT INTO `book_info` (`id`, `consignment_id`, `isbn`, `title`, `subtitle`, `author`, `translator`, `publisher`,
                         `publish_date`, `edition`, `category_id`, `original_price`, `sale_price`, `condition_level`,
                         `stock`, `sold_count`, `cover_url`, `description`, `defect_desc`, `tags`, `seller_id`,
                         `audit_status`, `sale_status`, `view_count`, `is_hot`)
VALUES (1, 1, '9787040396638', '高等数学（上册）', NULL, '同济大学数学系', NULL, '高等教育出版社', '2014-07-01', '第7版',
        5, 45.80, 20.60, 3, 1, 3, '/img/book/gdsx1.jpg', '高等学校理工科通用教材，覆盖函数、极限、导数与微分。',
        '第 3 章有少量铅笔划线', '教材,高数,大一', 4, 1, 1, 268, 1),
       (2, 2, '9787115546081', '深入理解计算机系统', '原书第 3 版', 'Randal E. Bryant', '龚奕利', '人民邮电出版社',
        '2016-11-01', '第3版', 7, 139.00, 62.60, 2, 0, 1, '/img/book/csapp.jpg',
        '从程序员视角讲计算机系统，配套实验课常用。', '仅翻阅，无笔记', '计算机,操作系统,经典', 4, 1, 3, 512, 1),
       (3, 3, '9787020002207', '红楼梦', '全两册', '曹雪芹', NULL, '人民文学出版社', '1996-12-01', '第2版', 9, 59.70,
        21.00, 3, 1, 2, '/img/book/hlm.jpg', '中国古典四大名著之一，人民文学出版社经典版本。', '书脊有轻微磨损',
        '文学,名著,古典', 5, 1, 1, 189, 1),
       (4, 4, '9787121362309', '数据结构与算法分析', 'C 语言描述', 'Mark Allen Weiss', '冯舜玺', '电子工业出版社',
        '2016-08-01', '第2版', 7, 69.00, 20.00, 3, 1, 0, '/img/book/datastruct.jpg',
        '面向本科数据结构课程的经典教材，含大量实例与习题。', '前两章有荧光笔标记', '计算机,数据结构,考研', 5, 1, 1,
        97, 0),
       (5, 5, '9787302565208', '算法导论', NULL, 'Thomas H. Cormen', '殷建平', '清华大学出版社', '2021-03-01', '第3版',
        7, 128.00, 55.00, 2, 1, 0, '/img/book/clrs.jpg', '算法领域权威教材，覆盖排序、图论、动态规划等。',
        '无笔记，封面有折痕', '计算机,算法,进阶', 4, 1, 1, 341, 1),
       (6, NULL, '9787115428028', 'Python 编程从入门到实践', '第 2 版', 'Eric Matthes', '袁国忠', '人民邮电出版社',
        '2020-10-01', '第2版', 7, 89.00, 38.00, 2, 2, 8, '/img/book/python.jpg',
        '零基础入门 Python 的常用教材，含三个实战项目。', '无笔记，边角轻微起毛', '计算机,Python,入门', 5, 1, 1, 623,
        1),
       (7, NULL, '9787040479836', '大学英语四级真题详解', NULL, '新东方考试研究中心', NULL, '高等教育出版社',
        '2022-06-01', '第1版', 6, 49.80, 15.90, 4, 3, 12, '/img/book/cet4.jpg', '含近年真题与听力原文，适合冲刺使用。',
        '有多处做题笔迹与答案标注', '英语,四级,真题', 4, 1, 1, 456, 1),
       (8, NULL, '9787511535350', '考研政治核心考案', NULL, '徐涛', NULL, '人民日报出版社', '2022-09-01', '第1版', 10,
        68.00, 24.00, 3, 2, 6, '/img/book/kyzz.jpg', '考研政治强化阶段配套讲义。', '重点章节有划线',
        '考研,政治,讲义', 5, 1, 1, 302, 0);

-- ---------- 7 图书图片（12 条，每本 1 封面 + 部分实物图） ----------
INSERT INTO `book_image` (`id`, `book_id`, `image_url`, `image_type`, `sort`)
VALUES (1, 1, '/img/book/gdsx1.jpg', 1, 0),
       (2, 1, '/img/book/gdsx1_real1.jpg', 2, 0),
       (3, 1, '/img/book/gdsx1_real2.jpg', 2, 1),
       (4, 2, '/img/book/csapp.jpg', 1, 0),
       (5, 2, '/img/book/csapp_real1.jpg', 2, 0),
       (6, 3, '/img/book/hlm.jpg', 1, 0),
       (7, 3, '/img/book/hlm_real1.jpg', 2, 0),
       (8, 4, '/img/book/datastruct.jpg', 1, 0),
       (9, 5, '/img/book/clrs.jpg', 1, 0),
       (10, 6, '/img/book/python.jpg', 1, 0),
       (11, 7, '/img/book/cet4.jpg', 1, 0),
       (12, 8, '/img/book/kyzz.jpg', 1, 0);

-- ---------- 8 购物车（6 条） ----------
INSERT INTO `cart_item` (`id`, `user_id`, `book_id`, `quantity`, `checked`)
VALUES (1, 2, 1, 1, 1),
       (2, 2, 6, 1, 1),
       (3, 2, 7, 2, 0),
       (4, 3, 2, 1, 1),
       (5, 3, 5, 1, 1),
       (6, 3, 8, 1, 1);

-- ---------- 9 订单主表（7 条，覆盖 6 种状态；金额自洽） ----------
-- 金额校验：pay_amount = total_amount - discount_amount + freight_amount
-- 满 59 免运费(6 元)；满 100 减 10；满 200 减 25
-- 说明：只有 order_status = 3（已完成）的订单才能产生结算单与评价，
--       6、7 两单专门用于支撑结算与评价数据，避免出现"待付款订单已有提现记录"这类矛盾
INSERT INTO `order_info` (`id`, `order_no`, `buyer_id`, `total_amount`, `freight_amount`, `discount_amount`,
                          `pay_amount`, `pay_type`, `pay_status`, `order_status`, `receiver_name`, `receiver_phone`,
                          `receiver_address`, `logistics_id`, `remark`, `cancel_reason`, `pay_time`, `ship_time`,
                          `finish_time`, `close_time`)
VALUES (1, 'ORD202612040001', 2, 75.00, 0.00, 0.00, 75.00, NULL, 0, 0, '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', NULL, '请放宿管处', NULL, NULL, NULL, NULL, NULL),
       (2, 'ORD202612040002', 3, 21.00, 6.00, 0.00, 27.00, 1, 1, 1, '周亦然', '13800000003',
        '浙江省杭州市西湖区文三路 259 号 2-501', NULL, NULL, NULL, '2026-12-04 20:12:00', NULL, NULL, NULL),
       (3, 'ORD202612050001', 2, 38.00, 6.00, 0.00, 44.00, 2, 1, 2, '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', 1, NULL, NULL, '2026-12-05 09:30:00', '2026-12-05 15:00:00',
        NULL, NULL),
       (4, 'ORD202612010001', 2, 100.60, 0.00, 10.00, 90.60, 1, 1, 3, '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', 2, NULL, NULL, '2026-12-01 11:00:00', '2026-12-01 18:00:00',
        '2026-12-04 10:20:00', NULL),
       (5, 'ORD202612030002', 3, 15.90, 6.00, 0.00, 21.90, NULL, 0, 6, '周亦然', '13800000003',
        '浙江省杭州市西湖区文三路 259 号 2-501', 3, NULL, '不想要了（已退款）', '2026-12-03 15:00:00', '2026-12-03 17:00:00',
        NULL, '2026-12-05 10:00:00'),
       (6, 'ORD202611280001', 3, 36.50, 6.00, 0.00, 42.50, 1, 1, 3, '周亦然', '13800000003',
        '浙江省杭州市西湖区文三路 259 号 2-501', 4, NULL, NULL, '2026-11-28 10:00:00', '2026-11-28 16:00:00',
        '2026-12-01 09:30:00', NULL),
       (7, 'ORD202611290001', 2, 24.00, 6.00, 0.00, 30.00, 2, 1, 3, '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', 5, NULL, NULL, '2026-11-29 14:00:00', '2026-11-29 18:00:00',
        '2026-12-02 11:00:00', NULL);

-- ---------- 10 订单明细（10 条；成交单价一律等于 book_info.sale_price） ----------
INSERT INTO `order_item` (`id`, `order_id`, `book_id`, `consignment_id`, `seller_id`, `book_title`, `book_isbn`,
                          `cover_url`, `condition_level`, `sale_price`, `quantity`, `total_amount`, `is_reviewed`)
VALUES (1, 1, 4, 4, 5, '数据结构与算法分析', '9787121362309', '/img/book/datastruct.jpg', 3, 20.00, 1, 20.00, 0),
       (2, 1, 5, NULL, 4, '算法导论', '9787302565208', '/img/book/clrs.jpg', 2, 55.00, 1, 55.00, 0),
       (3, 2, 3, 3, 5, '红楼梦', '9787020002207', '/img/book/hlm.jpg', 3, 21.00, 1, 21.00, 0),
       (4, 3, 6, NULL, 5, 'Python 编程从入门到实践', '9787115428028', '/img/book/python.jpg', 2, 38.00, 1, 38.00, 0),
       (5, 4, 2, 2, 4, '深入理解计算机系统', '9787115546081', '/img/book/csapp.jpg', 2, 62.60, 1, 62.60, 1),
       (6, 4, 6, NULL, 5, 'Python 编程从入门到实践', '9787115428028', '/img/book/python.jpg', 2, 38.00, 1, 38.00, 1),
       (7, 5, 7, NULL, 4, '大学英语四级真题详解', '9787040479836', '/img/book/cet4.jpg', 4, 15.90, 1, 15.90, 0),
       (8, 6, 1, 1, 4, '高等数学（上册）', '9787040396638', '/img/book/gdsx1.jpg', 3, 20.60, 1, 20.60, 1),
       (9, 6, 7, NULL, 4, '大学英语四级真题详解', '9787040479836', '/img/book/cet4.jpg', 4, 15.90, 1, 15.90, 1),
       (10, 7, 8, NULL, 5, '考研政治核心考案', '9787511535350', '/img/book/kyzz.jpg', 3, 24.00, 1, 24.00, 1);

-- ---------- 11 物流信息（5 条） ----------
INSERT INTO `order_logistics` (`id`, `order_id`, `express_company`, `tracking_no`, `receiver_name`, `receiver_phone`,
                               `receiver_address`, `logistics_status`, `trace_detail`, `ship_time`, `receive_time`)
VALUES (1, 3, '中通快递', 'ZT2026120500011', '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', 1,
        '[{"time":"2026-12-05 15:00","desc":"快件已从南京转运中心发出"},{"time":"2026-12-05 21:30","desc":"快件到达南京鼓楼网点"}]',
        '2026-12-05 15:00:00', NULL),
       (2, 4, '顺丰速运', 'SF2026120100022', '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', 3,
        '[{"time":"2026-12-01 18:00","desc":"快件已揽收"},{"time":"2026-12-02 09:10","desc":"派送中"},{"time":"2026-12-02 14:20","desc":"已签收"}]',
        '2026-12-01 18:00:00', '2026-12-02 14:20:00'),
       (3, 5, '圆通速递', 'YT2026120300033', '周亦然', '13800000003', '浙江省杭州市西湖区文三路 259 号 2-501', 4,
        '[{"time":"2026-12-03 17:00","desc":"快件已揽收"},{"time":"2026-12-04 10:00","desc":"收件地址不详，快件滞留"}]',
        '2026-12-03 17:00:00', NULL),
       (4, 6, '韵达快递', 'YD2026112800011', '周亦然', '13800000003',
        '浙江省杭州市西湖区文三路 259 号 2-501', 3,
        '[{"time":"2026-11-28 16:00","desc":"快件已揽收"},{"time":"2026-12-01 09:30","desc":"已签收"}]',
        '2026-11-28 16:00:00', '2026-12-01 09:30:00'),
       (5, 7, '申通快递', 'ST2026112900022', '林小满', '13800000002',
        '江苏省南京市鼓楼区汉中路 180 号 学生公寓 3 栋 412', 3,
        '[{"time":"2026-11-29 18:00","desc":"快件已揽收"},{"time":"2026-12-02 11:00","desc":"已签收"}]',
        '2026-11-29 18:00:00', '2026-12-02 11:00:00');

-- ---------- 12 支付记录（7 条，每个已支付订单一条） ----------
INSERT INTO `payment_record` (`id`, `order_id`, `order_no`, `pay_no`, `pay_type`, `pay_amount`, `pay_status`,
                              `trade_no`, `refund_amount`, `pay_time`, `callback_time`, `remark`)
VALUES (1, 2, 'ORD202612040002', 'PAY2026120400020001', 1, 27.00, 1, 'WX2026120420120001', 0.00,
        '2026-12-04 20:12:00', '2026-12-04 20:12:03', '微信支付'),
       (2, 3, 'ORD202612050001', 'PAY2026120500010001', 2, 44.00, 1, 'ALI2026120509300001', 0.00,
        '2026-12-05 09:30:00', '2026-12-05 09:30:02', '支付宝'),
       (3, 4, 'ORD202612010001', 'PAY2026120100010001', 1, 90.60, 1, 'WX2026120111000001', 0.00,
        '2026-12-01 11:00:00', '2026-12-01 11:00:01', '微信支付'),
       (4, 5, 'ORD202612030002', 'PAY2026120300020001', 1, 21.90, 3, 'WX2026120315000001', 21.90,
        '2026-12-03 15:00:00', '2026-12-03 15:00:02', '已全额退款'),
       (5, 1, 'ORD202612040001', 'PAY2026120400010001', 1, 75.00, 0, NULL, 0.00, NULL, NULL, '待支付'),
       (6, 6, 'ORD202611280001', 'PAY2026112800010001', 1, 42.50, 1, 'WX2026112810000001', 0.00,
        '2026-11-28 10:00:00', '2026-11-28 10:00:02', '微信支付'),
       (7, 7, 'ORD202611290001', 'PAY2026112900010001', 2, 30.00, 1, 'ALI2026112914000001', 0.00,
        '2026-11-29 14:00:00', '2026-11-29 14:00:01', '支付宝');

-- ---------- 13 退款申请（5 条，覆盖各状态） ----------
INSERT INTO `refund_apply` (`id`, `refund_no`, `order_id`, `order_item_id`, `apply_user_id`, `refund_type`,
                            `reason_code`, `refund_desc`, `image_urls`, `refund_amount`, `apply_status`,
                            `audit_admin_id`, `audit_time`, `audit_remark`, `is_arbitration`, `return_tracking_no`,
                            `receive_time`, `refund_time`)
VALUES (1, 'RF202612030001', 5, 7, 3, 2, 'QUALITY', '书页有明显水渍，与描述的少量划线不符',
        '/img/refund/rf1_1.jpg', 21.90, 5, 1, '2026-12-04 09:00:00', '同意退货退款，已收到退货并核验属实', 0,
        'YT2026120400099', '2026-12-04 16:00:00', '2026-12-05 10:00:00'),
       (2, 'RF202612050001', 3, 4, 2, 1, 'DAMAGE', '商品在运输中压损，封面破损', '/img/refund/rf2_1.jpg', 44.00, 0,
        NULL, NULL, NULL, 0, NULL, NULL, NULL),
       (3, 'RF202612050002', 4, 5, 2, 1, 'WRONG', '收到的是第 2 版，下单写的是第 3 版', NULL, 62.60, 1, 1,
        '2026-12-05 11:00:00', '核实版本无误，驳回申请', 0, NULL, NULL, NULL),
       (4, 'RF202612050003', 4, 5, 2, 1, 'WRONG', '对驳回结果不认可，申请仲裁', NULL, 62.60, 2, NULL, NULL, NULL, 1,
        NULL, NULL, NULL),
       (5, 'RF202612060001', 2, 3, 3, 2, 'OTHER', '临时不需要了', NULL, 27.00, 6, NULL, NULL, NULL, 0, NULL, NULL,
        NULL);

-- ---------- 14 评价（5 条，全部落在已完成订单上，一单一行一评价） ----------
INSERT INTO `review` (`id`, `order_id`, `order_item_id`, `book_id`, `user_id`, `rating`, `content`, `image_urls`,
                      `is_anonymous`, `reply_content`, `reply_time`, `status`)
VALUES (1, 4, 5, 2, 2, 5, '书比想象中新，包装也仔细，值得回购。', '/img/review/rv1.jpg', 0, '感谢支持，欢迎再次选购。',
        '2026-12-04 18:00:00', 1),
       (2, 4, 6, 6, 2, 4, '内容很好，就是书角有点毛边，不影响阅读。', NULL, 0, NULL, NULL, 1),
       (3, 6, 8, 1, 3, 5, '教材保存得很好，价格比新书便宜一半，宿舍楼下就能取。', '/img/review/rv3.jpg', 0, NULL,
        NULL, 1),
       (4, 6, 9, 7, 3, 4, '真题很全，听力原文清晰，够用了。', NULL, 0, NULL, NULL, 1),
       (5, 7, 10, 8, 2, 3, '内容偏基础，进阶部分不够深入。', NULL, 1, NULL, NULL, 1);

-- ---------- 15 结算单（5 条；settle_amount = sale_price - commission_amount） ----------
-- 说明：结算单只在订单完成后生成，因此 order_id 全部指向已完成订单（4、6、7），
--       consignment_id 为 0 表示该商品不是寄售来源（非寄售直接上架）
INSERT INTO `settlement` (`id`, `settlement_no`, `seller_id`, `consignment_id`, `order_id`, `order_item_id`,
                          `sale_price`, `commission_rate`, `commission_amount`, `settle_amount`, `settle_status`,
                          `settle_time`)
VALUES (1, 'ST202612040001', 4, 2, 4, 5, 62.60, 20.00, 12.52, 50.08, 1, '2026-12-11 00:00:00'),
       (2, 'ST202612040002', 5, 0, 4, 6, 38.00, 20.00, 7.60, 30.40, 1, '2026-12-11 00:00:00'),
       (3, 'ST202611300001', 4, 1, 6, 8, 20.60, 20.00, 4.12, 16.48, 1, '2026-12-08 00:00:00'),
       (4, 'ST202611300002', 4, 0, 6, 9, 15.90, 20.00, 3.18, 12.72, 1, '2026-12-08 00:00:00'),
       (5, 'ST202612020001', 5, 0, 7, 10, 24.00, 20.00, 4.80, 19.20, 0, NULL);

-- ---------- 16 提现申请（5 条） ----------
-- 余额校验：卖家 4 已结算 50.08+16.48+12.72=79.28；卖家 5 已结算 30.40
--          提现 1（50.00 已打款）+ 提现 3（20.00 待审核）合计 70.00，未超卖家 4 的余额
INSERT INTO `withdraw_apply` (`id`, `withdraw_no`, `seller_id`, `bank_account_id`, `amount`, `fee`, `actual_amount`,
                              `status`, `audit_admin_id`, `audit_time`, `audit_remark`, `pay_voucher`, `finish_time`)
VALUES (1, 'WD202612080001', 4, 1, 50.00, 0.00, 50.00, 2, 1, '2026-12-08 10:00:00', '审核通过，已打款',
        '/img/voucher/wd1.jpg', '2026-12-08 15:00:00'),
       (2, 'WD202612090001', 5, 3, 30.40, 0.00, 30.40, 1, 1, '2026-12-09 09:30:00', '审核通过，待财务打款', NULL, NULL),
       (3, 'WD202612100001', 4, 2, 20.00, 0.00, 20.00, 0, NULL, NULL, NULL, NULL, NULL),
       (4, 'WD202612100002', 4, 2, 5.00, 0.00, 5.00, 3, 1, '2026-12-10 14:00:00', '低于单次提现最低金额 10 元，驳回',
        NULL, NULL),
       (5, 'WD202612110001', 4, 1, 16.00, 0.00, 16.00, 4, NULL, NULL, NULL, NULL, NULL);

-- ---------- 17 审核操作日志（6 条） ----------
INSERT INTO `admin_audit_log` (`id`, `admin_id`, `admin_name`, `biz_type`, `biz_id`, `biz_no`, `action`, `before_status`,
                               `after_status`, `remark`, `ip`)
VALUES (1, 1, '李管理', 1, 1, 'CS20261201001', '审核通过', 0, 1, '书籍信息完整，同意寄售', '192.168.1.10'),
       (2, 1, '李管理', 2, 1, 'CS20261201001', '质检合格', 0, 1, 'ISBN 一致，非盗版，品相与申报一致',
        '192.168.1.10'),
       (3, 1, '李管理', 1, 6, 'CS20261206002', '审核驳回', 0, 2, '品相低于申报等级，且有大量笔记', '192.168.1.10'),
       (4, 1, '李管理', 3, 1, 'RF202612030001', '仲裁通过退款', 0, 5, '凭证属实，同意退货退款', '192.168.1.10'),
       (5, 1, '李管理', 4, 4, 'WD202612100002', '提现驳回', 0, 3, '低于单次提现最低金额 10 元', '192.168.1.10'),
       (6, 1, '李管理', 2, 3, 'CS20261203001', '质检合格并入库', 0, 1, '分货位 B-01-07', '192.168.1.10');

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- 执行完成后自检（可直接复制到命令行跑，确认数据是否齐备）
--   SELECT '用户' AS 表名, COUNT(*) AS 条数 FROM user_info
--   UNION ALL SELECT '寄售单', COUNT(*) FROM consignment
--   UNION ALL SELECT '图书', COUNT(*) FROM book_info
--   UNION ALL SELECT '订单', COUNT(*) FROM order_info;
--
-- 全部账号初始密码：123456
-- 五个测试账号：admin / buyer01 / buyer02 / seller01 / seller02
--   管理员 admin      13800000001
--   买家   buyer01    13800000002
--   买家   buyer02    13800000003
--   卖家   seller01   13800000004
--   卖家   seller02   13800000005
-- =============================================================
