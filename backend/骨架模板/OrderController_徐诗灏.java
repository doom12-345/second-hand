package com.book.resale.controller.order;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.PageQuery_胡欣怡;
import com.book.resale.common.PageResult_胡欣怡;
import com.book.resale.common.Result_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 订单与售后模块接口 —— 骨架模板，负责人：徐诗灏。
 * <p>
 * <b>这是模板，不是实现。</b>使用方法见 {@code backend/骨架模板/README_胡欣怡.md}。
 * <p>
 * 四条必须注意的地方：
 * <ol>
 *   <li><b>不提供「创建订单」的 REST 接口</b>。创建入口只有 {@code POST /api/buyer/orders}
 *       （张慧文），内部调你的 {@code OrderService_徐诗灏.createOrder(...)}。
 *       否则会出现两个创建订单接口，行为不一致。</li>
 *   <li><b>状态流转必须走状态机</b>，不能到处 {@code setOrderStatus}。
 *       需求文档 5.3 定义了 0-6 的状态值，每次流转都要校验「当前状态是否允许转成目标状态」，
 *       非法流转返回业务码 1004。这是本模块的核心，也是答辩要讲的重点。</li>
 *   <li><b>库存扣减与释放必须在同一个事务里</b>，且用带条件的 UPDATE 防并发覆盖
 *       （见 README 第四节第 3 条）。</li>
 *   <li><b>确认收货要触发结算单生成</b>：按 order_item 逐行生成 settlement，
 *       抽成比例取寄售单上的 commission_rate。</li>
 * </ol>
 */
@Tag(name = "订单与售后", description = "订单列表详情、支付、状态流转、物流、评价、退款申请")
@RestController
@RequestMapping("/api/order")
public class OrderController_徐诗灏 {

    // ==================== F-ORD-04 列表与详情 ====================

    @Operation(summary = "我的订单列表", description = "按订单状态分页查看；买家和卖家看到的都走这里，靠角色决定查 buyer_id 还是 seller_id")
    @GetMapping("/list")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageOrders(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "订单状态 0-6，见需求文档 5.3") @RequestParam(required = false) Integer orderStatus) {
        throw notImplemented("我的订单列表");
    }

    @Operation(summary = "订单详情", description = "含明细、金额构成（商品/运费/满减/应付）、收货快照、物流信息")
    @GetMapping("/{id}")
    public Result_胡欣怡<Map<String, Object>> detail(@PathVariable Long id) {
        // TODO 徐诗灏：只能查当前用户作为买家或卖家的订单，否则就是越权
        throw notImplemented("订单详情");
    }

    // ==================== F-ORD-02 支付 ====================

    @Operation(summary = "发起支付", description = "仅「待付款」状态可发起，返回支付参数供前端调起支付")
    @PostMapping("/{id}/pay")
    public Result_胡欣怡<Map<String, Object>> pay(@PathVariable Long id) {
        throw notImplemented("发起支付");
    }

    @Operation(summary = "支付回调",
            description = "第三方支付平台服务端回调，不带 JWT。必须在 WebMvcConfig_胡欣怡 白名单里单独加精确路径，"
                    + "并且在本方法内校验签名，不能只靠「没有 token 就别拦」")
    @PostMapping("/pay/callback")
    public Result_胡欣怡<Void> payCallback(@RequestBody Map<String, Object> body) {
        // TODO 徐诗灏：验签 → 幂等判断（同一笔回调可能重复到达）→ 更新 payment_record 与 order_info
        throw notImplemented("支付回调");
    }

    // ==================== F-ORD-05 取消 ====================

    @Operation(summary = "取消订单", description = "仅「待付款」可取消，取消后释放库存")
    @PutMapping("/{id}/cancel")
    public Result_胡欣怡<Void> cancel(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("取消订单");
    }

    // ==================== F-ORD-06 物流 ====================

    @Operation(summary = "查询物流轨迹", description = "返回快递公司、单号、当前状态与轨迹节点列表")
    @GetMapping("/{id}/logistics")
    public Result_胡欣怡<Map<String, Object>> logistics(@PathVariable Long id) {
        throw notImplemented("查询物流轨迹");
    }

    // ==================== F-ORD-07 确认收货 ====================

    @Operation(summary = "确认收货", description = "订单转已完成，同时按明细生成结算单（平台抽成后应付卖家金额）")
    @PutMapping("/{id}/confirm")
    public Result_胡欣怡<Void> confirm(@PathVariable Long id) {
        throw notImplemented("确认收货");
    }

    // ==================== F-ORD-08 评价 ====================

    @Operation(summary = "提交评价", description = "对订单中每本书评分 1-5 星并写文字，支持匿名。一行明细只能评一次")
    @PostMapping("/{id}/reviews")
    public Result_胡欣怡<Long> submitReview(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        // TODO 徐诗灏：写完评价把 order_item.is_reviewed 置 1，防止重复评价
        throw notImplemented("提交评价");
    }

    // ==================== F-ORD-09 退款申请 ====================

    @Operation(summary = "申请退款", description = "选择退款类型（仅退款/退货退款）、原因码，填写说明并上传凭证，生成退款单")
    @PostMapping("/{id}/refunds")
    public Result_胡欣怡<String> applyRefund(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("申请退款");
    }

    @Operation(summary = "我的退款申请列表", description = "查看退款进度：待审核 / 已同意 / 已驳回 / 已退款 / 仲裁中")
    @GetMapping("/refunds")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageRefunds(
            @Valid PageQuery_胡欣怡 query) {
        throw notImplemented("我的退款申请列表");
    }

    /** 骨架专用：未实现时统一抛出可读的业务异常，方便前端看到明确提示而不是 500。 */
    private BusinessException_胡欣怡 notImplemented(String apiName) {
        return new BusinessException_胡欣怡(ResultCode_胡欣怡.SYSTEM_ERROR, "接口尚未实现：" + apiName);
    }
}
