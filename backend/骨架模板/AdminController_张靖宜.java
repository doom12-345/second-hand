package com.book.resale.controller.admin;

import com.book.resale.common.BusinessException_胡欣怡;
import com.book.resale.common.PageQuery_胡欣怡;
import com.book.resale.common.PageResult_胡欣怡;
import com.book.resale.common.Result_胡欣怡;
import com.book.resale.common.ResultCode_胡欣怡;
import com.book.resale.security.RequireRole_胡欣怡;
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
 * 管理员后台模块接口 —— 骨架模板，负责人：张靖宜。
 * <p>
 * <b>这是模板，不是实现。</b>使用方法见 {@code backend/骨架模板/README_胡欣怡.md}。
 * <p>
 * 两条必须注意的地方：
 * <ol>
 *   <li>本类<b>不需要</b>写 {@code @RequireRole_胡欣怡(3)}——拦截器的路径前缀规则
 *       已经把 /api/admin/** 限制为仅管理员。这里加上是为了双重保险，也可以留着。</li>
 *   <li><b>每个写操作都要写一条 admin_audit_log</b>（F-ADM-11）。
 *       审核、质检、仲裁、提现、禁用账号，全部要留痕：谁、什么时候、对哪条数据、
 *       从什么状态改到什么状态。这是需求文档里明确的「可追溯」要求，
 *       也是答辩时最能说明「管理中枢」价值的一点。建议写一个统一的
 *       {@code AuditLogService_张靖宜.record(bizType, bizId, action, before, after, remark)}，
 *       所有写接口调一次，不要各写各的。</li>
 * </ol>
 */
@Tag(name = "管理员后台", description = "数据看板、用户管理、寄售审核、仓储质检、图书定价、商品管理、售后仲裁、提现审核、分类、操作日志")
@RestController
@RequestMapping("/api/admin")
@RequireRole_胡欣怡(3)
public class AdminController_张靖宜 {

    // ==================== F-ADM-02 数据看板 ====================

    @Operation(summary = "数据看板", description = "今日订单数、今日成交额、待审核寄售数、待处理售后数、在售库存总量")
    @GetMapping("/dashboard")
    public Result_胡欣怡<Map<String, Object>> dashboard() {
        // 建议用一条带 COUNT/CASE WHEN 的 SQL 一次查完，不要五个接口各查一次
        throw notImplemented("数据看板");
    }

    // ==================== F-ADM-03 用户管理 ====================

