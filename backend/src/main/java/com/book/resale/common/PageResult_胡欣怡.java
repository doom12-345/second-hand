package com.book.resale.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 分页返回体，所有列表接口统一用它包一层。
 * <p>
 * 放在 {@code Result.data} 里，结构是：
 * <pre>
 * { "code": 200, "message": "操作成功",
 *   "data": { "list": [...], "total": 42, "pageNum": 1, "pageSize": 10, "pages": 5, "hasNext": true } }
 * </pre>
 * <p>
 * 为什么要把 IPage 转成自己的类再返回：MyBatis-Plus 的 Page 对象会把
 * {@code orders}、{@code optimizeCountSql}、{@code searchCount} 这些内部字段一起序列化出去，
 * 既难看也暴露实现细节。转一道，前端只拿到真正需要的东西。
 * <p>
 * 组员用法（一条链到底，不写循环）：
 * <pre>
 * Page&lt;BookInfo_胡欣怡&gt; page = query.toPage();
 * bookInfoMapper.selectPage(page, wrapper);
 * return Result_胡欣怡.ok(PageResult_胡欣怡.of(page, this::toVO));
 * </pre>
 *
 * @param <T> 列表元素的类型，通常是 VO
 */
@Schema(description = "分页返回体")
public class PageResult_胡欣怡<T> {

    @Schema(description = "当前页数据")
    private List<T> list = new ArrayList<>();

    @Schema(description = "总记录数")
    private long total;

    @Schema(description = "当前页码")
    private long pageNum;

    @Schema(description = "每页条数")
    private long pageSize;

    @Schema(description = "总页数")
    private long pages;

    @Schema(description = "是否还有下一页")
    private boolean hasNext;

    public PageResult_胡欣怡() {
    }

    /**
     * 直接由 MyBatis-Plus 的 Page 转换，元素类型不变。
     */
    public static <T> PageResult_胡欣怡<T> of(IPage<T> page) {
        return of(page, Function.identity());
    }

    /**
     * 由 Page 转换，同时把实体逐条转成 VO。
     * <p>
     * 用 Function 而不是让人在外面手写循环，是为了避免「忘了转 VO 直接把实体返回」
     * ——那会把 isDeleted、密码密文之类的字段一起吐给前端。
     *
     * @param page    查询结果
     * @param mapper  实体转 VO 的转换函数，通常传 {@code this::toVO}
     */
    public static <E, T> PageResult_胡欣怡<T> of(IPage<E> page, Function<E, T> mapper) {
        PageResult_胡欣怡<T> result = new PageResult_胡欣怡<>();
        List<T> rows = new ArrayList<>(page.getRecords().size());
        for (E record : page.getRecords()) {
            rows.add(mapper.apply(record));
        }
        result.list = rows;
        result.total = page.getTotal();
        result.pageNum = page.getCurrent();
        result.pageSize = page.getSize();
        result.pages = page.getPages();
        result.hasNext = page.getCurrent() < page.getPages();
        return result;
    }

    /**
     * 手工构造：数据已经从别处取来（例如 Redis 缓存里的一次性全量列表）时用这个。
     */
    public static <T> PageResult_胡欣怡<T> of(List<T> list, long total, long pageNum, long pageSize) {
        PageResult_胡欣怡<T> result = new PageResult_胡欣怡<>();
        result.list = list == null ? new ArrayList<>() : list;
        result.total = total;
        result.pageNum = pageNum;
        result.pageSize = pageSize;
        result.pages = pageSize <= 0 ? 0 : (total + pageSize - 1) / pageSize;
        result.hasNext = pageNum < result.pages;
        return result;
    }

    /**
     * 空结果。表格类接口在查询条件不合法时返回它，比返回 null 少一类前端空指针。
     */
    public static <T> PageResult_胡欣怡<T> empty(long pageNum, long pageSize) {
        return of(new ArrayList<>(), 0, pageNum, pageSize);
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getPageNum() {
        return pageNum;
    }

    public void setPageNum(long pageNum) {
        this.pageNum = pageNum;
    }

    public long getPageSize() {
        return pageSize;
    }

    public void setPageSize(long pageSize) {
        this.pageSize = pageSize;
    }

    public long getPages() {
        return pages;
    }

    public void setPages(long pages) {
        this.pages = pages;
    }

    public boolean getHasNext() {
        return hasNext;
    }

    public void setHasNext(boolean hasNext) {
        this.hasNext = hasNext;
    }
}
