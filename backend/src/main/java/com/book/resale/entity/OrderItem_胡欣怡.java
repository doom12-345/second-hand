package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单明细表实体，对应 order_item 表。
 * <p>
 * 字段与 03-数据库/init_胡欣怡.sql 的 order_item 建表语句一一对应。
 * 改动字段必须同时改 SQL 与需求文档 5.2 数据字典，三处不一致会导致联调时字段对不上。
 */
@TableName("order_item")
public class OrderItem_胡欣怡 {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单 ID */
    private Long orderId;

    /** 商品 ID */
    private Long bookId;

    /** 关联寄售单，用于生成结算（可空） */
    private Long consignmentId;

    /** 卖家 ID，用于结算归属（可空） */
    private Long sellerId;

    /** 书名（下单快照） */
    private String bookTitle;

    /** ISBN（快照）（可空） */
    private String bookIsbn;

    /** 封面（快照）（可空） */
    private String coverUrl;

    /** 品相（快照）（可空） */
    private Integer conditionLevel;

    /** 成交单价 */
    private BigDecimal salePrice;

    /** 数量 */
    private Integer quantity;

    /** 本行小计 */
    private BigDecimal totalAmount;

    /** 1 已评价 0 未评价 */
    private Integer isReviewed;

    /** 创建时间 */
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getConsignmentId() {
        return consignmentId;
    }

    public void setConsignmentId(Long consignmentId) {
        this.consignmentId = consignmentId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public Integer getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(Integer conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getIsReviewed() {
        return isReviewed;
    }

    public void setIsReviewed(Integer isReviewed) {
        this.isReviewed = isReviewed;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "OrderItem_胡欣怡{id=" + id + ", bookTitle='" + bookTitle + "'}";
    }
}
