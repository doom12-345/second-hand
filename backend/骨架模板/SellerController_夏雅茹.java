package com.book.resale.controller.seller;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.PageQuery_胡欣怡;
import com.book.resale.common.PageResult_胡欣怡;
import com.book.resale.common.Result_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * 卖家寄售模块接口 —— 骨架模板，负责人：夏雅茹。
 * <p>
 * <b>这是模板，不是实现。</b>使用方法见 {@code backend/骨架模板/README_胡欣怡.md}。
 * 每个方法里的 {@code TODO} 替换成你的实现，占位用的 throw 删掉。
 * <p>
 * 三条必须注意的地方：
 * <ol>
 *   <li>本类<b>不要</b>加 {@code @RequireRole_胡欣怡(2)}。拦截器的路径前缀规则
 *       已经把 /api/seller/** 限制为「卖家 或 管理员」，类上再加注解会把管理员挡在外面，
 *       后台就没法代卖家操作了。</li>
 *   <li>所有带 {id} 的接口都要校验数据归属：
 *       {@code seller_id} 必须等于 {@code UserContext_胡欣怡.userId()}，
 *       否则任何一个卖家都能改别人的寄售单。</li>
 *   <li>寄售单状态流转必须校验前置状态（例如只有待审核能取消），
 *       状态值见需求文档 5.3 状态枚举字典。</li>
 * </ol>
 */
@Tag(name = "卖家寄售", description = "扫码识别、寄售申请、寄售管理、收款账户、结算提现")
@RestController
@RequestMapping("/api/seller")
public class SellerController_夏雅茹 {

    // TODO 夏雅茹：注入你自己的 Service
    // private final ConsignmentService_夏雅茹 consignmentService;
    // public SellerController_夏雅茹(ConsignmentService_夏雅茹 consignmentService) {
    //     this.consignmentService = consignmentService;
    // }

    // ==================== F-SELL-01 ISBN 识别 ====================

    @Operation(summary = "ISBN 识别", description = "扫码或手填 ISBN，返回书名/作者/出版社/定价/封面。识别失败返回空对象，由前端转手工录入")
    @GetMapping("/isbn/{isbn}")
    public Result_胡欣怡<Map<String, Object>> recognizeIsbn(
            @Parameter(description = "13 位 ISBN") @PathVariable String isbn) {
        // TODO 夏雅茹：调用第三方图书接口，把结果转成你的 VO 再返回
        throw notImplemented("ISBN 识别");
    }

    // ==================== F-SELL-02 提交寄售申请 ====================

    @Operation(summary = "提交寄售申请", description = "填写品相、期望售价、瑕疵说明并上传实物图，生成寄售单，初始状态为待审核")
    @PostMapping("/consignments")
    public Result_胡欣怡<String> submit(
            // TODO 夏雅茹：把 Map 换成 ConsignmentCreateDTO_夏雅茹，并加 @Valid 与字段校验注解
            @RequestBody Map<String, Object> body) {
        throw notImplemented("提交寄售申请");
    }

    // ==================== F-SELL-03 我的寄售单列表 ====================

    @Operation(summary = "我的寄售单列表", description = "按状态筛选分页查看本人寄售单")
    @GetMapping("/consignments")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageMine(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "业务总状态 0-9，不传为全部") @RequestParam(required = false) Integer status) {
        throw notImplemented("我的寄售单列表");
    }

    // ==================== F-SELL-04 寄售单详情 ====================

    @Operation(summary = "寄售单详情", description = "含审核结论、质检说明、驳回原因等完整流转信息")
    @GetMapping("/consignments/{id}")
    public Result_胡欣怡<Map<String, Object>> detail(@PathVariable Long id) {
        // TODO 夏雅茹：查出后先校验 seller_id 是否属于当前登录用户
        throw notImplemented("寄售单详情");
    }

    // ==================== F-SELL-05 寄送登记 ====================

    @Operation(summary = "寄送登记", description = "卖家填写寄出的快递公司与快递单号，仅审核通过且未收货的寄售单可登记")
    @PutMapping("/consignments/{id}/shipping")
    public Result_胡欣怡<Void> registerShipping(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        throw notImplemented("寄送登记");
    }

    // ==================== F-SELL-09 取消寄售单 ====================

    @Operation(summary = "取消寄售单", description = "仅「待审核」状态可由卖家主动取消，其他状态返回业务码 1004")
    @PutMapping("/consignments/{id}/cancel")
    public Result_胡欣怡<Void> cancel(@PathVariable Long id) {
        throw notImplemented("取消寄售单");
    }

    // ==================== F-SELL-06 收款账户 ====================

    @Operation(summary = "收款账户列表", description = "返回当前卖家的银行卡/支付宝账户，账号字段需脱敏展示")
    @GetMapping("/bank-accounts")
    public Result_胡欣怡<Object> listBankAccounts() {
        // TODO 夏雅茹：返回 VO 时对 account_no 脱敏（如 6222****1234），不要原样返回
        throw notImplemented("收款账户列表");
    }

    @Operation(summary = "绑定收款账户", description = "开户人姓名必须与实名认证一致，账户号加密后入库")
    @PostMapping("/bank-accounts")
    public Result_胡欣怡<Long> bindBankAccount(@RequestBody Map<String, Object> body) {
        throw notImplemented("绑定收款账户");
    }

    @Operation(summary = "设为默认收款账户", description = "同一卖家只能有一个默认账户，设置时把其余账户的 is_default 置 0")
    @PutMapping("/bank-accounts/{id}/default")
    public Result_胡欣怡<Void> setDefaultBankAccount(@PathVariable Long id) {
        throw notImplemented("设为默认收款账户");
    }

    @Operation(summary = "解绑收款账户", description = "有未完成的提现申请时不允许解绑")
    @DeleteMapping("/bank-accounts/{id}")
    public Result_胡欣怡<Void> unbindBankAccount(@PathVariable Long id) {
        throw notImplemented("解绑收款账户");
    }

    // ==================== F-SELL-07 收益/结算明细 ====================

    @Operation(summary = "结算明细列表", description = "查看已售书籍的售价、抽成、应付卖家金额与结算状态")
    @GetMapping("/settlements")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageSettlements(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "0 待结算 1 已结算 2 已提现") @RequestParam(required = false) Integer settleStatus) {
        throw notImplemented("结算明细列表");
    }

    // ==================== F-SELL-08 提现 ====================

    @Operation(summary = "发起提现申请", description = "可提现金额 = 已结算总额 - 已申请中的提现金额 - 已提现总额，超出时返回业务码 1004")
    @PostMapping("/withdrawals")
    public Result_胡欣怡<String> applyWithdraw(@RequestBody Map<String, Object> body) {
        throw notImplemented("发起提现申请");
    }

    @Operation(summary = "提现记录列表", description = "查看提现进度：待审核 / 审核通过 / 已打款 / 驳回 / 已取消")
    @GetMapping("/withdrawals")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageWithdrawals(
            @Valid PageQuery_胡欣怡 query) {
        throw notImplemented("提现记录列表");
    }

    /** 骨架专用：未实现时统一抛出可读的业务异常，方便前端看到明确提示而不是 500。 */
    private BusinessException_胡欣怡 notImplemented(String apiName) {
        return new BusinessException_胡欣怡(ResultCode_胡欣怡.SYSTEM_ERROR, "接口尚未实现：" + apiName);
    }
}
