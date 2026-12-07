package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 审核操作日志表实体，对应 admin_audit_log 表。
 * <p>
 * 字段与 03-数据库/init_胡欣怡.sql 的 admin_audit_log 建表语句一一对应。
 * 改动字段必须同时改 SQL 与需求文档 5.2 数据字典，三处不一致会导致联调时字段对不上。
 */
@TableName("admin_audit_log")
public class AdminAuditLog_胡欣怡 {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人 ID */
    private Long adminId;

    /** 操作人姓名，冗余便于追溯 */
    private String adminName;

    /** 1 寄售审核 2 质检 3 售后仲裁 4 提现审核 5 用户管理 6 商品管理 */
    private Integer bizType;

    /** 业务主键 */
    private Long bizId;

    /** 业务单号（可空） */
    private String bizNo;

    /** 操作动作，如 审核通过/驳回 */
    private String action;

    /** 变更前状态值（可空） */
    private Integer beforeStatus;

    /** 变更后状态值（可空） */
    private Integer afterStatus;

    /** 操作说明（可空） */
    private String remark;

    /** 操作 IP（可空） */
    private String ip;

    /** 操作时间 */
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }

    public Integer getBizType() {
        return bizType;
    }

    public void setBizType(Integer bizType) {
        this.bizType = bizType;
    }

    public Long getBizId() {
        return bizId;
    }

    public void setBizId(Long bizId) {
        this.bizId = bizId;
    }

    public String getBizNo() {
        return bizNo;
    }

    public void setBizNo(String bizNo) {
        this.bizNo = bizNo;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Integer getBeforeStatus() {
        return beforeStatus;
    }

    public void setBeforeStatus(Integer beforeStatus) {
        this.beforeStatus = beforeStatus;
    }

    public Integer getAfterStatus() {
        return afterStatus;
    }

    public void setAfterStatus(Integer afterStatus) {
        this.afterStatus = afterStatus;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "AdminAuditLog_胡欣怡{id=" + id + ", adminName='" + adminName + "'}";
    }
}
