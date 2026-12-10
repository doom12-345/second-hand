package com.book.resale.controller;

import com.book.resale.common.Result_胡欣怡;
import com.book.resale.dto.RefundApplyDTO_徐诗灏;
import com.book.resale.dto.RefundAuditDTO_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.service.RefundService_徐诗灏;
import com.book.resale.vo.RefundVO_徐诗灏;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
 * 售后退款接口（需求 F-ORD-09、F-ORD-10，业务规则 4.6）。
 *
 * @author 徐诗灏
 */
@Tag(name = "32 售后退款", description = "退款申请、平台审核、退货、仲裁")
@RestController
@RequestMapping("/api/refunds")
public class RefundController_徐诗灏 {

    private final RefundService_徐诗灏 refundService;
    private final LoginUserHolder_徐诗灏 userHolder;

    public RefundController_徐诗灏(RefundService_徐诗灏 refundService, LoginUserHolder_徐诗灏 userHolder) {
        this.refundService = refundService;
        this.userHolder = userHolder;
    }

    @Operation(summary = "申请退款", description = "按订单明细行申请。待发货订单为仅退款；已发货 / 已完成（7 天内）订单为退货退款。提交后订单变为退款中")
    @PostMapping
    public Result_胡欣怡<RefundVO_徐诗灏> apply(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody RefundApplyDTO_徐诗灏 dto) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok("申请已提交，等待平台审核", refundService.apply(user.userId(), dto));
    }

    @Operation(summary = "我的退款申请（分页）")
    @GetMapping
    public Result_胡欣怡<Page<RefundVO_徐诗灏>> myRefunds(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "10") long pageSize) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok(refundService.myRefunds(user.userId(), pageNo, pageSize));
    }

    @Operation(summary = "某订单的退款记录", description = "买家本人或管理员可查看")
    @GetMapping("/order/{orderId}")
    public Result_胡欣怡<List<RefundVO_徐诗灏>> listByOrder(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long orderId) {
        return Result_胡欣怡.ok(refundService.listByOrder(orderId, userHolder.resolve(headerUserId, authorization)));
    }

    @Operation(summary = "申请仲裁", description = "平台驳回后，买家可发起一次仲裁，由管理员终审")
    @PostMapping("/{id}/arbitration")
    public Result_胡欣怡<RefundVO_徐诗灏> requestArbitration(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok("已提交仲裁，等待管理员判定", refundService.requestArbitration(id, user.userId()));
    }

    @Operation(summary = "填写退货快递单号", description = "退货退款的申请被同意后，买家寄回图书并填写单号")
    @PostMapping("/{id}/return-tracking")
    public Result_胡欣怡<RefundVO_徐诗灏> fillReturnTracking(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Parameter(description = "退货快递单号", required = true) @RequestParam String trackingNo) {
        LoginUser user = userHolder.resolve(headerUserId, authorization);
        return Result_胡欣怡.ok("退货单号已提交", refundService.fillReturnTracking(id, user.userId(), trackingNo));
    }

    // ---------------- 管理员接口 ----------------

    @Operation(summary = "退款申请列表（管理员）", description = "applyStatus：0 待审核 2 已驳回 3 退货中 5 已完成；arbitrationOnly=true 只看仲裁单")
    @GetMapping("/all")
    public Result_胡欣怡<Page<RefundVO_徐诗灏>> pageForAdmin(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) Integer applyStatus,
            @RequestParam(defaultValue = "false") boolean arbitrationOnly,
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "10") long pageSize) {
        userHolder.resolveAdmin(headerUserId, authorization);
        return Result_胡欣怡.ok(refundService.pageForAdmin(applyStatus, arbitrationOnly, pageNo, pageSize));
    }

    @Operation(summary = "退款初审（管理员）", description = "approve=true：仅退款直接退钱，退货退款进入退货中；approve=false：驳回，订单恢复原状态，买家可申请仲裁")
    @PostMapping("/{id}/audit")
    public Result_胡欣怡<RefundVO_徐诗灏> audit(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody RefundAuditDTO_徐诗灏 dto) {
        LoginUser admin = userHolder.resolveAdmin(headerUserId, authorization);
        return Result_胡欣怡.ok(Boolean.TRUE.equals(dto.approve()) ? "已同意退款" : "已驳回申请",
                refundService.audit(id, dto, admin));
    }

    @Operation(summary = "退款仲裁（管理员）", description = "对进入仲裁的申请作出最终判定，判定后不可再次申诉")
    @PostMapping("/{id}/arbitrate")
    public Result_胡欣怡<RefundVO_徐诗灏> arbitrate(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody RefundAuditDTO_徐诗灏 dto) {
        LoginUser admin = userHolder.resolveAdmin(headerUserId, authorization);
        return Result_胡欣怡.ok(Boolean.TRUE.equals(dto.approve()) ? "仲裁判定：同意退款" : "仲裁判定：驳回",
                refundService.arbitrate(id, dto, admin));
    }

    @Operation(summary = "确认收到退货（管理员）", description = "平台收到买家寄回的图书后调用，执行退款；退货退款的申请在此完成")
    @PostMapping("/{id}/receive")
    public Result_胡欣怡<RefundVO_徐诗灏> confirmReturnReceived(
            @Parameter(description = "用户 ID") @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        LoginUser admin = userHolder.resolveAdmin(headerUserId, authorization);
        return Result_胡欣怡.ok("已收到退货，退款完成", refundService.confirmReturnReceived(id, admin));
    }
}
