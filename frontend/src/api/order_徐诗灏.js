import http from './http'

/**
 * 订单与售后模块的接口封装（负责人：徐诗灏）。
 * 后端分组：30 订单 / 31 支付 / 32 售后退款 / 33 评价。
 * http.js 已统一处理 X-User-Id 请求头和错误提示，这里只负责拼路径。
 */

// ---------------- 订单 ----------------
export const fetchOrders = (params) => http.get('/orders', { params })
export const fetchOrder = (orderId) => http.get(`/orders/${orderId}`)
/** data 为空对象或 items 为空时，后端自动取购物车里已勾选的商品 */
export const createOrder = (data) => http.post('/orders', data || {})
export const cancelOrder = (orderId, reason) => http.post(`/orders/${orderId}/cancel`, { reason })
export const confirmOrder = (orderId) => http.post(`/orders/${orderId}/confirm`)

// ---------------- 支付（模拟支付：先发起，再通知结果） ----------------
export const payOrder = (orderId, payType = 1) => http.post(`/orders/${orderId}/pay`, null, { params: { payType } })
export const payCallback = (payNo, success = true) => http.post('/payments/callback', { payNo, success })

// ---------------- 物流 ----------------
export const fetchLogistics = (orderId) => http.get(`/orders/${orderId}/logistics`)
export const shipOrder = (orderId, data) => http.post(`/orders/${orderId}/ship`, data)
export const pushTrace = (orderId, data) => http.post(`/orders/${orderId}/trace`, data)

// ---------------- 售后退款 ----------------
export const fetchMyRefunds = (params) => http.get('/refunds', { params })
export const fetchOrderRefunds = (orderId) => http.get(`/refunds/order/${orderId}`)
export const applyRefund = (data) => http.post('/refunds', data)
export const requestArbitration = (refundId) => http.post(`/refunds/${refundId}/arbitration`)
export const fillReturnTracking = (refundId, trackingNo) =>
  http.post(`/refunds/${refundId}/return-tracking`, null, { params: { trackingNo } })
export const auditRefund = (refundId, approve, remark) => http.post(`/refunds/${refundId}/audit`, { approve, remark })
export const arbitrateRefund = (refundId, approve, remark) => http.post(`/refunds/${refundId}/arbitrate`, { approve, remark })
export const confirmReturnReceived = (refundId) => http.post(`/refunds/${refundId}/receive`)

// ---------------- 评价 ----------------
export const fetchOrderReviews = (orderId) => http.get(`/reviews/order/${orderId}`)
export const fetchBookReviews = (bookId) => http.get('/reviews', { params: { bookId } })
export const submitReview = (orderId, data) => http.post(`/reviews/order/${orderId}`, data)

// ---------------- 小工具 ----------------
/** 是否管理员：登录后 http.js 会把角色写进 localStorage（1 买家 2 卖家 3 管理员） */
export const isAdmin = () => localStorage.getItem('role') === '3' || localStorage.getItem('userId') === '1'

/** 当前演示账号名（buyer01 / admin），订单页头部用它显示身份 */
export const currentAccount = () => localStorage.getItem('loginUser') || 'buyer01'

export const ACCOUNT_NAME = { buyer01: '买家 buyer01', admin: '管理员 admin' }

export const money = (value) => `¥${Number(value ?? 0).toFixed(2)}`

export const REFUND_STATUS_NAME = {
  0: '待审核',
  1: '已同意',
  2: '已驳回',
  3: '退货中',
  4: '退款中',
  5: '已完成',
  6: '已关闭'
}
