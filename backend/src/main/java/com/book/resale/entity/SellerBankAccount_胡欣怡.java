package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.book.resale.security.SensitiveTypeHandler_胡欣怡;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

/**
 * 卖家收款账户表实体，对应 seller_bank_account 表。
 * <p>
 * 字段与 03-数据库/init_胡欣怡.sql 的 seller_bank_account 建表语句一一对应。
 * 改动字段必须同时改 SQL 与需求文档 5.2 数据字典，三处不一致会导致联调时字段对不上。
 * <p>
 * is_deleted 带 @TableLogic：BaseMapper 的查询自动排除已删数据，删除会变成 update。
 * 手写 SQL（@Select 或 XML）不受此保护，必须自己写 is_deleted = 0 条件。
 */
@TableName(value = "seller_bank_account", autoResultMap = true)
public class SellerBankAccount_胡欣怡 {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属卖家 */
    private Long userId;

    /** 1 银行卡 2 支付宝 3 微信 */
    private Integer accountType;

    /** 开户人姓名，须与实名一致 */
    private String accountName;

    /**
     * 收款账号：库里存 AES 密文，读出来自动解密，接口不返回。
     * 需要给卖家展示时用 MaskUtil_胡欣怡.maskBankAccount()，只给尾号。
     */
    @JsonIgnore
    @TableField(typeHandler = SensitiveTypeHandler_胡欣怡.class)
    private String accountNo;

    /** 开户银行（可空） */
    private String bankName;

    /** 开户支行（可空） */
    private String branchName;

    /** 1 默认收款账户 */
    private Integer isDefault;

    /** 0 未认证 1 已认证 2 认证失败 */
    private Integer verifyStatus;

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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getAccountType() {
        return accountType;
    }

    public void setAccountType(Integer accountType) {
        this.accountType = accountType;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }

    public Integer getVerifyStatus() {
        return verifyStatus;
    }

    public void setVerifyStatus(Integer verifyStatus) {
        this.verifyStatus = verifyStatus;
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
        return "SellerBankAccount_胡欣怡{id=" + id + ", accountName='" + accountName + "'}";
    }
}
