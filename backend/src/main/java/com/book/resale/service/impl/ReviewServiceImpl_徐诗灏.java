package com.book.resale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.common.enums.OrderStatus_徐诗灏;
import com.book.resale.common.enums.RefundStatus_徐诗灏;
import com.book.resale.dto.ReviewSubmitDTO_徐诗灏;
import com.book.resale.entity.OrderInfo_徐诗灏;
import com.book.resale.entity.OrderItem_徐诗灏;
import com.book.resale.entity.RefundApply_徐诗灏;
import com.book.resale.entity.Review_徐诗灏;
import com.book.resale.entity.UserInfo_胡欣怡;
import com.book.resale.mapper.OrderItemMapper_徐诗灏;
import com.book.resale.mapper.RefundApplyMapper_徐诗灏;
import com.book.resale.mapper.ReviewMapper_徐诗灏;
import com.book.resale.mapper.UserInfoMapper_胡欣怡;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.service.OrderService_徐诗灏;
import com.book.resale.service.ReviewService_徐诗灏;
import com.book.resale.vo.RefundVO_徐诗灏;
import com.book.resale.vo.ReviewVO_徐诗灏;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 评价业务实现。
 * <p>
 * 规则：订单必须是"已完成"；一行商品只能评价一次；已退款成功的商品不能评价。
 * 一行一条评价靠 review.order_item_id 的唯一索引兜底，重复提交会直接报错。
 *
 * @author 徐诗灏
 */
@Service
public class ReviewServiceImpl_徐诗灏 implements ReviewService_徐诗灏 {

    private static final String ANONYMOUS_NAME = "匿名用户";

    private final ReviewMapper_徐诗灏 reviewMapper;
    private final OrderItemMapper_徐诗灏 orderItemMapper;
    private final RefundApplyMapper_徐诗灏 refundApplyMapper;
    private final UserInfoMapper_胡欣怡 userInfoMapper;
    private final OrderService_徐诗灏 orderService;

    public ReviewServiceImpl_徐诗灏(ReviewMapper_徐诗灏 reviewMapper, OrderItemMapper_徐诗灏 orderItemMapper,
                                    RefundApplyMapper_徐诗灏 refundApplyMapper, UserInfoMapper_胡欣怡 userInfoMapper,
                                    OrderService_徐诗灏 orderService) {
        this.reviewMapper = reviewMapper;
        this.orderItemMapper = orderItemMapper;
        this.refundApplyMapper = refundApplyMapper;
        this.userInfoMapper = userInfoMapper;
        this.orderService = orderService;
    }

    @Override
    @Transactional
    public void submit(Long buyerId, Long orderId, ReviewSubmitDTO_徐诗灏 dto) {
        OrderInfo_徐诗灏 order = orderService.getOrder(orderId);
        if (!buyerId.equals(order.getBuyerId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "只能评价自己的订单");
        }
        if (OrderStatus_徐诗灏.of(order.getOrderStatus()) != OrderStatus_徐诗灏.FINISHED) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "订单完成后才能评价");
        }
        Map<Long, OrderItem_徐诗灏> items = new HashMap<>();
        for (OrderItem_徐诗灏 item : orderService.items(orderId)) {
            items.put(item.getId(), item);
        }
        Set<Long> refundedItems = new HashSet<>();
        for (RefundApply_徐诗灏 refund : refundApplyMapper.selectList(new LambdaQueryWrapper<RefundApply_徐诗灏>()
                .eq(RefundApply_徐诗灏::getOrderId, orderId)
                .eq(RefundApply_徐诗灏::getApplyStatus, RefundStatus_徐诗灏.COMPLETED.getCode()))) {
            refundedItems.add(refund.getOrderItemId());
        }

        LocalDateTime now = LocalDateTime.now();
        Set<Long> seen = new HashSet<>();
        for (ReviewSubmitDTO_徐诗灏.Item input : dto.reviews()) {
            OrderItem_徐诗灏 item = items.get(input.orderItemId());
            if (item == null) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "订单里没有这条商品，不能评价");
            }
            if (!seen.add(item.getId())) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.PARAM_ERROR, "同一本书不能重复评价");
            }
            if (Integer.valueOf(1).equals(item.getIsReviewed())) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "《" + item.getBookTitle() + "》已评价过");
            }
            if (refundedItems.contains(item.getId())) {
                throw new BusinessException_胡欣怡(ResultCode_胡欣怡.STATUS_NOT_ALLOWED, "《" + item.getBookTitle() + "》已退款，不能评价");
            }
            Review_徐诗灏 review = new Review_徐诗灏();
            review.setOrderId(orderId);
            review.setOrderItemId(item.getId());
            review.setBookId(item.getBookId());
            review.setUserId(buyerId);
            review.setRating(input.rating());
            review.setContent(input.content());
            review.setImageUrls(input.imageUrls());
            review.setIsAnonymous(dto.isAnonymous() ? 1 : 0);
            review.setStatus(1);
            review.setCreateTime(now);
            reviewMapper.insert(review);

            item.setIsReviewed(1);
            orderItemMapper.updateById(item);
        }
    }

    @Override
    public List<ReviewVO_徐诗灏> listByOrder(Long orderId, LoginUser user) {
        OrderInfo_徐诗灏 order = orderService.getOrder(orderId);
        if (!user.isAdmin() && !user.userId().equals(order.getBuyerId())) {
            throw new BusinessException_胡欣怡(ResultCode_胡欣怡.FORBIDDEN, "无权查看他人的评价");
        }
        return toVOs(reviewMapper.selectList(new LambdaQueryWrapper<Review_徐诗灏>()
                .eq(Review_徐诗灏::getOrderId, orderId)
                .orderByDesc(Review_徐诗灏::getId)));
    }

    @Override
    public List<ReviewVO_徐诗灏> listByBook(Long bookId) {
        return toVOs(reviewMapper.selectList(new LambdaQueryWrapper<Review_徐诗灏>()
                .eq(Review_徐诗灏::getBookId, bookId)
                .eq(Review_徐诗灏::getStatus, 1)
                .orderByDesc(Review_徐诗灏::getId)
                .last("LIMIT 200")));
    }

    /** 补上评价人昵称；匿名的统一显示"匿名用户" */
    private List<ReviewVO_徐诗灏> toVOs(List<Review_徐诗灏> reviews) {
        if (reviews.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = reviews.stream().map(Review_徐诗灏::getUserId).distinct().toList();
        Map<Long, String> nicknames = new HashMap<>();
        for (UserInfo_胡欣怡 user : userInfoMapper.selectBatchIds(userIds)) {
            nicknames.put(user.getId(), user.getNickname() == null || user.getNickname().isBlank()
                    ? user.getUsername() : user.getNickname());
        }
        List<ReviewVO_徐诗灏> result = new ArrayList<>();
        for (Review_徐诗灏 review : reviews) {
            boolean anonymous = Integer.valueOf(1).equals(review.getIsAnonymous());
            result.add(new ReviewVO_徐诗灏(
                    review.getId(), review.getOrderId(), review.getOrderItemId(), review.getBookId(),
                    review.getRating(), review.getContent(), RefundVO_徐诗灏.split(review.getImageUrls()),
                    review.getIsAnonymous(),
                    anonymous ? ANONYMOUS_NAME : nicknames.getOrDefault(review.getUserId(), "用户"),
                    review.getReplyContent(), review.getCreateTime()));
        }
        return result;
    }
}
