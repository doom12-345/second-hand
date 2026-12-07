package com.book.resale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.resale.entity.WithdrawApply_胡欣怡;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提现申请表数据访问接口，对应 withdraw_apply 表。
 * <p>
 * 继承 BaseMapper 后单表增删改查、条件构造、分页都不用写 SQL。
 * 需要联表或复杂聚合时，在本接口里加 @Select 注解，或写在 resources/mapper/WithdrawApplyMapper_胡欣怡.xml 中。
 * <p>
 * 注意：手写 SQL 不受 @TableLogic 保护，必须自己带 is_deleted = 0 条件。
 */
@Mapper
public interface WithdrawApplyMapper_胡欣怡 extends BaseMapper<WithdrawApply_胡欣怡> {
}
