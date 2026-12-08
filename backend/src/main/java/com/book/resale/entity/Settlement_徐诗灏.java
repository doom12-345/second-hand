package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单实体，对应 settlement。买家确认收货后，按订单明细逐行生成。
 * <p>
 * 平台抽成 commissionAmount = 成交金额 × 抽成比例；应付卖家 settleAmount = 成交金额 − 抽成。
 *
 * @author 徐诗灏
 */
@TableName("settlement")
public class Settlement_徐诗灏 {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 结算单号，ST 开头 */
    private String settlementNo;

    private Long sellerId;

    private Long consignmentId;

    private Long orderId;

    private Long orderItemId;

    private BigDecimal salePrice;

    /** 抽成比例，百分数，如 20.00 表示 20% */
    private BigDecimal commissionRate;

    private BigDecimal commissionAmount;

    private BigDecimal settleAmount;

    /** 0 待结算 1 已结算 2 已提现 */
    private Integer settleStatus;

    private LocalDateTime settleTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSettlementNo() { return settlementNo; }
    public void setSettlementNo(String settlementNo) { this.settlementNo = settlementNo; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Long getConsignmentId() { return consignmentId; }
    public void setConsignmentId(Long consignmentId) { this.consignmentId = consignmentId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }
    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }
    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }
    public BigDecimal getCommissionAmount() { return commissionAmount; }
    public void setCommissionAmount(BigDecimal commissionAmount) { this.commissionAmount = commissionAmount; }
    public BigDecimal getSettleAmount() { return settleAmount; }
    public void setSettleAmount(BigDecimal settleAmount) { this.settleAmount = settleAmount; }
    public Integer getSettleStatus() { return settleStatus; }
    public void setSettleStatus(Integer settleStatus) { this.settleStatus = settleStatus; }
    public LocalDateTime getSettleTime() { return settleTime; }
    public void setSettleTime(LocalDateTime settleTime) { this.settleTime = settleTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