    @Operation(summary = "用户列表", description = "按角色、状态、关键词分页查询；实名信息需脱敏")
    @GetMapping("/users")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageUsers(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "1 买家 2 卖家 3 管理员") @RequestParam(required = false) Integer role,
            @Parameter(description = "1 正常 0 禁用 2 待审核") @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        throw notImplemented("用户列表");
    }

    @Operation(summary = "启用/禁用账号", description = "禁用后该用户已签发的 token 仍在有效期内，如需立即失效需引入 token 黑名单")
    @PutMapping("/users/{id}/status")
    public Result_胡欣怡<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("启用/禁用账号");
    }

    // ==================== F-ADM-04 寄售审核 ====================

    @Operation(summary = "寄售单列表", description = "按审核状态筛选待审寄售申请")
    @GetMapping("/consignments")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageConsignments(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "0 待审核 1 通过 2 驳回") @RequestParam(required = false) Integer auditStatus) {
        throw notImplemented("寄售单列表");
    }

    @Operation(summary = "寄售审核", description = "通过或驳回（驳回必须填原因）。审核结论写入 consignment 并记审计日志")
    @PutMapping("/consignments/{id}/audit")
    public Result_胡欣怡<Void> auditConsignment(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("寄售审核");
    }

    // ==================== F-ADM-05 仓储质检 ====================

    @Operation(summary = "收货登记", description = "平台收到卖家寄来的书，记录 arrive_time")
    @PutMapping("/consignments/{id}/receive")
    public Result_胡欣怡<Void> receive(@PathVariable Long id) {
        throw notImplemented("收货登记");
    }

    @Operation(summary = "质检核验", description = "合格/不合格，记录质检说明；不合格的寄售单走拒收退回")
    @PutMapping("/consignments/{id}/quality")
    public Result_胡欣怡<Void> qualityCheck(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("质检核验");
    }

    @Operation(summary = "分配货位入库", description = "填写货架位（如 A-03-12），入库后 storage_status 置 1")
    @PutMapping("/consignments/{id}/storage")
    public Result_胡欣怡<Void> storage(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("分配货位入库");
    }

    // ==================== F-ADM-06 定价上架 ====================

    @Operation(summary = "定价并生成商品", description = "质检通过后核定售价与抽成比例，生成 book_info 记录并上架，回写 consignment.book_id")
    @PostMapping("/books")
    public Result_胡欣怡<Long> createBook(@RequestBody Map<String, Object> body) {
        // 生成商品后必须调 homeService.evictHotBooks()，否则首页看不到新书
        throw notImplemented("定价并生成商品");
    }

    // ==================== F-ADM-07 商品管理 ====================

    @Operation(summary = "商品列表", description = "按分类、上下架状态、审核状态分页查询")
    @GetMapping("/books")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageBooks(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "0 下架 1 在售 2 已锁定 3 已售") @RequestParam(required = false) Integer saleStatus,
            @RequestParam(required = false) Integer categoryId) {
        throw notImplemented("商品列表");
    }

    @Operation(summary = "编辑商品", description = "改标题/简介/价格/库存/上下架。改完必须清首页缓存")
    @PutMapping("/books/{id}")
    public Result_胡欣怡<Void> updateBook(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("编辑商品");
    }

    // ==================== F-ADM-08 售后仲裁 ====================

    @Operation(summary = "退款争议列表", description = "列出已进入仲裁的退款申请，含买家凭证图片")
    @GetMapping("/refunds")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageRefunds(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "0 待审核 1 已同意 2 已驳回 3 已退款 4 仲裁中") @RequestParam(required = false) Integer applyStatus) {
        throw notImplemented("退款争议列表");
    }

    @Operation(summary = "售后仲裁", description = "判定退款或驳回，写入 audit_admin_id / audit_time / audit_remark，并记审计日志")
    @PutMapping("/refunds/{id}/arbitrate")
    public Result_胡欣怡<Void> arbitrate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("售后仲裁");
    }

    // ==================== F-ADM-09 提现审核 ====================

    @Operation(summary = "提现申请列表", description = "按状态筛选待审核的提现申请")
    @GetMapping("/withdrawals")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageWithdrawals(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "0 待审核 1 通过 2 已打款 3 驳回 4 取消") @RequestParam(required = false) Integer status) {
        throw notImplemented("提现申请列表");
    }

    @Operation(summary = "提现审核", description = "通过/打款/驳回，记录打款凭证图片，并记审计日志")
    @PutMapping("/withdrawals/{id}/audit")
    public Result_胡欣怡<Void> auditWithdraw(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("提现审核");
    }

    // ==================== F-ADM-10 分类管理 ====================

    @Operation(summary = "分类树", description = "管理端的分类树，含隐藏分类（与 /api/public/categories/tree 的区别是不过滤 status）")
    @GetMapping("/categories")
    public Result_胡欣怡<Object> categoryTree() {
        throw notImplemented("分类树");
    }

    @Operation(summary = "新增分类")
    @PostMapping("/categories")
    public Result_胡欣怡<Integer> createCategory(@RequestBody Map<String, Object> body) {
        throw notImplemented("新增分类");
    }

    @Operation(summary = "修改分类")
    @PutMapping("/categories/{id}")
    public Result_胡欣怡<Void> updateCategory(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("修改分类");
    }

    @Operation(summary = "删除分类", description = "分类下仍有图书时不允许删除，返回业务码 1004")
    @DeleteMapping("/categories/{id}")
    public Result_胡欣怡<Void> deleteCategory(@PathVariable Long id) {
        throw notImplemented("删除分类");
    }

    // ==================== F-ADM-11 操作日志 ====================

    @Operation(summary = "操作日志", description = "按操作人、业务类型、时间范围分页查询审核/质检/仲裁记录")
    @GetMapping("/audit-logs")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageAuditLogs(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "1 寄售审核 2 质检 3 售后仲裁 4 提现审核 5 用户管理 6 商品管理") @RequestParam(required = false) Integer bizType,
            @RequestParam(required = false) Long adminId) {
        throw notImplemented("操作日志");
    }

    /** 骨架专用：未实现时统一抛出可读的业务异常，方便前端看到明确提示而不是 500。 */
    private BusinessException_胡欣怡 notImplemented(String apiName) {
        return new BusinessException_胡欣怡(ResultCode_胡欣怡.SYSTEM_ERROR, "接口尚未实现：" + apiName);
    }
}
