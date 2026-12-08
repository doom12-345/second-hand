package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付流水实体，对应 payment_record。
 * <p>
 * payStatus：0 待支付 1 成功 2 失败 3 已退款。refundAmount 记录这一单累计退了多少钱，
 * 部分退款时 payStatus 仍是 1，全部退款后才变 3。
 *
 * @author 徐诗灏
 */
@TableName("payment_record")
public class PaymentRecord_徐诗灏 {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String orderNo;

    /** 平台支付流水号，PAY 开头 */
    private String payNo;

    /** 1 微信 2 支付宝 3 余额 */
    private Integer payType;

    private BigDecimal payAmount;

    /** 0 待支付 1 成功 2 失败 3 已退款 */
    private Integer payStatus;

    /** 第三方交易号（模拟支付时由回调方传入） */
    private String tradeNo;

    private BigDecimal refundAmount;

    private LocalDateTime payTime;

    private LocalDateTime callbackTime;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getPayNo() { return payNo; }
    public void setPayNo(String payNo) { this.payNo = payNo; }
    public Integer getPayType() { return payType; }
    public void setPayType(Integer payType) { this.payType = payType; }
    public BigDecimal getPayAmount() { return payAmount; }
    public void setPayAmount(BigDecimal payAmount) { this.payAmount = payAmount; }
    public Integer getPayStatus() { return payStatus; }
    public void setPayStatus(Integer payStatus) { this.payStatus = payStatus; }
    public String getTradeNo() { return tradeNo; }
    public void setTradeNo(String tradeNo) { this.tradeNo = tradeNo; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public LocalDateTime getPayTime() { return payTime; }
    public void setPayTime(LocalDateTime payTime) { this.payTime = payTime; }
    public LocalDateTime getCallbackTime() { return callbackTime; }
    public void setCallbackTime(LocalDateTime callbackTime) { this.callbackTime = callbackTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
