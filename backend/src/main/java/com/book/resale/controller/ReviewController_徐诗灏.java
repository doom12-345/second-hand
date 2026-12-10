package com.book.resale.controller;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.dto.ReviewSubmitDTO_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.service.ReviewService_徐诗灏;
import com.book.resale.vo.ReviewVO_徐诗灏;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 评价接口（需求 F-ORD-08）。
 *
 * @author 徐诗灏
 */
@Tag(name = "33 评价", description = "订单评价与图书评价")
@RestController
@RequestMapping("/api/reviews")
public class ReviewController_徐诗灏 {

    private final ReviewService_徐诗灏 reviewService;
    private final LoginUserHolder_徐诗灏 userHolder;

    public ReviewController_徐诗灏(ReviewService_徐诗灏 reviewService, LoginUserHolder_徐诗灏 userHolder) {
        this.reviewService = reviewService;
        this.userHolder = userHolder;
    }

    @Operation(summary = "提交评价", description = "订单完成后，对订单里的书逐本打 1-5 星并写文字，可匿名；一本书只能评价一次")
    @PostMapping("/order/{orderId}")
    public Result_胡欣怡<Void> submit(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewSubmitDTO_徐诗灏 dto) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        reviewService.submit(user.userId(), orderId, dto);
        return Result_胡欣怡.ok("评价成功", null);
    }

    @Operation(summary = "某订单的评价", description = "买家本人或管理员可查看")
    @GetMapping("/order/{orderId}")
    public Result_胡欣怡<List<ReviewVO_徐诗灏>> listByOrder(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long orderId) {
        return Result_胡欣怡.ok(reviewService.listByOrder(orderId, userHolder.resolve(headerUserId, authorization)));
    }

    @Operation(summary = "某本书的评价", description = "公开接口，图书详情页展示；匿名评价只显示\"匿名用户\"")
    @GetMapping
    public Result_胡欣怡<List<ReviewVO_徐诗灏>> listByBook(@RequestParam Long bookId) {
        return Result_胡欣怡.ok(reviewService.listByBook(bookId));
    }
}
