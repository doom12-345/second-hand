package com.book.resale.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 分页入参基类，所有列表接口统一继承它。
 * <p>
 * 组员用法：自己的查询条件 DTO 继承本类，Controller 参数上加 {@code @Valid}，
 * 然后调 {@link #toPage()} 直接拿到 MyBatis-Plus 的 Page 对象交给 mapper。
 * <pre>
 * public class BookSearchDTO_张慧文 extends PageQuery_胡欣怡 {
 *     private String keyword;
 *     private Integer categoryId;
 * }
 *
 * &#64;GetMapping("/list")
 * public Result_胡欣怡&lt;PageResult_胡欣怡&lt;BookVO&gt;&gt; list(&#64;Valid BookSearchDTO_张慧文 query) { ... }
 * </pre>
 * <p>
 * 为什么不让人各自写 pageNum / pageSize：字段名一旦不统一，前端就要为每个接口
 * 记一套参数名；更麻烦的是有人忘了限制上限，前端传 pageSize=100000 会把库拖死。
 * 这里的上限 200 与 MyBatis-Plus 分页插件的 maxLimit 保持一致，两道保险。
 */
@Schema(description = "分页入参")
public class PageQuery_胡欣怡 {

    /** 页码，从 1 开始。 */
    @Schema(description = "页码，从 1 开始", example = "1")
    @Min(value = 1, message = "页码最小为 1")
    private Integer pageNum = 1;

    /** 每页条数，1~200。 */
    @Schema(description = "每页条数，1~200", example = "10")
    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 200, message = "每页条数最大为 200")
    private Integer pageSize = 10;

    /**
     * 转成 MyBatis-Plus 的 Page 对象。
     * <p>
     * 这里对空值做了兜底：前端传 {@code pageNum=} 空字符串时绑定后为 null，
     * 直接用会抛空指针，所以统一回落默认值。
     */
    public <T> Page<T> toPage() {
        int num = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 200);
        return new Page<>(num, size);
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
}
