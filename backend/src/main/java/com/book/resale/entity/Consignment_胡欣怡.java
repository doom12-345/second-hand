package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寄售单表实体，对应 consignment 表。
 * <p>
 * 字段与 03-数据库/init_胡欣怡.sql 的 consignment 建表语句一一对应。
 * 改动字段必须同时改 SQL 与需求文档 5.2 数据字典，三处不一致会导致联调时字段对不上。
 * <p>
 * is_deleted 带 @TableLogic：BaseMapper 的查询自动排除已删数据，删除会变成 update。
 * 手写 SQL（@Select 或 XML）不受此保护，必须自己写 is_deleted = 0 条件。
 */
@TableName("consignment")
public class Consignment_胡欣怡 {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 寄售单号，格式 CS+日期+序号 */
    private String consignmentNo;

    /** 卖家用户 ID */
    private Long sellerId;

    /** 书籍 ISBN，扫码或手填（可空） */
    private String isbn;

    /** 书名 */
    private String bookTitle;

    /** 作者（可空） */
    private String author;

    /** 出版社（可空） */
    private String publisher;

    /** 原定价（可空） */
    private BigDecimal originalPrice;

    /** 卖家自评品相 1-5 */
    private Integer conditionLevel;

    /** 寄售数量 */
    private Integer quantity;

    /** 卖家期望售价 */
    private BigDecimal expectedPrice;

    /** 瑕疵说明（可空） */
    private String defectDesc;

    /** 1 上门取件 2 快递寄送 3 到店交付 */
    private Integer shipType;

    /** 卖家寄出快递单号（可空） */
    private String trackingNo;

    /** 业务总状态 0-9，见 5.3 */
    private Integer status;

    /** 0 待审核 1 通过 2 驳回 */
    private Integer auditStatus;

    /** 审核人（可空） */
    private Long auditAdminId;

    /** 审核时间（可空） */
    private LocalDateTime auditTime;

    /** 驳回原因（可空） */
    private String rejectReason;

    /** 0 未质检 1 合格 2 不合格 */
    private Integer qualityStatus;

    /** 质检人（可空） */
    private Long qualityAdminId;

    /** 质检时间（可空） */
    private LocalDateTime qualityTime;

    /** 质检说明，记录瑕疵（可空） */
    private String qualityRemark;

    /** 0 未入库 1 已入库 2 已出库 */
    private Integer storageStatus;

    /** 货架位，如 A-03-12（可空） */
    private String storageLocation;

    /** 入库时间（可空） */
    private LocalDateTime storageTime;

    /** 平台核定售价（可空） */
    private BigDecimal settlePrice;

    /** 抽成比例，百分数（可空） */
    private BigDecimal commissionRate;

    /** 上架后生成的商品 ID（可空） */
    private Long bookId;

    /** 平台收货时间（可空） */
    private LocalDateTime arriveTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 软删除标记 */
    @TableLogic
    private Integer isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getConsignmentNo() {
        return consignmentNo;
    }

    public void setConsignmentNo(String consignmentNo) {
        this.consignmentNo = consignmentNo;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public Integer getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(Integer conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getExpectedPrice() {
        return expectedPrice;
    }

    public void setExpectedPrice(BigDecimal expectedPrice) {
        this.expectedPrice = expectedPrice;
    }

    public String getDefectDesc() {
        return defectDesc;
    }

    public void setDefectDesc(String defectDesc) {
        this.defectDesc = defectDesc;
    }

    public Integer getShipType() {
        return shipType;
    }

    public void setShipType(Integer shipType) {
        this.shipType = shipType;
    }

    public String getTrackingNo() {
        return trackingNo;
    }

    public void setTrackingNo(String trackingNo) {
        this.trackingNo = trackingNo;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Long getAuditAdminId() {
        return auditAdminId;
    }

    public void setAuditAdminId(Long auditAdminId) {
        this.auditAdminId = auditAdminId;
    }

    public LocalDateTime getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(LocalDateTime auditTime) {
        this.auditTime = auditTime;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Integer getQualityStatus() {
        return qualityStatus;
    }

    public void setQualityStatus(Integer qualityStatus) {
        this.qualityStatus = qualityStatus;
    }

    public Long getQualityAdminId() {
        return qualityAdminId;
    }

    public void setQualityAdminId(Long qualityAdminId) {
        this.qualityAdminId = qualityAdminId;
    }

    public LocalDateTime getQualityTime() {
        return qualityTime;
    }

    public void setQualityTime(LocalDateTime qualityTime) {
        this.qualityTime = qualityTime;
    }

    public String getQualityRemark() {
        return qualityRemark;
    }

    public void setQualityRemark(String qualityRemark) {
        this.qualityRemark = qualityRemark;
    }

    public Integer getStorageStatus() {
        return storageStatus;
    }

    public void setStorageStatus(Integer storageStatus) {
        this.storageStatus = storageStatus;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public LocalDateTime getStorageTime() {
        return storageTime;
    }

    public void setStorageTime(LocalDateTime storageTime) {
        this.storageTime = storageTime;
    }

    public BigDecimal getSettlePrice() {
        return settlePrice;
    }

    public void setSettlePrice(BigDecimal settlePrice) {
        this.settlePrice = settlePrice;
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDateTime getArriveTime() {
        return arriveTime;
    }

    public void setArriveTime(LocalDateTime arriveTime) {
        this.arriveTime = arriveTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "Consignment_胡欣怡{id=" + id + ", consignmentNo='" + consignmentNo + "'}";
    }
}
