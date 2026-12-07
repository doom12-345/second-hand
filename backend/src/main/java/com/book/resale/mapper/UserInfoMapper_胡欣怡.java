package com.book.resale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.resale.entity.UserInfo_胡欣怡;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户数据访问接口。
 * <p>
 * 继承 BaseMapper 后，基础的增删改查与分页都不用再写 SQL；
 * 需要联表或复杂条件时，在本接口里用 @Select 注解或写在 resources/mapper/UserInfoMapper_胡欣怡.xml 中。
 */
@Mapper
public interface UserInfoMapper_胡欣怡 extends BaseMapper<UserInfo_胡欣怡> {
}
