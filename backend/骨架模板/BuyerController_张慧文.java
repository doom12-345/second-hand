package com.book.resale.controller.buyer;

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
 * 买家购物模块接口 —— 骨架模板，负责人：张慧文。
 * <p>
 * <b>这是模板，不是实现。</b>使用方法见 {@code backend/骨架模板/README_胡欣怡.md}。
 * <p>
 * 本类拆成两个 Controller 更清晰（模板里合成一个是为了少一份文件）：
 * <ul>
 *   <li>只读、游客可看的部分放 {@code /api/public/**}——这是唯一已放行的公开前缀；</li>
 *   <li>需要登录的部分（购物车、结算、地址）放 {@code /api/buyer/**}。</li>
 * </ul>
 * 抄的时候建议拆成 {@code PublicBookController_张慧文} 和 {@code BuyerController_张慧文} 两个类。
 * <p>
 * 三条必须注意的地方：
 * <ol>
 *   <li>{@code /api/public/books} 一个接口承担分类浏览、搜索、筛选、排序四种场景，
 *       靠查询参数区分，不要拆成四个接口。</li>
 *   <li>返回图书时必须转 VO。实体里有 {@code is_deleted}、{@code seller_id} 这类
 *       不该给前端的字段。</li>
 *   <li>提交订单 {@code POST /api/buyer/orders} 内部调用徐诗灏的
 *       {@code OrderService_徐诗灏.createOrder(...)}，<b>不要自己写一遍订单创建</b>。</li>
 * </ol>
 */
@Tag(name = "买家购物", description = "首页、分类浏览、搜索筛选、图书详情、购物车、结算、地址")
@RestController
@RequestMapping("/api")
public class BuyerController_张慧文 {

    // ==================== 公开只读（游客可访问） ====================

    @Operation(summary = "首页轮播图", description = "游客可访问。轮播配置暂用静态数据，后续可加配置表")
    @GetMapping("/public/home/banners")
    public Result_胡欣怡<Object> banners() {
        throw notImplemented("首页轮播图");
    }

    @Operation(summary = "新上架图书", description = "按 create_time 倒序取前 N 条，只含审核通过且在售的书")
    @GetMapping("/public/home/new-arrivals")
    public Result_胡欣怡<Object> newArrivals(
            @Parameter(description = "条数，默认 10，上限 20") @RequestParam(defaultValue = "10") int limit) {
        throw notImplemented("新上架图书");
    }

    @Operation(summary = "分类树", description = "返回一级分类及其二级子分类，供首页分类入口使用")
    @GetMapping("/public/categories/tree")
    public Result_胡欣怡<Object> categoryTree() {
        throw notImplemented("分类树");
    }

    @Operation(summary = "图书列表",
            description = "同一接口承担四种场景：分类浏览传 categoryId；搜索传 keyword；"
                    + "筛选传 minPrice/maxPrice/minCondition；排序传 sort（price_asc/price_desc/newest/sales）")
    @GetMapping("/public/books")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageBooks(
            @Valid PageQuery_胡欣怡 query,
            @Parameter(description = "分类 ID，传一级分类时含其下二级") @RequestParam(required = false) Integer categoryId,
            @Parameter(description = "关键词，匹配书名/作者/ISBN") @RequestParam(required = false) String keyword,
            @Parameter(description = "最低价") @RequestParam(required = false) java.math.BigDecimal minPrice,
            @Parameter(description = "最高价") @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @Parameter(description = "最低品相 1-5") @RequestParam(required = false) Integer minCondition,
            @Parameter(description = "排序：price_asc / price_desc / newest / sales") @RequestParam(required = false) String sort) {
        // TODO 张慧文：用 LambdaQueryWrapper 拼条件，务必带上 audit_status=1 且 sale_status=1
        throw notImplemented("图书列表");
    }

    @Operation(summary = "图书详情", description = "含封面多图、品相、瑕疵说明、卖家昵称、库存、评价摘要")
    @GetMapping("/public/books/{id}")
    public Result_胡欣怡<Map<String, Object>> bookDetail(@PathVariable Long id) {
        // TODO 张慧文：详情页要累加 view_count，注意用 update ... set view_count=view_count+1 避免并发覆盖
        throw notImplemented("图书详情");
    }

    @Operation(summary = "图书评价列表", description = "分页查看某本书的评价，匿名评价隐藏用户名")
    @GetMapping("/public/books/{id}/reviews")
    public Result_胡欣怡<PageResult_胡欣怡<Map<String, Object>>> pageReviews(
            @PathVariable Long id, @Valid PageQuery_胡欣怡 query) {
        throw notImplemented("图书评价列表");
    }

    // ==================== 需登录（购物车 / 结算 / 地址） ====================

    @Operation(summary = "购物车列表", description = "含失效商品提示：已下架或已售出的商品标记为失效")
    @GetMapping("/buyer/cart")
    public Result_胡欣怡<Object> cartList() {
        throw notImplemented("购物车列表");
    }

    @Operation(summary = "加入购物车", description = "同一本书重复加入时累加数量，不新增记录")
    @PostMapping("/buyer/cart")
    public Result_胡欣怡<Long> addToCart(@RequestBody Map<String, Object> body) {
        throw notImplemented("加入购物车");
    }

    @Operation(summary = "修改购物车项", description = "改数量或改勾选状态")
    @PutMapping("/buyer/cart/{id}")
    public Result_胡欣怡<Void> updateCartItem(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        // TODO 张慧文：校验该购物车项 user_id 是否为当前登录用户
        throw notImplemented("修改购物车项");
    }

    @Operation(summary = "删除购物车项")
    @DeleteMapping("/buyer/cart/{id}")
    public Result_胡欣怡<Void> deleteCartItem(@PathVariable Long id) {
        throw notImplemented("删除购物车项");
    }

    @Operation(summary = "结算页试算", description = "按勾选的购物车项计算商品金额、运费、满减、应付金额；不落库，只返回试算结果")
    @PostMapping("/buyer/checkout/preview")
    public Result_胡欣怡<Map<String, Object>> checkoutPreview(@RequestBody Map<String, Object> body) {
        // 运费与满减规则见需求文档 4.3
        throw notImplemented("结算页试算");
    }

    @Operation(summary = "提交订单", description = "校验库存与商品状态后，调用 OrderService_徐诗灏.createOrder 生成订单")
    @PostMapping("/buyer/orders")
    public Result_胡欣怡<String> submitOrder(@RequestBody Map<String, Object> body) {
        // TODO 张慧文：这里只做参数整理与调用，订单创建逻辑不要复制一份到买家模块
        throw notImplemented("提交订单");
    }

    @Operation(summary = "收货地址列表")
    @GetMapping("/buyer/addresses")
    public Result_胡欣怡<Object> listAddresses() {
        throw notImplemented("收货地址列表");
    }

    @Operation(summary = "新增收货地址", description = "设为默认时，其余地址的 is_default 置 0")
    @PostMapping("/buyer/addresses")
    public Result_胡欣怡<Long> addAddress(@RequestBody Map<String, Object> body) {
        throw notImplemented("新增收货地址");
    }

    @Operation(summary = "修改收货地址")
    @PutMapping("/buyer/addresses/{id}")
    public Result_胡欣怡<Void> updateAddress(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        throw notImplemented("修改收货地址");
    }

    @Operation(summary = "删除收货地址")
    @DeleteMapping("/buyer/addresses/{id}")
    public Result_胡欣怡<Void> deleteAddress(@PathVariable Long id) {
        throw notImplemented("删除收货地址");
    }

    @Operation(summary = "设为默认收货地址")
    @PutMapping("/buyer/addresses/{id}/default")
    public Result_胡欣怡<Void> setDefaultAddress(@PathVariable Long id) {
        throw notImplemented("设为默认收货地址");
    }

    /** 骨架专用：未实现时统一抛出可读的业务异常，方便前端看到明确提示而不是 500。 */
    private BusinessException_胡欣怡 notImplemented(String apiName) {
        return new BusinessException_胡欣怡(ResultCode_胡欣怡.SYSTEM_ERROR, "接口尚未实现：" + apiName);
    }
}
