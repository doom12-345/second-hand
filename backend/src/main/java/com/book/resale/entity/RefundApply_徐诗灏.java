package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款申请实体，对应 refund_apply。一条申请对应订单里的一行商品（按行退款）。
 *
 * @author 徐诗灏
 */
@TableName("refund_apply")
public class RefundApply_徐诗灏 {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 退款单号，RF 开头 */
    private String refundNo;

    private Long orderId;

    private Long orderItemId;

    private Long applyUserId;

    /** 1 仅退款 2 退货退款 */
    private Integer refundType;

    /** QUALITY 品相不符 / DAMAGE 破损 / WRONG 发错 / OTHER 其他 */
    private String reasonCode;

    private String refundDesc;

    /** 凭证图片，多张用逗号分隔 */
    private String imageUrls;

    private BigDecimal refundAmount;

    /** 申请状态 0-6，见 RefundStatus_徐诗灏 */
    private Integer applyStatus;

    private Long auditAdminId;

    private LocalDateTime auditTime;

    private String auditRemark;

    /** 1 已进入仲裁（管理员终审） */
    private Integer isArbitration;

    private String returnTrackingNo;

    private LocalDateTime receiveTime;

    private LocalDateTime refundTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public static String typeName(Integer type) {
        if (type == null) {
            return "未知";
        }
        return type == 2 ? "退货退款" : "仅退款";
    }

    public static String reasonName(String code) {
        if (code == null) {
            return "其他";
        }
        return switch (code) {
            case "QUALITY" -> "品相不符";
            case "DAMAGE" -> "破损";
            case "WRONG" -> "发错";
            default -> "其他";
        };
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRefundNo() { return refundNo; }
    public void setRefundNo(String refundNo) { this.refundNo = refundNo; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getOrderItemId() { return orderItemId; }
    public void setOrderItemId(Long orderItemId) { this.orderItemId = orderItemId; }
    public Long getApplyUserId() { return applyUserId; }
    public void setApplyUserId(Long applyUserId) { this.applyUserId = applyUserId; }
    public Integer getRefundType() { return refundType; }
    public void setRefundType(Integer refundType) { this.refundType = refundType; }
    public String getReasonCode() { return reasonCode; }
    public void setReasonCode(String reasonCode) { this.reasonCode = reasonCode; }
    public String getRefundDesc() { return refundDesc; }
    public void setRefundDesc(String refundDesc) { this.refundDesc = refundDesc; }
    public String getImageUrls() { return imageUrls; }
    public void setImageUrls(String imageUrls) { this.imageUrls = imageUrls; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal refundAmount) { this.refundAmount = refundAmount; }
    public Integer getApplyStatus() { return applyStatus; }
    public void setApplyStatus(Integer applyStatus) { this.applyStatus = applyStatus; }
    public Long getAuditAdminId() { return auditAdminId; }
    public void setAuditAdminId(Long auditAdminId) { this.auditAdminId = auditAdminId; }
    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public Integer getIsArbitration() { return isArbitration; }
    public void setIsArbitration(Integer isArbitration) { this.isArbitration = isArbitration; }
    public String getReturnTrackingNo() { return returnTrackingNo; }
    public void setReturnTrackingNo(String returnTrackingNo) { this.returnTrackingNo = returnTrackingNo; }
    public LocalDateTime getReceiveTime() { return receiveTime; }
    public void setReceiveTime(LocalDateTime receiveTime) { this.receiveTime = receiveTime; }
    public LocalDateTime getRefundTime() { return refundTime; }
    public void setRefundTime(LocalDateTime refundTime) { this.refundTime = refundTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
