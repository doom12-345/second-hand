package com.book.resale.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * 首页热门图书展示对象。
 * <p>
 * 只暴露买家需要看的字段。<b>刻意不包含</b> sellerId、consignmentId、auditStatus、
 * rejectReason 这些内部字段 —— 首页是公开接口，不该把卖家与审核信息带出去。
 * 这也是为什么要用专门的 VO，而不是直接把实体返回。
 */
@Schema(description = "首页热门图书")
public class HotBookVO_胡欣怡 {

    @Schema(description = "图书 ID", example = "6")
    private Long id;

    @Schema(description = "书名", example = "Python 编程从入门到实践")
    private String title;

    @Schema(description = "作者", example = "Eric Matthes")
    private String author;

    @Schema(description = "分类 ID", example = "4")
    private Integer categoryId;

    @Schema(description = "分类名称", example = "计算机与互联网")
    private String categoryName;

    @Schema(description = "售价（元）", example = "38.00")
    private BigDecimal salePrice;

    @Schema(description = "封面图地址")
    private String coverUrl;

    @Schema(description = "品相 1-5，5 为最新", example = "4")
    private Integer conditionLevel;

    @Schema(description = "浏览量，热门排序依据", example = "623")
    private Integer viewCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public Integer getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(Integer conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
}
