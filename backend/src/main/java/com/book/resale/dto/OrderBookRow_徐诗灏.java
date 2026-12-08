package com.book.resale.dto;

import java.math.BigDecimal;

/**
 * 下单时从 book_info 读出来的图书信息（只读快照）。
 * <p>
 * 故意不依赖图书模块的 BookInfo 实体：各人代码合并前互不影响，合并后也可以继续用。
 *
 * @author 徐诗灏
 */
public class OrderBookRow_徐诗灏 {

    private Long id;
    private String title;
    private String isbn;
    private String coverUrl;
    private Integer conditionLevel;
    private BigDecimal salePrice;
    private Integer stock;
    private Long consignmentId;
    private Long sellerId;
    private Integer saleStatus;
    private Integer auditStatus;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public Integer getConditionLevel() { return conditionLevel; }
    public void setConditionLevel(Integer conditionLevel) { this.conditionLevel = conditionLevel; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Long getConsignmentId() { return consignmentId; }
    public void setConsignmentId(Long consignmentId) { this.consignmentId = consignmentId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Integer getSaleStatus() { return saleStatus; }
    public void setSaleStatus(Integer saleStatus) { this.saleStatus = saleStatus; }
    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }
}
