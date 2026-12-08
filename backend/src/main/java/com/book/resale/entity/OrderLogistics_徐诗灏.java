package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 物流信息实体，对应 order_logistics。一个订单一条，发货时创建。
 * <p>
 * traceDetail 是 JSON 数组字符串，形如 [{"time":"...","status":1,"content":"..."}]，
 * 解析与拼装在 Service 里做，前端拿到的是数组。
 *
 * @author 徐诗灏
 */
@TableName("order_logistics")
public class OrderLogistics_徐诗灏 {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String expressCompany;

    private String trackingNo;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    /** 0 待揽收 1 运输中 2 派送中 3 已签收 4 异常 */
    private Integer logisticsStatus;

    private String traceDetail;

    private LocalDateTime shipTime;

    private LocalDateTime receiveTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public static String statusName(Integer status) {
        if (status == null) {
            return "未知";
        }
        return switch (status) {
            case 0 -> "待揽收";
            case 1 -> "运输中";
            case 2 -> "派送中";
            case 3 -> "已签收";
            case 4 -> "异常";
            default -> "未知";
        };
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getExpressCompany() { return expressCompany; }
    public void setExpressCompany(String expressCompany) { this.expressCompany = expressCompany; }
    public String getTrackingNo() { return trackingNo; }
    public void setTrackingNo(String trackingNo) { this.trackingNo = trackingNo; }
    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }
    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }
    public Integer getLogisticsStatus() { return logisticsStatus; }
    public void setLogisticsStatus(Integer logisticsStatus) { this.logisticsStatus = logisticsStatus; }
    public String getTraceDetail() { return traceDetail; }
    public void setTraceDetail(String traceDetail) { this.traceDetail = traceDetail; }
    public LocalDateTime getShipTime() { return shipTime; }
    public void setShipTime(LocalDateTime shipTime) { this.shipTime = shipTime; }
    public LocalDateTime getReceiveTime() { return receiveTime; }
    public void setReceiveTime(LocalDateTime receiveTime) { this.receiveTime = receiveTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
