package com.book.resale.service;

import com.book.resale.dto.RefundApplyDTO_徐诗灏;
import com.book.resale.dto.RefundAuditDTO_徐诗灏;
import com.book.resale.security.LoginUserHolder_徐诗灏.LoginUser;
import com.book.resale.vo.RefundVO_徐诗灏;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 售后退款业务接口。覆盖需求 F-ORD-09 退款申请、F-ORD-10 退款处理，以及 4.6 的仲裁规则。
 * <p>
 * 流程：买家申请（待审核）→ 平台审核：
 * <ul>
 *   <li>同意 + 仅退款 → 直接退款完成</li>
 *   <li>同意 + 退货退款 → 退货中 → 买家寄回 → 平台确认收到 → 退款完成</li>
 *   <li>驳回 → 订单恢复原状态；买家可申请一次仲裁 → 管理员终审</li>
 * </ul>
 *
 * @author 徐诗灏
 */
public interface RefundService_徐诗灏 {

    /** 买家提交退款申请，返回退款申请 */
    RefundVO_徐诗灏 apply(Long buyerId, RefundApplyDTO_徐诗灏 dto);

    /** 买家查看自己的退款申请 */
    Page<RefundVO_徐诗灏> myRefunds(Long buyerId, long pageNo, long pageSize);

    /** 某个订单下的全部退款申请（买家本人或管理员） */
    List<RefundVO_徐诗灏> listByOrder(Long orderId, LoginUser user);

    /** 管理员分页查看退款申请；arbitrationOnly=true 只看仲裁单 */
    Page<RefundVO_徐诗灏> pageForAdmin(Integer applyStatus, boolean arbitrationOnly, long pageNo, long pageSize);

    /** 平台初审 */
    RefundVO_徐诗灏 audit(Long refundId, RefundAuditDTO_徐诗灏 dto, LoginUser admin);

    /** 买家对被驳回的申请发起仲裁（只能一次） */
    RefundVO_徐诗灏 requestArbitration(Long refundId, Long buyerId);

    /** 管理员仲裁，结果为最终结果 */
    RefundVO_徐诗灏 arbitrate(Long refundId, RefundAuditDTO_徐诗灏 dto, LoginUser admin);

    /** 买家填写退货快递单号 */
    RefundVO_徐诗灏 fillReturnTracking(Long refundId, Long buyerId, String trackingNo);

    /** 平台确认收到退货，执行退款 */
    RefundVO_徐诗灏 confirmReturnReceived(Long refundId, LoginUser admin);
}
