package com.book.resale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.resale.entity.OrderInfo_徐诗灏;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * order_info 表的数据访问接口。继承 BaseMapper 后基础增删改查不用写 SQL。
 * <p>
 * 下面两个自定义查询给定时任务用：找出"超时未付款"和"发货超过 7 天未确认收货"的订单。
 *
 * @author 徐诗灏
 */
@Mapper
public interface OrderInfoMapper_徐诗灏 extends BaseMapper<OrderInfo_徐诗灏> {

    /** 待付款且下单时间早于 deadline 的订单 ID */
    @Select("SELECT id FROM order_info WHERE order_status = 0 AND is_deleted = 0 "
            + "AND create_time < #{deadline} ORDER BY id LIMIT #{limit}")
    List<Long> selectTimeoutUnpaidIds(@Param("deadline") LocalDateTime deadline, @Param("limit") int limit);

    /** 待收货且发货时间早于 deadline 的订单 ID */
    @Select("SELECT id FROM order_info WHERE order_status = 2 AND is_deleted = 0 "
            + "AND ship_time < #{deadline} ORDER BY id LIMIT #{limit}")
    List<Long> selectAutoConfirmIds(@Param("deadline") LocalDateTime deadline, @Param("limit") int limit);
}
