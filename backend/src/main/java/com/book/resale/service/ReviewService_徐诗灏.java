package com.book.resale.service;

import com.book.resale.dto.ReviewSubmitDTO_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.vo.ReviewVO_徐诗灏;

import java.util.List;

/**
 * 评价业务接口（需求 F-ORD-08）。
 *
 * @author 徐诗灏
 */
public interface ReviewService_徐诗灏 {

    /** 买家对已完成的订单提交评价（可一次评价多本书，支持匿名） */
    void submit(Long buyerId, Long orderId, ReviewSubmitDTO_徐诗灏 dto);

    /** 某个订单下的评价（买家本人或管理员可看） */
    List<ReviewVO_徐诗灏> listByOrder(Long orderId, LoginUser user);

    /** 某本书的公开评价（图书详情页用） */
    List<ReviewVO_徐诗灏> listByBook(Long bookId);
}
