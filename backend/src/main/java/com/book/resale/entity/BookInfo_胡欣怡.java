package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 图书商品表实体，对应 book_info 表。
 * <p>
 * 字段与 03-数据库/init_胡欣怡.sql 的 book_info 建表语句一一对应。
 * 改动字段必须同时改 SQL 与需求文档 5.2 数据字典，三处不一致会导致联调时字段对不上。
 * <p>
 * is_deleted 带 @TableLogic：BaseMapper 的查询自动排除已删数据，删除会变成 update。
 * 手写 SQL（@Select 或 XML）不受此保护，必须自己写 is_deleted = 0 条件。
 */
@TableName("book_info")
public class BookInfo_胡欣怡 {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 来源寄售单（可空） */
    private Long consignmentId;

    /** ISBN（可空） */
    private String isbn;

    /** 书名 */
    private String title;

    /** 副标题（可空） */
    private String subtitle;

    /** 作者（可空） */
    private String author;

    /** 译者（可空） */
    private String translator;

    /** 出版社（可空） */
    private String publisher;

    /** 出版日期（可空） */
    private LocalDate publishDate;

    /** 版次，如 第3版（可空） */
    private String edition;

    /** 分类 ID */
    private Integer categoryId;

    /** 原定价（可空） */
    private BigDecimal originalPrice;

    /** 平台售价 */
    private BigDecimal salePrice;

    /** 品相 1-5 */
    private Integer conditionLevel;

    /** 可售库存 */
    private Integer stock;

    /** 已售数量 */
    private Integer soldCount;

    /** 封面图（可空） */
    private String coverUrl;

    /** 内容简介（可空） */
    private String description;

    /** 瑕疵说明（可空） */
    private String defectDesc;

    /** 标签，逗号分隔（可空） */
    private String tags;

    /** 寄售人 */
    private Long sellerId;

    /** 0 待审 1 通过 2 驳回 */
    private Integer auditStatus;

    /** 0 下架 1 在售 2 已锁定 3 已售 */
    private Integer saleStatus;

    /** 驳回原因（可空） */
    private String rejectReason;

    /** 浏览量 */
    private Integer viewCount;

    /** 1 热门，进入 Redis 缓存 */
    private Integer isHot;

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

    public Long getConsignmentId() {
        return consignmentId;
    }

    public void setConsignmentId(Long consignmentId) {
        this.consignmentId = consignmentId;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getTranslator() {
        return translator;
    }

    public void setTranslator(String translator) {
        this.translator = translator;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public LocalDate getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDate publishDate) {
        this.publishDate = publishDate;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(Integer conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getSoldCount() {
        return soldCount;
    }

    public void setSoldCount(Integer soldCount) {
        this.soldCount = soldCount;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDefectDesc() {
        return defectDesc;
    }

    public void setDefectDesc(String defectDesc) {
        this.defectDesc = defectDesc;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Integer getSaleStatus() {
        return saleStatus;
    }

    public void setSaleStatus(Integer saleStatus) {
        this.saleStatus = saleStatus;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getIsHot() {
        return isHot;
    }

    public void setIsHot(Integer isHot) {
        this.isHot = isHot;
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
        return "BookInfo_胡欣怡{id=" + id + ", isbn='" + isbn + "'}";
    }
}
