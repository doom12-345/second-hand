package com.book.resale.mapper;

import com.book.resale.vo.HotBookVO_胡欣怡;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 图书数据访问接口。
 * <p>
 * 现阶段只有首页热门列表一个查询，所以没有继承 BaseMapper（BookInfo 实体由卖家图书模块补，
 * 那时再改成 {@code extends BaseMapper<BookInfo>}）。
 * <p>
 * <b>注意</b>：MyBatis-Plus 的逻辑删除（is_deleted = 0）只对 BaseMapper 自带方法生效，
 * 手写 SQL 必须自己带上删除条件，否则会把已删除的书查出来。下面这条 SQL 已显式处理。
 */
@Mapper
public interface BookInfoMapper_胡欣怡 {

    /**
     * 查询热门图书（买家可见：审核通过 + 在售 + 未删除），按浏览量倒序。
     * <p>
     * 联查分类名是为了少一次往返：如果先查图书再逐条查分类，10 条就是 11 次查询，
     * 缓存未命中时会明显变慢。这条 SQL 只在缓存未命中时执行。
     */
    @Select("""
            SELECT b.id,
                   b.title,
                   b.author,
                   b.category_id,
                   c.name AS category_name,
                   b.sale_price,
                   b.cover_url,
                   b.condition_level,
                   b.view_count
              FROM book_info b
              LEFT JOIN book_category c ON c.id = b.category_id AND c.is_deleted = 0
             WHERE b.is_deleted = 0
               AND b.audit_status = 1
               AND b.sale_status = 1
               AND b.is_hot = 1
             ORDER BY b.view_count DESC, b.id DESC
             LIMIT #{limit}
            """)
    List<HotBookVO_胡欣怡> selectHotBooks(@Param("limit") int limit);
}
