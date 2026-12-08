package com.book.resale.mapper;

import com.book.resale.dto.OrderBookRow_徐诗灏;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单模块用到的"别人模块的表"的只读 / 少量写访问。
 * <p>
 * 涉及的表：book_info（图书，扣减 / 恢复库存）、user_address（收货地址快照）、
 * cart_item（从购物车结算）、consignment（读取抽成比例）。
 * <p>
 * 扣库存用一条带条件的 UPDATE（stock >= 购买数量 才更新），受影响行数为 0 就说明库存不足，
 * 这样两个人同时买最后一本时也不会超卖。
 *
 * @author 徐诗灏
 */
@Mapper
public interface OrderExternalMapper_徐诗灏 {

    @Select("SELECT id, title, isbn, cover_url, condition_level, sale_price, stock, "
            + "consignment_id, seller_id, sale_status, audit_status "
            + "FROM book_info WHERE id = #{id} AND is_deleted = 0")
    OrderBookRow_徐诗灏 selectBook(@Param("id") Long id);

    /** 扣库存：库存足够才更新，返回受影响行数（0 = 库存不足） */
    @Update("UPDATE book_info SET stock = stock - #{quantity}, sold_count = sold_count + #{quantity} "
            + "WHERE id = #{id} AND is_deleted = 0 AND audit_status = 1 AND sale_status = 1 "
            + "AND stock >= #{quantity}")
    int deductStock(@Param("id") Long id, @Param("quantity") int quantity);

    /** 库存扣到 0 的图书标记为"已售" */
    @Update("UPDATE book_info SET sale_status = 3 WHERE id = #{id} AND stock <= 0")
    int markSoldOut(@Param("id") Long id);

    /** 恢复库存（取消订单或退款成功时），已售的图书重新变为在售 */
    @Update("UPDATE book_info SET stock = stock + #{quantity}, "
            + "sold_count = GREATEST(sold_count - #{quantity}, 0), "
            + "sale_status = CASE WHEN sale_status = 3 AND stock + #{quantity} > 0 THEN 1 ELSE sale_status END "
            + "WHERE id = #{id}")
    int releaseStock(@Param("id") Long id, @Param("quantity") int quantity);

    @Select("SELECT receiver_name, receiver_phone, CONCAT(province, city, district, detail_address) AS full_address "
            + "FROM user_address WHERE id = #{id} AND user_id = #{userId} AND is_deleted = 0")
    Map<String, Object> selectAddress(@Param("id") Long id, @Param("userId") Long userId);

    /** 购物车里已勾选的商品（book_id、quantity） */
    @Select("SELECT book_id, quantity FROM cart_item WHERE user_id = #{userId} AND checked = 1 ORDER BY id")
    List<Map<String, Object>> selectCheckedCart(@Param("userId") Long userId);

    /** 下单成功后清空购物车里已勾选的商品 */
    @Delete("DELETE FROM cart_item WHERE user_id = #{userId} AND checked = 1")
    int clearCheckedCart(@Param("userId") Long userId);

    /** 寄售单上的抽成比例（百分数） */
    @Select("SELECT commission_rate FROM consignment WHERE id = #{id} AND is_deleted = 0")
    BigDecimal selectCommissionRate(@Param("id") Long id);
}
