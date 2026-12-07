package com.book.resale.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

/**
 * 图书分类表实体，对应 book_category 表。
 * <p>
 * 字段与 03-数据库/init_胡欣怡.sql 的 book_category 建表语句一一对应。
 * 改动字段必须同时改 SQL 与需求文档 5.2 数据字典，三处不一致会导致联调时字段对不上。
 * <p>
 * is_deleted 带 @TableLogic：BaseMapper 的查询自动排除已删数据，删除会变成 update。
 * 手写 SQL（@Select 或 XML）不受此保护，必须自己写 is_deleted = 0 条件。
 */
@TableName("book_category")
public class BookCategory_胡欣怡 {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 父分类，0 表示一级分类 */
    private Integer parentId;

    /** 分类名称 */
    private String name;

    /** 层级，1 或 2 */
    private Integer level;

    /** 排序值，越小越靠前 */
    private Integer sort;

    /** 分类图标（可空） */
    private String iconUrl;

    /** 1 显示 0 隐藏 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 软删除标记 */
    @TableLogic
    private Integer isDeleted;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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
        return "BookCategory_胡欣怡{id=" + id + ", name='" + name + "'}";
    }
}
